package com.intermarche.moninter.ui.search

import android.arch.lifecycle.Lifecycle
import android.arch.lifecycle.LifecycleObserver
import android.arch.lifecycle.OnLifecycleEvent
import android.arch.lifecycle.ViewModel
import android.content.Context
import android.databinding.ObservableArrayList
import android.databinding.ObservableBoolean
import android.support.annotation.VisibleForTesting
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.RecyclerView.ItemDecoration
import android.support.v7.widget.RecyclerView.VERTICAL
import android.text.Spannable
import android.text.style.TextAppearanceSpan
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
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
                                         private val storesManager: UserStoresManager) : ViewModel(), LifecycleObserver {

    /* *********************************************
     * Exposed
     * *********************************************/
    val isLoading = ObservableBoolean(false)

    val suggestions = ObservableArrayList<AutobindedViewModel>()

    var terms: String = ""
        set(value) {
            field = value
            currentTermsBehavior.onNext(value)
        }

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

    /* *********************************************
     * Lifecycle
     * *********************************************/
    @OnLifecycleEvent(Lifecycle.Event.ON_CREATE)
    fun init() {
        compositeDisposable += storesManager.observeStoreStatus()
                .subscribeOn(ItmSchedulers.io())
                .filter { it is StorePresent }
                .cast(StorePresent::class.java)
                .map { it.store }
                .subscribe { currentStore.onNext(it) }

        completeOnTermsChange()
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    fun clear() = onCleared()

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
                .subscribe {
                    suggestions.clear()
                    suggestions.addAll(it)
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

/* *********************************************
 * Factory
 * *********************************************/

class ProductSearchAutocompleteViewModelFactory(private val productSearchRepository: ProductSearchRepository,
                                                private val storesManager: UserStoresManager) {
    fun supply() = ProductSearchAutocompleteViewModel(productSearchRepository, storesManager)
}