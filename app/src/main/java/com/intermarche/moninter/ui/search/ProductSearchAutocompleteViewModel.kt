package com.intermarche.moninter.ui.search

import android.content.Context
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.TextAppearanceSpan
import android.view.View
import androidx.annotation.VisibleForTesting
import androidx.core.text.bold
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.data.local.product.category.LocalProductCategoryRepository
import com.intermarche.moninter.data.local.product.category.ProductCategoryEntity
import com.intermarche.moninter.data.local.product.category.toCategory
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.search.Family
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.SearchSuggestions
import com.intermarche.moninter.domain.search.LastSearchQuery
import com.intermarche.moninter.domain.search.SuggestionConfig
import com.intermarche.moninter.domain.search.SuggestionType.PRODUCT
import com.intermarche.moninter.domain.search.SuggestionType.SHELF
import com.intermarche.moninter.domain.search.SuggestionType.SUGGESTION
import com.intermarche.moninter.domain.search.SuggestionsConfigRepository
import com.intermarche.moninter.domain.search.UserLastSearchQueriesRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.DividerViewHolder
import com.intermarche.moninter.utils.android.toSpannable
import com.intermarche.moninter.utils.android.withSpan
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.subjects.BehaviorSubject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.concurrent.TimeUnit.MILLISECONDS

/**
 * A view model that will provide list of product autocompletions.
 */
