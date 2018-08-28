package com.intermarche.moninter.ui.account.loyalty.voucher

import android.databinding.BaseObservable
import android.databinding.Bindable
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.maxLoadedVouchers
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter

class VoucherCountLoadedViewModel(override val layout: Int = R.layout.voucher_count_loaded, override val variable: Int = BR.model) : BaseObservable(), AutobindedViewModel {

    companion object {
        private val MONTH_FORMAT = DateTimeFormatter.ofPattern("MMMM")
    }

    /**
     * Loaded vouchers. Those vouchers cannot be unloaded.
     */
    var loaded: List<DownloadableVoucher> = emptyList()
        set(value) {
            field = value
            notifyChange()
        }


    private var preLoaded = mutableSetOf<DownloadableVoucher>()

    fun preload(item: DownloadableVoucher) {
        preLoaded.add(item)
        notifyChange()
    }

    fun unload(item: DownloadableVoucher) {
        preLoaded.remove(item)
        notifyChange()
    }

    /* *********************************************
     * Exposed for databinding
     * *********************************************/

    /**
     * Max items (business rule)
     */
    val max = maxLoadedVouchers
    val displayedMax = max.toString()

    val loadedCount
        @Bindable
        get() = loaded.size

    val ongoingLoadedCount: Int
        @Bindable
        get() = preLoaded.size

    val full: Boolean
        @Bindable
        get() = loaded.size >= maxLoadedVouchers

    /**
     * Remaining offers
     */
    val remainingTextRes: Int
        @Bindable
        get() {
            return if (full) {
                R.string.voucher_none_remaining
            } else {
                R.string.voucher_loadable_remaining
            }
        }

    val remainingTextArgs: Array<Any>
        @Bindable
        get() = arrayOf(max - loadedCount, LocalDate.now().format(MONTH_FORMAT))
}