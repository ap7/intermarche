package com.intermarche.moninter.ui.search

import android.content.Context
import android.text.Spannable
import android.text.style.TextAppearanceSpan
import androidx.annotation.VisibleForTesting
import androidx.core.content.ContextCompat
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
import com.intermarche.moninter.data.local.product.category.LocalProductCategoryRepository
import com.intermarche.moninter.data.local.product.category.ProductCategoryEntity
import com.intermarche.moninter.data.local.product.category.toCategory
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.product.category.ProductCategory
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
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.android.toSpannable
import com.intermarche.moninter.utils.android.withSpan
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber
import java.util.concurrent.TimeUnit.MILLISECONDS

/**
 * A view model that will provide list of product autocompletions.
 */
class ProductSearchAutocompleteViewModel(private val productSearchRepository: ProductSearchRepository,
                                         private val storesManager: UserStoresManager,
                                         private val lastSearchQueriesRepository: UserLastSearchQueriesRepository,
                                         private val onlinePreferences: OnlinePreferences,
                                         private val localProductCategoryRepository: LocalProductCategoryRepository,
                                         private val suggestionsConfigRepository: SuggestionsConfigRepository) : ViewModel(), LifecycleObserver {

    /* *********************************************
     * Exposed
     * *********************************************/
    val isLoading = ObservableBoolean(false)

    val suggestions = ObservableArrayList<AutobindedViewModel>()
    val lastUserSearchQueryViewModels = ObservableArrayList<AutobindedViewModel>()
    val categories: MutableList<ProductCategoryEntity> = mutableListOf()
    val suggestionConfig: MutableList<SuggestionConfig> = mutableListOf()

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

        loadCategories()

        loadConfig()

        completeOnTermsChange()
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
                                            LastQueryHeaderViewModel(
                                                    allRemoveUserQueriesClicked = {
                                                        lastUserSearchQueryViewModels.clear()
                                                        lastSearchQueriesRepository.removeAllUserQueries(accountId)

                                                    }
                                            )
                                    )
                                }
                                lastUserSearchQueryViewModels.add(LastQueryViewModel(lastSearchQuery = lastSearchQuery,
                                                                                     accountId = accountId,
                                                                                     queryClicked = { query ->
                                                                                         onClickLastQueryBehaviorSubject.value = query
                                                                                     },
                                                                                     queryRemoveClicked = { id ->
                                                                                         idsToRemove.add(id)
                                                                                         val indexToRemove = lastUserSearchQueryViewModels
                                                                                                 .indexOfFirst {
                                                                                                     it is LastQueryViewModel && it.lastSearchQuery.id == id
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

    private fun completeOnTermsChange() {
        compositeDisposable += currentTermsBehavior
                .debounce(500, MILLISECONDS)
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
                                        results.map { SearchSuggestionPropositionsViewModel(suggestion = it, searchTerm = searchTerms, onChoose = ::onChooseProposition) }
                                    }
                                    .doOnError(Timber::w)
                                    .onErrorReturn { emptyList() }
                        }
                    }
                }
                .doOnNext { isLoading.set(false) }
                .subscribe({
                               suggestions.clear()
                               suggestions.addAll(it)
                           }, {
                               Timber.e(it)
                               isLoading.set(false)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.currentTermsBehavior()")
                           })
    }

    private fun getSearchObserver(store: Store, searchTerms: String): Single<List<AutobindedViewModel>> {
        if (categories.size == 0){
            loadCategories()
        }
        
        if (suggestionConfig.size == 0){
            loadConfig()
        }

        return productSearchRepository.autocompleteV3(store.id, searchTerms).map {
            getViewModels(it, searchTerms, categories, suggestionConfig)
        }

    }

    fun getViewModels(suggestionsResult: SearchSuggestions, searchTerms: String, cachedCategories: List<ProductCategoryEntity>, suggestionsConfig: List<SuggestionConfig>): List<AutobindedViewModel> {
        val propositionsModels = suggestionsResult.propositions?.map {
            SearchSuggestionPropositionsViewModel(suggestion = it, searchTerm = searchTerms, onChoose = ::onChooseProposition)
        }


        val categoriesModels = suggestionsResult.families?.map { family ->
            val path = getPath(family.id, cachedCategories)

            if (path.isNotEmpty()) {
                SearchSuggestionCategoriesViewModel(path, { categories ->
                    onChoosePath(categories)
                })
            } else null
        }?.filterNotNull()


        return getModelsByConfig(suggestionsConfig, propositionsModels, categoriesModels)
    }

    private fun getModelsByConfig(suggestionsConfig: List<SuggestionConfig>, propositionsModels: List<SearchSuggestionPropositionsViewModel>?, categoriesModels: List<SearchSuggestionCategoriesViewModel>?): List<AutobindedViewModel> {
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
                        listOf()
                    }
                }?.let { list ->
                    //Add models and divider
                    if (list.isNotEmpty()) {
                        addAll(list)
                        add(SearchSuggestionDividerViewModel())
                    }
                }
            }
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
}


/**
 * Unit suggestion
 */
data class SearchSuggestionPropositionsViewModel(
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

    val drawable: Int = 0
}

/**
 * Unit suggestion
 */
data class SearchSuggestionCategoriesViewModel(
        val categories: List<ProductCategory>,
        private val onChoose: (List<ProductCategory>) -> Unit,
        override val layout: Int = R.layout.search_suggestion_shelf,
        override val variable: Int = BR.model) : AutobindedViewModel {

    fun getPath(context: Context): String {
        val pathBuilder = StringBuilder()

        val separator = context.getString(R.string.suggestion_shelves_separator)
        if (categories.size > 1) {
            for (i: Int in 0 until categories.size - 1) {
                pathBuilder.append("${categories[i].name} $separator ")
            }
        }

        return pathBuilder.toString()
    }

    fun getLastCategory(): String {
        return try {
            categories.last().name
        } catch (e: Exception) {
            ""
        }
    }

    fun onSuggestionSelected() {
        onChoose(categories)
    }
}

data class SearchSuggestionDividerViewModel(
        override val layout: Int = R.layout.search_suggestions_divider,
        override val variable: Int = BR.model) : AutobindedViewModel {

}

class LastQueryViewModel(val lastSearchQuery: LastSearchQuery, val accountId: String, private val queryClicked: (String) -> Unit, private val queryRemoveClicked: (Long) -> Unit) : AutobindedViewModel {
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

class LastQueryHeaderViewModel(private val allRemoveUserQueriesClicked: () -> Unit) : AutobindedViewModel {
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
                                                private val suggestionsConfigRepository: SuggestionsConfigRepository) {
    fun supply() = ProductSearchAutocompleteViewModel(productSearchRepository, storesManager, lastSearchQueriesRepository, onlinePreferences, localProductCategoryRepository, suggestionsConfigRepository)
}