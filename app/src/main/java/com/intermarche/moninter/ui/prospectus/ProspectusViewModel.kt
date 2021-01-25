package com.intermarche.moninter.ui.prospectus

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.GridLayoutManager
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.prospectus.ProspectusUniverse
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.account.signup.StoreNotSelectedException
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel.Mode.GRID
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel.Mode.LIST
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel.Mode.SINGLE
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign


class ProspectusViewModel(val title: String,
                          val id: Int,
                          private val prospectusProviderUseCase: ProspectusProviderUseCase,
                          private val userStoresManager: UserStoresManager,
                          val productsViewModel: ProspectusProductListViewModel) : ViewModel(), LifecycleObserver {

    /* *********************************************
     * Exposed pagination
     * *********************************************/

    /**
     * Proxy value for [firstPageShown] in single page viewer
     */
    var uniquePageShown: Int
        set(value) {
            if (firstPageShown == value && lastPageShown == value) return
            lastPageShown = value
            firstPageShown = value
        }
        get() = firstPageShown

    /**
     * First page currently visible on screen
     */
    var firstPageShown: Int = 0
        set(value) {
            field = value
            updatePagePositionDisplay()
        }

    /**
     * Last page visible on screen
     */
    var lastPageShown: Int = 0
        set(value) {
            field = value
            updatePagePositionDisplay()
        }

    /* *********************************************
     * Listener
     * *********************************************/

    /**
     * Activity/Fragment listener
     */
    interface Listener {
        fun onSinglePageChosen()
        fun onGridPageChosen()
        fun onSortedListChosen()
        fun onShowBrandFilters()
        fun onShowUniverseFilters()
        fun onFiltersBack(): Boolean
        fun onFiltersApply(brands: Set<String>, universes: Set<ProspectusUniverse>)
    }

    var listener: Listener? = null

    //================================================
    // LifeCycle
    //================================================
    private val disposables = CompositeDisposable()

    init {
        productsViewModel.filtersViewModel.listener = object : ProspectusProductFiltersViewModel.Listener {
            override fun onShowBrandFilters() {
                listener?.onShowBrandFilters()
            }

            override fun onShowUniverseFilters() {
                listener?.onShowUniverseFilters()
            }
        }
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_CREATE)
    fun refreshData() {
        isLoading.set(true)
        disposables += userStoresManager.observeStoreStatus()
                .flatMapSingle { storeStatus ->
                    when (storeStatus) {
                        is StorePresent -> prospectusProviderUseCase.getProspectus(storeStatus.store.id, id)
                        else -> throw StoreNotSelectedException()
                    }
                }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(::showProspectus, ::onError)
        productsViewModel.refreshData()
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    fun onDestroy() {
        disposables.clear()
        productsViewModel.tearDown()
    }

    /* *********************************************
     * Internal
     * *********************************************/

    /**
     * Count number of prospectus
     */
    private var count = 0
        set(value) {
            field = value
            updatePagePositionDisplay()
        }

    private fun showProspectus(prospectus: Prospectus) {
        isLoading.set(false)
        emptyState.set(null)

        prospectusPages.clear()
        prospectusPages.addAll(prospectus.pages.map { it.pageImageUrl })

        prospectusThumbnails.clear()
        prospectusThumbnails.addAll(prospectus.pages.map { ProspectusThumbnailViewModel(it, onItemClick = ::showSingleProspectusPage) })

        count = prospectus.pages.count()

        when (mode.get()) {
            Mode.SINGLE -> listener?.onSinglePageChosen()
            Mode.GRID -> listener?.onGridPageChosen()
            Mode.LIST -> listener?.onSortedListChosen()
        }
    }

    private fun showSingleProspectusPage(prospectusPage: ProspectusPage) {
        onSinglePageChosen(prospectusPage.position)
    }

    private fun onError(throwable: Throwable) {
        isLoading.set(false)
        emptyState.set(EmptyStateViewModel(titleRes = throwable.toCommonErrorStringRes(false),
                                           actions = listOf(ActionViewModel(actionRes = R.string.retry, onClick = ::refreshData, isPrimary = false))))
    }

    //================================================
    // Commons
    //================================================
    val emptyState = ObservableField<EmptyStateViewModel>()
    val isLoading = ObservableBoolean(false)
    val pagePositionDisplay = ObservableField("1/$count")

    private fun updatePagePositionDisplay() {
        if (firstPageShown != lastPageShown) pagePositionDisplay.set("${firstPageShown + 1}-${lastPageShown + 1}/$count")
        else pagePositionDisplay.set("${firstPageShown + 1}/$count")
    }

    //================================================
    // Viewer mode
    //================================================
    val mode = ObservableField<Mode>(SINGLE)

    enum class Mode {
        SINGLE, GRID, LIST
    }

    @JvmOverloads
    fun onSinglePageChosen(position: Int = firstPageShown) {
        firstPageShown = position
        listener?.onSinglePageChosen()
        mode.set(SINGLE)
    }

    @JvmOverloads
    fun onGridPageChosen(position: Int = firstPageShown) {
        firstPageShown = position
        listener?.onGridPageChosen()
        mode.set(GRID)
    }

    @JvmOverloads
    fun onSortedListChosen(position: Int = firstPageShown) {
        firstPageShown = position
        listener?.onSortedListChosen()
        mode.set(LIST)
    }

    /* *********************************************
     * Single
     * *********************************************/
    val prospectusPages = ObservableArrayList<String>()

    /* *********************************************
     * Grid
     * *********************************************/
    fun getLayoutManager(context: Context) = GridLayoutManager(context, 2)

    val prospectusThumbnails = ObservableArrayList<AutobindedViewModel>()

    /* *********************************************
     * Filters
     * *********************************************/
    val isFiltersOpened = ObservableBoolean(false)

    fun openFilters() {
        isFiltersOpened.set(true)
    }

    fun onApplyFilters() {
        listener?.onFiltersBack()
        listener?.onFiltersApply(productsViewModel.filtersViewModel.checkedBrands, productsViewModel.filtersViewModel.checkedUniverses)
        isFiltersOpened.set(false)
    }

    fun onUpPressed() {
        if (listener?.onFiltersBack() == false) {
            isFiltersOpened.set(false)
        }
    }
}


/**
 * Thumbnail viewModel
 */
class ProspectusThumbnailViewModel(private val item: ProspectusPage,
                                   private val onItemClick: ((ProspectusPage) -> Unit),
                                   override val layout: Int = R.layout.prospectus_thumbnail_item,
                                   override val variable: Int = BR.model) : AutobindedViewModel {
    val imageUrl = item.pageImageUrl

    fun onProspectusPageClick() {
        onItemClick(item)
    }
}

/* *********************************************
 * Factory part
 * *********************************************/

class ProspectusViewModelFactory(private val prospectusProviderUseCase: ProspectusProviderUseCase,
                                 private val userStoresManager: UserStoresManager) {
    fun supply(prospectusTitle: String, prospectusId: Int) = ProspectusViewModel(id = prospectusId,
                                                                                 title = prospectusTitle,
                                                                                 prospectusProviderUseCase = prospectusProviderUseCase,
                                                                                 userStoresManager = userStoresManager,
                                                                                 productsViewModel = ProspectusProductListViewModel(prospectusId, prospectusProviderUseCase, ProspectusProductFiltersViewModel(), userStoresManager))
}


