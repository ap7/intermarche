package com.intermarche.moninter.ui.search

import android.content.Context
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.TextAppearanceSpan
import androidx.annotation.VisibleForTesting
import androidx.core.content.ContextCompat
import androidx.core.text.bold
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import androidx.recyclerview.widget.RecyclerView.VERTICAL
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.quantityLabel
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
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener
import com.intermarche.moninter.ui.favourite.ProductItemViewHolder
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.DividerViewHolder
import com.intermarche.moninter.utils.android.toSpannable
import com.intermarche.moninter.utils.android.withSpan
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber
import java.util.Locale
import java.util.concurrent.TimeUnit.MILLISECONDS

/**
 * A view model that will provide list of product autocompletions.
 */
class ProductSearchAutocompleteViewModel(private val productSearchRepository: ProductSearchRepository,
                                         private val storesManager: UserStoresManager,
                                         private val lastSearchQueriesRepository: UserLastSearchQueriesRepository,
                                         private val onlinePreferences: OnlinePreferences,
                                         private val localProductCategoryRepository: LocalProductCategoryRepository,
                                         private val suggestionsConfigRepository: SuggestionsConfigRepository,
                                         private val androidResources: AndroidResources,
                                         private val shoppingCart: ShoppingCart,
                                         private val userSession: UserSession) : ViewModel(), LifecycleObserver {

    companion object{
       const val debounceAutoComplete = 500L
    }
    /* *********************************************
     * Exposed
     * *********************************************/
    val isLoading = ObservableBoolean(false)

    val suggestions = ObservableArrayList<AutobindedViewModel>()
    val lastUserSearchQueryViewModels = ObservableArrayList<AutobindedViewModel>()
    val categories: MutableList<ProductCategoryEntity> = mutableListOf()
    val suggestionConfig: MutableList<SuggestionConfig> = mutableListOf()
    var productCellListener: ProductRegularListener? = null
    var productItems: Collection<Item> = mutableListOf()

    var productSuggestionList : List<Product>? = null

    var terms: String = ""
        set(value) {
            field = value
            currentTermsBehavior.onNext(value)
        }
    val onClickLastQueryBehaviorSubject: MutableLiveData<String> = MutableLiveData<String>()
    fun getDecorations(context: Context): Collection<ItemDecoration> = if (!FeatureFlippingConfig.isSearchSuggestionsEnabled()) {
        listOf(
                DividerItemDecoration(context, VERTICAL).apply {
                    ContextCompat.getDrawable(context, R.drawable.recyclerview_horizontal_divider)?.let {
                        setDrawable(it)
                    }
                }
        )
    } else listOf()

    /* *********************************************
     * Internal
     * *********************************************/
    private val compositeDisposable = CompositeDisposable()

    private val currentStore = BehaviorSubject.create<Store>()
    val idsToRemove = ArrayList<Long>()

    /* *********************************************
     * Lifecycle
     * *********************************************/
    @OnLifecycleEvent(Lifecycle.Event.ON_CREATE)
    fun init() {
        loadUserQueries()
        compositeDisposable += storesManager.observeStoreStatus()
                .subscribeOn(ItmSchedulers.io())
                .filter { it is StorePresent }
                .cast(StorePresent::class.java)
                .map { it.store }
                .subscribe({ currentStore.onNext(it) }, {
                    Timber.e(it)
                    CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeStoreStatus()")
                })

        completeOnTermsChange()

        setupSearchSuggestions()
    }

    private fun setupSearchSuggestions() {
        if (FeatureFlippingConfig.isSearchSuggestionsEnabled()) {

            loadCategories()

            loadConfig()

            observeProductQuantity()
        }
    }

    private fun observeProductQuantity() {
        compositeDisposable += shoppingCart.observeItems(ALL)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               productItems = it
                               updateProductQuantity()
                           }, {
                               Timber.e(it)
                           })
    }

    private fun updateProductQuantity() {
        suggestions.filterIsInstance<ProductItemViewHolder>().forEach { holder ->
            productItems.firstOrNull { it.product.idProduit == holder.cellModel.product.idProduit }?.let {
                holder.isProductInCart.set(it.quantityIncrementCount > 0)
                holder.quantityLabel.set(quantityLabel(holder.cellModel.product, it.quantityIncrementCount, Locale.FRANCE))
            } ?: kotlin.run {
                holder.isProductInCart.set(false)
            }
        }
    }

    private fun loadConfig() {
        compositeDisposable += suggestionsConfigRepository.getSuggestionConfig().subscribeOn(ItmSchedulers.io()).subscribe({
                                                                                                                               suggestionConfig.addAll(it)
                                                                                                                           }, {
                                                                                                                               Timber.e(it)
                                                                                                                           })
    }

    private fun loadCategories() {
        compositeDisposable += localProductCategoryRepository.observeCategoryEntities().subscribeOn(ItmSchedulers.io()).subscribe({
                                                                                                                                      categories.addAll(it)
                                                                                                                                  }, {
                                                                                                                                      Timber.e(it)
                                                                                                                                  })
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    fun clearDataBase() {
        if (idsToRemove.isNotEmpty()) {
            lastSearchQueriesRepository.removeQueries(idsToRemove)
        }
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    fun clear() = onCleared()

    private fun loadUserQueries() {
        val accountId = onlinePreferences.getAuthProfile()?.accountId
        if (accountId != null) {
            compositeDisposable += lastSearchQueriesRepository.getLastUserQueries(accountId)
                    .doOnSubscribe {
                        Timber.e("clear viewModels")
                        lastUserSearchQueryViewModels.clear()
                    }
                    .subscribe(
                            { lastSearchQuery ->
                                Timber.e(lastSearchQuery.query)

                                if (lastUserSearchQueryViewModels.isEmpty()) {
                                    lastUserSearchQueryViewModels.add(
                                            LastQueryHeaderViewHolder(
                                                    allRemoveUserQueriesClicked = {
                                                        lastUserSearchQueryViewModels.clear()
                                                        lastSearchQueriesRepository.removeAllUserQueries(accountId)

                                                    }
                                            )
                                    )
                                }
                                lastUserSearchQueryViewModels.add(LastQueryViewHolder(lastSearchQuery = lastSearchQuery,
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

                                                                                     }))
                            },
                            {
                                Timber.e(it.toString())
                            })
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
                        searchTerms.length < 2 -> Single.just(emptyList())

                        store == null -> {
                            Timber.e("A store should be set before completion may work...")
                            Single.just(emptyList())
                        }

                        else -> if (FeatureFlippingConfig.isSearchSuggestionsEnabled()) {
                            getSearchObserver(store, searchTerms)
                                    .doOnError(Timber::w)
                                    .onErrorReturn { emptyList() }
                        } else {
                            productSearchRepository.autocomplete(store.id, searchTerms)
                                    .map { results ->
                                        results.map { SearchSuggestionPropositionsViewHolder(suggestion = it, searchTerm = searchTerms, onChoose = ::onChooseProposition) }
                                    }
                                    .doOnError(Timber::w)
                                    .onErrorReturn { emptyList() }
                        }
                    }
                }
                .doOnNext { isLoading.set(false) }
                .subscribe({ models ->
                               fillSuggestionList(models)
                           }, {
                               Timber.e(it)
                               isLoading.set(false)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.currentTermsBehavior()")
                           })
    }

    private fun fillSuggestionList(models: List<AutobindedViewModel>) {
        val suggestionModels = if (FeatureFlippingConfig.isSearchSuggestionsEnabled()) {
            addDividers(models)
        } else models
        suggestions.clear()
        suggestions.addAll(suggestionModels)
        updateProductQuantity()
    }

    private fun addDividers(models: List<AutobindedViewModel>): List<AutobindedViewModel> {
        var previousModel: AutobindedViewModel? = null
        return mutableListOf<AutobindedViewModel>().apply {
            models.forEach {
                if ((previousModel != null && previousModel?.javaClass != it.javaClass) || it is ProductItemViewHolder) {
                    add(DividerViewHolder())
                }
                previousModel = it
                add(it)
            }
        }
    }

    private fun getSearchObserver(store: Store, searchTerms: String): Single<List<AutobindedViewModel>> {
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

    fun getViewModels(suggestionsResult: SearchSuggestions, searchTerms: String, cachedCategories: List<ProductCategoryEntity>, suggestionsConfig: List<SuggestionConfig>): List<AutobindedViewModel> {
        val propositionsModels = getPropositionsModels(suggestionsResult.propositions, searchTerms)

        val categoriesModels = getCategoriesModel(suggestionsResult.families, cachedCategories)

        val productModels = getProductsModels(suggestionsResult.products)


        return getModelsByConfig(suggestionsConfig, propositionsModels, productModels, categoriesModels)
    }

    private fun getProductsModels(products: List<Product>?): List<ProductItemViewHolder>? {

        return products?.map { product ->

            ProductItemViewHolder(cellModel = product.toCellModel(locale = Locale.FRANCE, resources = androidResources),
                                  expandedViews = mutableSetOf(),
                                  resources = androidResources,
                                  listener = productCellListener,
                                  isUserConnected = userSession.isSignedIn())
        }
    }

    private fun getCategoriesModel(families: List<Family>?, cachedCategories: List<ProductCategoryEntity>): List<SearchSuggestionCategoriesViewHolder>? {
        return families?.map { family ->
            SearchSuggestionCategoriesViewHolder(family, cachedCategories, { categories ->
                onChoosePath(categories)
            })
        }
    }

    private fun getPropositionsModels(propositions: List<String>?, searchTerms: String): List<SearchSuggestionPropositionsViewHolder>? {
        return propositions?.map {
            SearchSuggestionPropositionsViewHolder(suggestion = it, searchTerm = searchTerms, onChoose = { onChooseProposition(it) })
        }
    }

    private fun getModelsByConfig(suggestionsConfig: List<SuggestionConfig>, propositionsModels: List<SearchSuggestionPropositionsViewHolder>?, productsModels: List<ProductItemViewHolder>?, categoriesModels: List<SearchSuggestionCategoriesViewHolder>?): List<AutobindedViewModel> {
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
            compositeDisposable += lastSearchQueriesRepository.addToLastUserQueries(accountId = accountId, query = query)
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
}


/**
 * Unit suggestion
 */
data class SearchSuggestionPropositionsViewHolder(
        private val searchTerm: String,
        @VisibleForTesting val suggestion: String,
        private val onChoose: (String) -> Unit,
        override val layout: Int = R.layout.search_suggestion_proposition,
        override val variable: Int = BR.model) : AutobindedViewModel {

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
                            flags = Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                    )

            // Bold everything but the searchTerm (beginning before the term + end after the term)
            else -> suggestion.toSpannable()
                    .withSpan(
                            span = boldSpan(context),
                            start = 0,
                            end = firstOccurence,
                            flags = Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                    )
                    .withSpan(
                            span = boldSpan(context),
                            start = firstOccurence + searchTerm.length,
                            end = suggestion.length,
                            flags = Spannable.SPAN_EXCLUSIVE_INCLUSIVE
                    )
        }
    }

    private fun boldSpan(context: Context) = TextAppearanceSpan(context, R.style.AppTheme_TextAppearance_Black_Bold)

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
        override val variable: Int = BR.model) : AutobindedViewModel {

    fun getPath(context: Context): SpannableStringBuilder {
        val path = SpannableStringBuilder()
        val separator = context.getString(R.string.suggestion_shelves_separator)

        val categories  = family.name.split(">")

        categories.mapIndexed{ index, category ->
            if (path.isNotEmpty()){
                path.append(separator)
            }
            if (index == categories.size - 1){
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

private fun getPath(entity: ProductCategoryEntity, entities: List<ProductCategoryEntity>): List<ProductCategory> {
    return mutableListOf(entity.toCategory()).apply {
        var parent = entities.firstOrNull { it.categoryId == entity.parentCategoryId }
        while (parent != null) {
            val parentElement = parent
            add(0, parentElement.toCategory())
            parent = entities.firstOrNull { it.categoryId == parentElement.parentCategoryId }
        }
    }
}

class LastQueryViewHolder(val lastSearchQuery: LastSearchQuery, val accountId: String, private val queryClicked: (String) -> Unit, private val queryRemoveClicked: (Long) -> Unit) : AutobindedViewModel {
    override val layout: Int
        get() = R.layout.last_query_layout
    override val variable: Int
        get() = BR.model

    fun onQueryClicked() {
        queryClicked.invoke(lastSearchQuery.query)
    }

    fun onQueryRemoveClicked() {
        queryRemoveClicked.invoke(lastSearchQuery.id)
    }
}

class LastQueryHeaderViewHolder(private val allRemoveUserQueriesClicked: () -> Unit) : AutobindedViewModel {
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

class ProductSearchAutocompleteViewModelFactory(private val productSearchRepository: ProductSearchRepository,
                                                private val storesManager: UserStoresManager,
                                                private val lastSearchQueriesRepository: UserLastSearchQueriesRepository,
                                                private val onlinePreferences: OnlinePreferences,
                                                private val localProductCategoryRepository: LocalProductCategoryRepository,
                                                private val suggestionsConfigRepository: SuggestionsConfigRepository,
                                                private val androidResources: AndroidResources,
                                                private val shoppingCart: ShoppingCart,
                                                private val userSession: UserSession) {
    fun supply() = ProductSearchAutocompleteViewModel(productSearchRepository, storesManager, lastSearchQueriesRepository, onlinePreferences, localProductCategoryRepository, suggestionsConfigRepository, androidResources, shoppingCart, userSession)
}