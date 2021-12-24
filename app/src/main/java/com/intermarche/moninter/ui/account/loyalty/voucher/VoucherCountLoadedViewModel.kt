package com.intermarche.moninter.ui.account.loyalty.voucher

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.maxLoadedVouchers
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter

class VoucherCountLoadedViewModel(
    override val layout: Int = R.layout.voucher_count_loaded,
    override val variable: Int = BR.model
) : BaseObservable(), AutobindedViewModel {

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

    fun preload(item: DownloadableVoucher): Boolean {
        return when {
            preLoaded.contains(item) -> true
            ongoingLoadedCount >= maxLoadedVouchers -> false
            else -> {
                preLoaded.add(item)
                notifyChange()
                true
            }
        }
    }

    fun unload(item: DownloadableVoucher) {
        preLoaded.remove(item)
        notifyChange()
    }

    fun clearPreloaded() {
        preLoaded.clear()
        notifyChange()
    }

    fun getPreloaded(): Set<DownloadableVoucher> = preLoaded.toSet()

    fun hasPreloaded(): Boolean = preLoaded.isNotEmpty()

    /* *********************************************
     * Exposed for databinding
     * *********************************************/

    /**
     * Max items (business rule)
     */
    val max = maxLoadedVouchers
    val displayedMax = max.toString()

    /**
     * Already loaded
     */
    val loadedCount
        @Bindable
        get() = loaded.size

    /**
     * What user just selected
     */
    val preLoadedCount: Int
        @Bindable
        get() = preLoaded.size

    /**
     * Total preloaded + loaded
     */
    val ongoingLoadedCount: Int
        @Bindable
        get() = preLoadedCount + loadedCount

    /**
     * How many remains to be added
     */
    val remainingCount: Int
        @Bindable
        get() = maxLoadedVouchers - ongoingLoadedCount

    /**
     * Is it full already ? Does not count what is preloaded, only loaded items.
     */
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
