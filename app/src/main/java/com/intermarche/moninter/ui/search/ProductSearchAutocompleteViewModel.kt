package com.intermarche.moninter.ui.search

import android.content.Context
import android.text.Spannable
import android.text.style.TextAppearanceSpan
import androidx.annotation.VisibleForTesting
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import androidx.recyclerview.widget.RecyclerView.VERTICAL
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.search.LastSearchQuery
import com.intermarche.moninter.domain.search.UserLastSearchQueriesRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.HISTORIC_SEARCH
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.android.toSpannable
import com.intermarche.moninter.utils.android.withSpan
import com.jakewharton.rxrelay2.BehaviorRelay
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
                                         private val onlinePreferences: OnlinePreferences) : ViewModel(), LifecycleObserver {

    /* *********************************************
     * Exposed
     * *********************************************/
    val isLoading = ObservableBoolean(false)

    val suggestions = ObservableArrayList<AutobindedViewModel>()
    val lastUserSearchQueryViewModels = ObservableArrayList<AutobindedViewModel>()

    var terms: String = ""
        set(value) {
            field = value
            currentTermsBehavior.onNext(value)
        }
    val onClickLastQueryBehaviorSubject: BehaviorRelay<String> = BehaviorRelay.create<String>()
    fun getDecorations(context: Context): Collection<ItemDecoration> = listOf(
            DividerItemDecoration(context, VERTICAL).apply {
                setDrawable(context.getDrawable(R.drawable.recyclerview_horizontal_divider))
            }
    )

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
        if (LocalFeatureFlipping.isFeatureActivated(HISTORIC_SEARCH)) {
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
                                                                                             onClickLastQueryBehaviorSubject.accept(query)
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

                        else -> productSearchRepository.autocomplete(store.id, searchTerms)
                                .map { results ->
                                    results.map { SearchSuggestionViewModel(suggestion = it, searchTerm = searchTerms, onChoose = ::onChoose) }
                                }
                                .doOnError(Timber::w)
                                .onErrorReturn { emptyList() }
                    }
                }
                .doOnNext { isLoading.set(false) }
                .subscribe({
                               suggestions.clear()
                               suggestions.addAll(it)
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.currentTermsBehavior()")
                           })
    }

    fun saveLastQuery(query: String) {
        val accountId = onlinePreferences.getAuthProfile()?.accountId
        if (accountId != null) {
            lastSearchQueriesRepository.addToLastUserQueries(accountId = accountId, query = query)
                    .subscribe({
                                   Timber.e("data added to data base")
                                   loadUserQueries()
                               }, {
                                   Timber.e(it.toString())
                               })

        }
    }

    private fun onChoose(suggestion: String) {
        listener?.onSuggestionChosen(suggestion)
    }
}


/**
 * Unit suggestion
 */
data class SearchSuggestionViewModel(
        private val searchTerm: String,
        @VisibleForTesting val suggestion: String,
        private val onChoose: (String) -> Unit,
        override val layout: Int = R.layout.product_search_suggestion,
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
                                                private val onlinePreferences: OnlinePreferences) {
    fun supply() = ProductSearchAutocompleteViewModel(productSearchRepository, storesManager, lastSearchQueriesRepository, onlinePreferences)
}