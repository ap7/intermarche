package com.intermarche.moninter.ui.account.loyalty.voucher

import android.arch.lifecycle.Lifecycle.Event
import android.arch.lifecycle.LifecycleObserver
import android.arch.lifecycle.OnLifecycleEvent
import android.arch.lifecycle.ViewModel
import android.content.Context
import android.databinding.ObservableArrayList
import android.databinding.ObservableBoolean
import android.databinding.ObservableField
import android.support.v7.widget.GridLayoutManager
import android.support.v7.widget.GridLayoutManager.SpanSizeLookup
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVouchers
import com.intermarche.moninter.domain.loyalty.voucher.GetUserVouchersInteractor
import com.intermarche.moninter.domain.loyalty.voucher.PartialLoadException
import com.intermarche.moninter.domain.loyalty.voucher.SubmitUserVouchersInteractor
import com.intermarche.moninter.domain.loyalty.voucher.isFull
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.PublishSubject
import timber.log.Timber


/**
 * This viewModel is shared across :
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
class UserVouchersViewModel(private val userVouchersInteractor: GetUserVouchersInteractor, private val submitVouchersInteractor: SubmitUserVouchersInteractor) : ViewModel(), LifecycleObserver {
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
    val availableAndFiltersViewModel = VoucherCountAvailableAndFiltersViewModel()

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
                .subscribe({ onLoadSuccess.onNext(Unit) }, { onError.onNext(it) })
    }

    /**
     * Subscribe to view success events
     */
    val onLoadSuccess = PublishSubject.create<Unit>()

    /**
     * Subscribe to view error events
     */
    val onError = PublishSubject.create<Throwable>()

    /**
     * Invoked when too many offers were selected
     */
    val onTooManyOffersSelected = PublishSubject.create<Unit>()

    /**
     * Tells whether or not user is currently adding vouchers to his loyalty card (vouchers are being
     * preloaded)
     */
    fun hasPreloadedVouchers(): Boolean {
        return loadedCountViewModel.hasPreloaded()
    }


    /* ****************************************
     * Listener
     * ****************************************/
    var listener: UserVouchersListener? = null


    interface UserVouchersListener {
        fun onShowDetails(voucher: DownloadableVoucher, voucherView: View)

        //TODO onloadSuccress
        //TODO onError
        //TODO OnTooManyOffersSelected
        //Transforms the publishSubject in listeners
    }


    /* ****************************************
     * Lifecycle
     * ****************************************/

    @OnLifecycleEvent(Event.ON_CREATE)
    fun fetchUserVouchers() {
        compositeDisposable += userVouchersInteractor.getUserVouchers()
                .doOnSubscribe { isLoading.set(true) }
                .doFinally { isLoading.set(false) }
                .subscribeOn(ItmSchedulers.io())
                .subscribe(::showVouchers, ::onError)
    }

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

        errorState.set(null)
    }

    private fun fillAvailableVouchers(vouchers: DownloadableVouchers) {
        availableContents.clear()

        val preloaded = loadedCountViewModel.getPreloaded()
        loadedCountViewModel.loaded = vouchers.loaded
        availableAndFiltersViewModel.available = if (vouchers.isFull) emptyList() else vouchers.available

        when {
            vouchers.available.isEmpty() -> availableContents.add(EmptyStateViewModel(titleRes = string.voucher_none_available_title))
            vouchers.isFull -> availableContents.add(
                    EmptyStateViewModel(
                            titleRes = R.string.voucher_max_loaded_reached_title,
                            infoRes = R.string.voucher_max_loaded_reached_desc,
                            imageRes = R.drawable.img_thumb_up)
            )
            else -> availableContents.addAll(
                    vouchers.available.map {
                        VoucherAvailableItemViewModel(it, true, ::onItemSelectChanged, ::onItemClickListener).apply {

                            selected = preloaded.contains(it)
                        }
                    }
            )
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
            if (!success) {
                onTooManyOffersSelected.onNext(Unit)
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

    private fun onError(throwable: Throwable) {
        Timber.e(throwable)
        errorState.set(
                EmptyStateViewModel(
                        titleRes = throwable.toCommonErrorStringRes(),
                        actions = listOf(ActionViewModel(
                                actionRes = R.string.retry,
                                onClick = ::fetchUserVouchers,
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


class UserVouchersViewModelFactory(private val getUserVouchersInteractor: GetUserVouchersInteractor, private val submitUserVouchersInteractor: SubmitUserVouchersInteractor) {
    fun supply() = UserVouchersViewModel(getUserVouchersInteractor, submitUserVouchersInteractor)
}
