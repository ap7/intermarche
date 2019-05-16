package com.intermarche.moninter.ui.account.loyalty.voucher

import android.content.Context
import android.view.View
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle.Event
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.GridLayoutManager.SpanSizeLookup
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVouchers
import com.intermarche.moninter.domain.loyalty.voucher.GetUserVouchersInteractor
import com.intermarche.moninter.domain.loyalty.voucher.PartialLoadException
import com.intermarche.moninter.domain.loyalty.voucher.SubmitUserVouchersInteractor
import com.intermarche.moninter.domain.loyalty.voucher.VoucherFilteringRules
import com.intermarche.moninter.domain.loyalty.voucher.isFull
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber


/**
 * This barCodeviewModel is shared across :
 * - [DownloadableVouchersActivity]
 * - [AvailableVouchersFragment]
 * - [LoadedVouchersFragment]
 *
 * Advantages :
 * - 1 unique loading that is bound to activity lifecycle
 * - data is kept upon swapping fragments
 * - coherence/consistence between all parts of screen that display the same data with different angles (count vouchers,
 * count remaining, amounts, loaded VS available, etc...) => avoid all inconsistency because the model is a
 * unit-tested singleton.
 */
class UserVouchersViewModel(private val userVouchersInteractor: GetUserVouchersInteractor,
                            private val voucherFilteringRules: VoucherFilteringRules,
                            private val submitVouchersInteractor: SubmitUserVouchersInteractor) : ViewModel(), LifecycleObserver {
    private val compositeDisposable = CompositeDisposable()

    /* ****************************************
     * Exposed
     * ****************************************/
    /**
     * Contents of the list in "Available" tab
     */
    val availableContents = ObservableArrayList<AutobindedViewModel>()
    val hasAvailableContents = ObservableBoolean(false)


    fun getAvailableLayoutManager(context: Context) = GridLayoutManager(context, 2).apply {
        spanSizeLookup = object : SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return when (availableContents[position]) {
                    is VoucherAvailableItemViewModel -> 1
                    else -> 2
                }
            }
        }
    }

    /**
     * Header : how many items are loaded / available / until when ...
     */
    val loadedCountViewModel = VoucherCountLoadedViewModel()

    /**
     * Header : how many items are available + manage filters
     */
    val availableAndFiltersViewModel = VoucherCountAvailableAndFiltersViewModel(voucherFilterRules = voucherFilteringRules,
                                                                                onFilterButtonClick = ::onFilterClick,
                                                                                onOpenFilterClick = ::onOpenFilterClick,
                                                                                onNewFilterSelected = ::updateAvailableContent,
                                                                                onBackClick = ::onBackClick)


    /**
     * Contents of the list in "Loaded" tab
     */
    val loadedContents = ObservableArrayList<AutobindedViewModel>()

    fun getLoadedLayoutManager(context: Context) = GridLayoutManager(context, 2).apply {
        spanSizeLookup = object : SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return when (loadedContents[position]) {
                    is VoucherAvailableItemViewModel -> 1
                    else -> 2
                }
            }
        }
    }

    /**
     * Global error
     */
    val errorState = ObservableField<EmptyStateViewModel>()

    /**
     * Global loading state
     */
    val isLoading = ObservableBoolean(false)

    /**
     * Called when user chose to submit his vouchers
     */
    fun submitPreloadedVouchers() {
        compositeDisposable += submitVouchersInteractor.loadVouchers(loadedCountViewModel.getPreloaded())
                .doOnSubscribe { isLoading.set(true) }
                .doFinally { isLoading.set(false) }
                .doOnError {
                    when (it) {
                        is PartialLoadException -> clearSelectionAndReload()
                    }
                }
                .doOnComplete(::clearSelectionAndReload)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ listener?.onLoadSuccess() }, { listener?.onLoadError(it) })
    }

    /**
     * Tells whether or not user is currently adding vouchers to his loyalty card (vouchers are being
     * preloaded)
     */
    fun hasPreloadedVouchers(): Boolean {
        return loadedCountViewModel.hasPreloaded()
    }

    @Suppress("MoveLambdaOutsideParentheses")
    fun refreshData(force: Boolean) {
        compositeDisposable += userVouchersInteractor.getUserVouchers(force)
                .doOnSubscribe { isLoading.set(true) }
                .doFinally { isLoading.set(false) }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(::showVouchers, { onError(it, force) })
    }

    /* ****************************************
     * Listener
     * ****************************************/
    var listener: UserVouchersListener? = null

    interface UserVouchersListener {
        fun onShowDetails(voucher: DownloadableVoucher, voucherView: View)
        fun onLoadSuccess()
        fun onLoadError(throwable: Throwable)
        fun onTooManyOffersSelected()
        fun onVoucherSelected()
        fun onChangeFilterView(showMainFilterView: Boolean = false)
    }


    /* ****************************************
     * Lifecycle
     * ****************************************/

    @OnLifecycleEvent(Event.ON_CREATE)
    fun fetchUserVouchers() = refreshData(false)

    @OnLifecycleEvent(Event.ON_DESTROY)
    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    /* ****************************************
     * Internal
     * ****************************************/
    private val loadedHeader = VoucherLoadedHeaderViewModel()

    private fun showVouchers(vouchers: DownloadableVouchers) {
        fillAvailableVouchers(vouchers)
        fillLoadedVouchers(vouchers)
        fillFilters(vouchers)
        errorState.set(null)
    }

    private fun fillFilters(vouchers: DownloadableVouchers) {
        availableAndFiltersViewModel.setFilters(brands = vouchers.brands, categories = vouchers.categories)
    }


    private fun fillAvailableVouchers(vouchers: DownloadableVouchers) {
        availableContents.clear()

        loadedCountViewModel.loaded = vouchers.loaded
        availableAndFiltersViewModel.available = if (vouchers.isFull) emptyList() else vouchers.available

        when {
            vouchers.available.isEmpty() -> availableContents.add(EmptyStateViewModel(titleRes = string.voucher_none_available_title))
            vouchers.isFull -> {
                availableContents.add(
                        EmptyStateViewModel(
                                titleRes = R.string.voucher_max_loaded_reached_title,
                                infoRes = R.string.voucher_max_loaded_reached_desc,
                                imageRes = R.drawable.img_thumb_up)
                )

            }
            else -> {
                availableAndFiltersViewModel.allVouchers = if (vouchers.isFull) emptyList() else vouchers.available
                updateAvailableContent()
            }
        }
        hasAvailableContents.set(true)
    }

    private fun fillLoadedVouchers(vouchers: DownloadableVouchers) {
        loadedContents.clear()

        loadedHeader.loaded = vouchers.loaded

        if (vouchers.loaded.isEmpty()) {
            loadedContents.add(EmptyStateViewModel(
                    titleRes = R.string.voucher_loaded_none,
                    infoRes = R.string.voucher_loaded_none_desc,
                    imageRes = R.drawable.img_voucher_none_loaded
            ))
        } else {
            loadedContents.add(loadedHeader)

            loadedContents.addAll(
                    vouchers.loaded.map { VoucherAvailableItemViewModel(it, false, onItemClick = ::onItemClickListener) }
            )
        }
    }


    private fun onItemSelectChanged(item: DownloadableVoucher, isSelected: Boolean): Boolean {
        return if (isSelected) {
            val success = loadedCountViewModel.preload(item)
            listener?.onVoucherSelected()
            if (!success) {
                listener?.onTooManyOffersSelected()
            }
            success
        } else {
            loadedCountViewModel.unload(item)
            true
        }
    }

    private fun onItemClickListener(voucher: DownloadableVoucher, voucherItemView: View) {
        listener?.onShowDetails(voucher, voucherItemView)
    }

    private fun onFilterClick() {
        listener?.onChangeFilterView(true)
        availableAndFiltersViewModel.isDrawerOpen.set(true)
    }


    private fun onOpenFilterClick() {
        listener?.onChangeFilterView()
    }


    private fun onBackClick() {
        listener?.onChangeFilterView()
    }


    private fun updateAvailableContent() {
        val preloaded = loadedCountViewModel.getPreloaded()
        availableContents.clear()
        val contentsWithFilter = voucherFilteringRules.filter(availableAndFiltersViewModel.allVouchers, availableAndFiltersViewModel.addedFiltersList)
        availableContents.addAll(
                contentsWithFilter.map {
                    VoucherAvailableItemViewModel(it, true, ::onItemSelectChanged, ::onItemClickListener).apply {
                        selected = preloaded.contains(it)
                    }
                }

        )
        availableAndFiltersViewModel.available = contentsWithFilter.toList()

    }

    private fun onError(throwable: Throwable, wasForcing: Boolean) {
        Timber.e(throwable)
        errorState.set(
                EmptyStateViewModel(
                        titleRes = throwable.toCommonErrorStringRes(),
                        actions = listOf(ActionViewModel(
                                actionRes = R.string.retry,
                                onClick = { refreshData(wasForcing) },
                                isPrimary = false
                        ))
                )
        )
        hasAvailableContents.set(false)
    }

    private fun clearSelectionAndReload() {
        loadedCountViewModel.clearPreloaded()
        fetchUserVouchers()
    }

}


class UserVouchersViewModelFactory(private val getUserVouchersInteractor: GetUserVouchersInteractor, private val voucherFilteringRules: VoucherFilteringRules, private val submitUserVouchersInteractor: SubmitUserVouchersInteractor) {
    fun supply() = UserVouchersViewModel(getUserVouchersInteractor, voucherFilteringRules, submitUserVouchersInteractor)
}