@Suppress("TooManyFunctions", "LongParameterList")
class ProductSearchAutocompleteViewModel(
    private val productSearchRepository: ProductSearchRepository,
    private val storesManager: UserStoresManager,
    private val lastSearchQueriesRepository: UserLastSearchQueriesRepository,
    private val onlinePreferences: OnlinePreferences,
    private val localProductCategoryRepository: LocalProductCategoryRepository,
    private val suggestionsConfigRepository: SuggestionsConfigRepository,
    private val androidResources: AndroidResources,
    private val shoppingCart: ShoppingCart,
    private val userSession: UserSession,
    private val tagManager: TagManager,
    private val scope: CoroutineScope,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(), DefaultLifecycleObserver {

    companion object {
        const val debounceAutoComplete = 500L
        const val MIN_AUTO_COMPLETE_QUERY_LENGTH = 3
    }

    /* *********************************************
     * Exposed
     * *********************************************/
    val isLoading = ObservableBoolean(false)

    val suggestions = MutableStateFlow<List<AutobindedViewModel>?>(null)
    val lastUserSearchQueryViewModels = ObservableArrayList<AutobindedViewModel>()
    val categories: MutableList<ProductCategoryEntity> = mutableListOf()
    val suggestionConfig: MutableList<SuggestionConfig> = mutableListOf()
    var productItems: Collection<Item> = mutableListOf()

    var productSuggestionList: List<Product>? = null

    var terms: String = ""
        set(value) {
            field = value
            currentTermsBehavior.onNext(value)
        }
    val onClickLastQueryBehaviorSubject: MutableLiveData<String> = MutableLiveData<String>()

    /* *********************************************
     * Internal
     * *********************************************/
    private val compositeDisposable = CompositeDisposable()

    private val currentStore = BehaviorSubject.create<Store>()
    val idsToRemove = ArrayList<Long>()

    /* *********************************************
     * Lifecycle
     * *********************************************/
    override fun onCreate(owner: LifecycleOwner) {
        init()
    }

    fun init() {
        loadUserQueries()
        compositeDisposable += storesManager.observeStoreStatus()
            .subscribeOn(ItmSchedulers.io())
            .filter { it is StorePresent }
            .cast(StorePresent::class.java)
            .map { it.store }
            .subscribe({ currentStore.onNext(it) }, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.observeStoreStatus()",
                )
            })

        completeOnTermsChange()

        setupSearchSuggestions()
    }

    private fun setupSearchSuggestions() {
        loadCategories()
        loadConfig()
        observeProductQuantity()
    }

    private fun observeProductQuantity() {
        compositeDisposable += shoppingCart.observeItems(ALL)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .map { items ->
                val lastSuggestions = suggestions.value
                val newList = mutableListOf<AutobindedViewModel>()
                lastSuggestions?.forEach {
                    if (it is ProductItemViewModel) {
                        val product = it.cellModel.product
                        newList.add(
                            it.copy(
                                cellModel = it.cellModel.product.toCellModel(
                                    item = items.firstOrNull {
                                        it.product.getIdProduct() == product.getIdProduct()
                                    },
                                    resources = androidResources,
                                ),
                            ),
                        )
                    } else {
                        newList.add(it)
                    }
                }
                productItems = items
                newList.toList()
            }
            .subscribe({ newSuggestions ->
                suggestions.update {
                    newSuggestions
                }
            }, {
                Timber.e(it)
            })
    }

    private fun loadConfig() {
        compositeDisposable += suggestionsConfigRepository.getSuggestionConfig()
            .subscribeOn(ItmSchedulers.io()).subscribe({
                suggestionConfig.addAll(it)
            }, {
                Timber.e(it)
            })
    }

    private fun loadCategories() {
        compositeDisposable += localProductCategoryRepository.observeCategoryEntities()
            .subscribeOn(ItmSchedulers.io()).subscribe({
                categories.addAll(it)
            }, {
                Timber.e(it)
            })
    }

    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        clearDataBase()
    }

    private fun clearDataBase() {
        if (idsToRemove.isNotEmpty()) {
            lastSearchQueriesRepository.removeQueries(idsToRemove)
        }
    }

    private fun loadUserQueries() {
        scope.launch(backgroundDispatcher) {
            val accountId = onlinePreferences.getAuthProfile()?.accountId
            if (accountId != null) {
                val lastQueryViewHolders =
                    lastSearchQueriesRepository.getLastUserQueries(accountId).map {
                        LastQueryViewHolder(
                            lastSearchQuery = it,
                            accountId = accountId,
                            queryClicked = { query ->
                                onClickLastQueryBehaviorSubject.value = query
                            },
                            queryRemoveClicked = { id ->
                                idsToRemove.add(id)
                                val indexToRemove = lastUserSearchQueryViewModels
                                    .indexOfFirst {
                                        it is LastQueryViewHolder && it.lastSearchQuery.id == id
                                    }
                                if (indexToRemove != -1) {
                                    lastUserSearchQueryViewModels.removeAt(indexToRemove)
                                    if (lastUserSearchQueryViewModels.size == 1) {
                                        lastUserSearchQueryViewModels.clear()
                                    }
                                }
                            },
                            tagManager = tagManager,
                        )
                    }
                withContext(Dispatchers.Main) {
                    lastUserSearchQueryViewModels.clear()
                    if (lastQueryViewHolders.isNotEmpty()) {
                        lastUserSearchQueryViewModels.add(
                            LastQueryHeaderViewHolder(
                                allRemoveUserQueriesClicked = {
                                    lastUserSearchQueryViewModels.clear()
                                    lastSearchQueriesRepository.removeAllUserQueries(accountId)
                                },
                            ),
                        )
                    }
                }
                lastUserSearchQueryViewModels.addAll(lastQueryViewHolders)
            } else {
                lastUserSearchQueryViewModels.clear()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    /* *********************************************
     * Listener
     * *********************************************/
    interface Listener {
        fun onSuggestionChosen(suggestion: String)
        fun onPathChosen(path: List<ProductCategory>)
    }

    var listener: Listener? = null

    /* *********************************************
     * Core business
     * *********************************************/
    private val currentTermsBehavior = BehaviorSubject.createDefault<String>("")

    fun getCurrentKeyword(): String? {
        return currentTermsBehavior?.value
    }

    private fun completeOnTermsChange() {
        compositeDisposable += currentTermsBehavior
            .debounce(debounceAutoComplete, MILLISECONDS)
            .subscribeOn(ItmSchedulers.io())
            .doOnNext { isLoading.set(true) }
            .switchMapSingle { searchTerms ->
                val store = currentStore.value
                when {
                    searchTerms.length < MIN_AUTO_COMPLETE_QUERY_LENGTH -> Single.just(emptyList())

                    store == null -> {
                        Timber.e("A store should be set before completion may work...")
                        Single.just(emptyList())
                    }

                    else -> getSearchObserver(store, searchTerms)
                        .doOnError(Timber::w)
                        .onErrorReturn { emptyList() }
                }
            }
            .doOnNext { isLoading.set(false) }
            .subscribe({ models ->
                fillSuggestionList(models)
            }, {
                Timber.e(it)
                isLoading.set(false)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.currentTermsBehavior()",
                )
            })
    }

    private fun fillSuggestionList(models: List<AutobindedViewModel>) {
        suggestions.update {
            addDividers(models)
        }
    }

    private fun addDividers(models: List<AutobindedViewModel>): List<AutobindedViewModel> {
        var previousModel: AutobindedViewModel? = null
        return mutableListOf<AutobindedViewModel>().apply {
            models.forEach {
                if ((previousModel != null && previousModel?.javaClass != it.javaClass) || it is ProductItemViewModel) {
                    add(DividerViewHolder())
                }
                previousModel = it
                add(it)
            }
        }
    }

    private fun getSearchObserver(
        store: Store,
        searchTerms: String,
    ): Single<List<AutobindedViewModel>> {
        if (categories.size == 0) {
            loadCategories()
        }

        if (suggestionConfig.size == 0) {
            loadConfig()
        }

        return productSearchRepository.autocompleteV3(store.id, searchTerms).map {
            productSuggestionList = it.products
            getViewModels(it, searchTerms, categories, suggestionConfig)
        }
    }

    fun getViewModels(
        suggestionsResult: SearchSuggestions,
        searchTerms: String,
        cachedCategories: List<ProductCategoryEntity>,
        suggestionsConfig: List<SuggestionConfig>,
    ): List<AutobindedViewModel> {
        val propositionsModels = getPropositionsModels(suggestionsResult.propositions, searchTerms)

        val categoriesModels = getCategoriesModel(suggestionsResult.families, cachedCategories)

        val productModels = getProductsModels(suggestionsResult.products)

        return getModelsByConfig(
            suggestionsConfig,
            propositionsModels,
            productModels,
            categoriesModels,
        )
    }

    private fun getProductsModels(products: List<Product>?): List<ProductItemViewModel>? {
        return products?.map { product ->

            ProductItemViewModel(
                cellModel = product.toCellModel(
                    locale = countryLocale,
                    resources = androidResources,
                    item = shoppingCart[product.getIdProduct()],
                ),
                resources = androidResources,
                listener = null,
                isUserConnected = userSession.isSignedIn(),
            )
        }
    }

    private fun getCategoriesModel(
        families: List<Family>?,
        cachedCategories: List<ProductCategoryEntity>,
    ): List<SearchSuggestionCategoriesViewHolder>? {
        return families?.map { family ->
            SearchSuggestionCategoriesViewHolder(family, cachedCategories, { categories ->
                onChoosePath(categories)
            })
        }
    }

    private fun getPropositionsModels(
        propositions: List<String>?,
        searchTerms: String,
    ): List<SearchSuggestionPropositionsViewHolder>? {
        return propositions?.map {
            SearchSuggestionPropositionsViewHolder(
                suggestion = it,
                searchTerm = searchTerms,
                onChoose = { onChooseProposition(it) },
            )
        }
    }

    private fun getModelsByConfig(
        suggestionsConfig: List<SuggestionConfig>,
        propositionsModels: List<SearchSuggestionPropositionsViewHolder>?,
        productsModels: List<ProductItemViewModel>?,
        categoriesModels: List<SearchSuggestionCategoriesViewHolder>?,
    ): List<AutobindedViewModel> {
        return mutableListOf<AutobindedViewModel>().apply {
            suggestionsConfig.forEach {
                when (it.type) {
                    SUGGESTION -> {
                        propositionsModels?.take(it.limit)
                    }

                    SHELF -> {
                        categoriesModels?.take(it.limit)
                    }

                    PRODUCT -> {
                        productsModels?.take(it.limit)
                    }
                }?.let { list ->
                    addAll(list)
                }
            }
        }
    }

    fun saveLastQuery(query: String) {
        val accountId = onlinePreferences.getAuthProfile()?.accountId
        if (accountId != null) {
            compositeDisposable += lastSearchQueriesRepository.addToLastUserQueries(
                accountId = accountId,
                query = query,
            )
                .subscribe({
                    Timber.e("data added to data base")
                    loadUserQueries()
                }, {
                    Timber.e(it.toString())
                })
        }
    }

    private fun onChooseProposition(suggestion: String) {
        listener?.onSuggestionChosen(suggestion)
    }

    private fun onChoosePath(path: List<ProductCategory>) {
        listener?.onPathChosen(path)
    }

    fun getProductPosition(product: Product): Int? {
        val index = productSuggestionList?.indexOf(product)
        return if (index == -1) null else index
    }

    fun getSuggestionProductFlow(): Flow<List<Product>> =
        suggestions.mapNotNull { viewModels ->
            viewModels?.filterIsInstance<ProductItemViewModel>()?.map {
                it.cellModel.product
            }
        }.distinctUntilChanged()
}

/**
 * Unit suggestion
 */
data class SearchSuggestionPropositionsViewHolder(
    private val searchTerm: String,
    @get:VisibleForTesting val suggestion: String,
    private val onChoose: (String) -> Unit,
    override val layout: Int = R.layout.search_suggestion_proposition,
    override val variable: Int = BR.model,
) : AutobindedViewModel {

    /**
     * The text to be shown, with search terms *not* in bold
     */
    fun getText(context: Context): CharSequence {
        val firstOccurence = suggestion.indexOf(searchTerm, ignoreCase = true)

        return when {
            // Bold everything
            firstOccurence < 0 -> suggestion.toSpannable().withSpan(boldSpan(context))

            // Bold only the end of the text (excluding the beginning)
            firstOccurence == 0 -> suggestion.toSpannable()
                .withSpan(
                    span = boldSpan(context),
                    start = searchTerm.length,
                    end = suggestion.length,
                    flags = Spannable.SPAN_INCLUSIVE_EXCLUSIVE,
                )

            // Bold everything but the searchTerm (beginning before the term + end after the term)
            else -> suggestion.toSpannable()
                .withSpan(
                    span = boldSpan(context),
                    start = 0,
                    end = firstOccurence,
                    flags = Spannable.SPAN_INCLUSIVE_EXCLUSIVE,
                )
                .withSpan(
                    span = boldSpan(context),
                    start = firstOccurence + searchTerm.length,
                    end = suggestion.length,
                    flags = Spannable.SPAN_EXCLUSIVE_INCLUSIVE,
                )
        }
    }

    private fun boldSpan(context: Context) =
        TextAppearanceSpan(context, R.style.contentMB)

    fun onSuggestionSelected() {
        onChoose(suggestion)
    }
}

/**
 * Unit suggestion
 */
data class SearchSuggestionCategoriesViewHolder(
    val family: Family,
    val categories: List<ProductCategoryEntity>,
    private val onChoose: (List<ProductCategory>) -> Unit,
    override val layout: Int = R.layout.search_suggestion_shelf,
    override val variable: Int = BR.model,
) : AutobindedViewModel {

    fun getPath(context: Context): SpannableStringBuilder {
        val path = SpannableStringBuilder()
        val separator = context.getString(R.string.suggestion_shelves_separator)

        val categories = family.name.split(">")

        categories.mapIndexed { index, category ->
            if (path.isNotEmpty()) {
                path.append(separator)
            }
            if (index == categories.size - 1) {
                path.bold { append(category) }
            } else {
                path.append(category)
            }
        }

        return path
    }

    fun onSuggestionSelected() {
        onChoose(getPath(family.id, categories))
    }
}

fun getPath(categoryId: Int, categories: List<ProductCategoryEntity>): List<ProductCategory> {
    return categories.firstOrNull { it.categoryId == categoryId }?.let {
        getPath(it, categories)
    } ?: listOf()
}

private fun getPath(
    entity: ProductCategoryEntity,
    entities: List<ProductCategoryEntity>,
): List<ProductCategory> {
    return mutableListOf(entity.toCategory()).apply {
        var parent = entities.firstOrNull { it.categoryId == entity.parentCategoryId }
        while (parent != null) {
            val parentElement = parent
            add(0, parentElement.toCategory())
            parent = entities.firstOrNull { it.categoryId == parentElement.parentCategoryId }
        }
    }
}

class LastQueryViewHolder(
    val lastSearchQuery: LastSearchQuery,
    val accountId: String,
    private val queryClicked: (String) -> Unit,
    private val queryRemoveClicked: (Long) -> Unit,
    private val tagManager: TagManager,
) : AutobindedViewModel {
    override val layout: Int
        get() = R.layout.last_query_layout
    override val variable: Int
        get() = BR.model

    fun onQueryClicked(view: View?) {
        view?.context?.let {
            tagManager.tagEvent(
                it.getString(R.string.interaction_search_product_history),
                lastSearchQuery.query,
            )
        }
        queryClicked.invoke(lastSearchQuery.query)
    }

    fun onQueryRemoveClicked() {
        queryRemoveClicked.invoke(lastSearchQuery.id)
    }
}

class LastQueryHeaderViewHolder(private val allRemoveUserQueriesClicked: () -> Unit) :
    AutobindedViewModel {
    override val layout: Int
        get() = R.layout.last_query_user_header
    override val variable: Int
        get() = BR.model

    fun onAllRemoveUserQueriesClicked() {
        allRemoveUserQueriesClicked.invoke()
    }
}

/* *********************************************
 * Factory
 * *********************************************/
@Suppress("LongParameterList")
class ProductSearchAutocompleteViewModelFactory(
    private val productSearchRepository: ProductSearchRepository,
    private val storesManager: UserStoresManager,
    private val lastSearchQueriesRepository: UserLastSearchQueriesRepository,
    private val onlinePreferences: OnlinePreferences,
    private val localProductCategoryRepository: LocalProductCategoryRepository,
    private val suggestionsConfigRepository: SuggestionsConfigRepository,
    private val androidResources: AndroidResources,
    private val shoppingCart: ShoppingCart,
    private val userSession: UserSession,
    private val tagManager: TagManager,
) {
    fun supply(scope: CoroutineScope) = ProductSearchAutocompleteViewModel(
        productSearchRepository,
        storesManager,
        lastSearchQueriesRepository,
        onlinePreferences,
        localProductCategoryRepository,
        suggestionsConfigRepository,
        androidResources,
        shoppingCart,
        userSession,
        tagManager = tagManager,
        scope,
    )
}
