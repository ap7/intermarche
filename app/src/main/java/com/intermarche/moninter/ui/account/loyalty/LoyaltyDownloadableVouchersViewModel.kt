package com.intermarche.moninter.ui.account.loyalty

import android.content.Context
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.style.ImageSpan
import android.view.View
import android.widget.Button
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVouchers
import com.intermarche.moninter.domain.loyalty.voucher.GetUserVouchersInteractor
import com.intermarche.moninter.domain.loyalty.voucher.maxLoadedVouchers
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.withAppearance
import com.intermarche.moninter.utils.android.withSpan
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class LoyaltyDownloadableVouchersViewModel(
    private val userVouchersInteractor: GetUserVouchersInteractor
) {

    /* ****************************************
     * Listener
     * ****************************************/
    interface Listener {
        fun onShowMore(isMaximumReached: Boolean, isPressOnZone: Boolean)
    }

    var listener: Listener? = null

    /* ****************************************
     * Lifecycle
     * ****************************************/
    private val compositeDisposable = CompositeDisposable()

    /**
     * Invoked when parent viewModel calls it.
     */
    fun load(force: Boolean) {
        compositeDisposable += userVouchersInteractor.getUserVouchers(force)
            .doOnSubscribe { isLoading.set(true) }
            .doFinally { isLoading.set(false) }
            .doOnError(Timber::e)
            .subscribeOn(ItmSchedulers.io())
            .subscribe(
                ::onSuccess,
                ::onError
            )
    }

    /**
     * Invoked when viewModel is not used anymore
     */
    fun tearDown() = compositeDisposable.clear()

    /* ****************************************
     * Exposed
     * ****************************************/
    val error = ObservableInt(0)
    val hasData = ObservableBoolean(false)
    val isLoading = ObservableBoolean(false)
    val loadedAmount = ObservableField<String>()
    val countOffers = ObservableInt(0)
    val maxOffers = maxLoadedVouchers
    val isFirstUseMode = ObservableBoolean(false)

    /**
     * User clicked on it to see details
     */
    fun onShowMore(view: View) = listener?.onShowMore(
        isMaximumReached = countOffers.get() == maxOffers,
        isPressOnZone = view !is Button
    )

    /**
     * First load failed, then retry.
     */
    fun onRetry() = load(false)

    /* *********************************************
     * Formatting
     * *********************************************/
    fun formatCountOffers(context: Context, count: Int, max: Int): CharSequence =
        SpannableStringBuilder().apply {
            if (count == max) {
                append(
                    SpannableString(" ").withSpan(
                        ImageSpan(
                            context,
                            R.drawable.img_thumb_up_voucher
                        )
                    )
                )
                append("\n")
                append(
                    context.getString(R.string.loyalty_voucher_congrats).withAppearance(
                        context,
                        R.style.AppTheme_TextAppearance_VoucherProgress_Count
                    )
                )
            } else {
                append(
                    count.toString().withAppearance(
                        context,
                        R.style.AppTheme_TextAppearance_VoucherProgress_Count_Big
                    )
                )
                append(
                    "/$max".withAppearance(
                        context,
                        R.style.AppTheme_TextAppearance_VoucherProgress_Max
                    )
                )
                append("\n")
                append(
                    context.getString(R.string.loyalty_voucher_offers)
                        .withAppearance(context, R.style.AppTheme_TextAppearance_VoucherProgress)
                )
            }
        }

    fun formatCountOffersContentDesc(context: Context, count: Int, max: Int): CharSequence =
        if (count == max) {
            context.getString(R.string.loyalty_voucher_full_offers_content_desc, max)
        } else {
            context.getString(R.string.loyalty_voucher_count_offers_content_desc, count, max)
        }

    fun formatTitleSentence(context: Context, count: Int, max: Int, amount: String?): CharSequence =
        amount?.let {
            if (count == max) {
                context.getString(R.string.loyalty_voucher_complete, count, max, it)
            } else {
                context.getString(R.string.loyalty_voucher_amount, it)
            }
        } ?: ""

    fun formatInfoSentence(context: Context, count: Int, max: Int, amount: String?): CharSequence =
        context.getString(R.string.loyalty_voucher_in_card_advantages)

    fun formatCtaSentence(context: Context, count: Int, max: Int): CharSequence =
        if (count == max) {
            context.getString(R.string.loyalty_vouchers_access_complete_offers_cta)
        } else {
            context.getString(R.string.loyalty_vouchers_access_offers_cta)
        }

    /* ****************************************
     * Business
     * ****************************************/
    private fun onSuccess(downloadableVouchers: DownloadableVouchers) {
        error.set(0)
        val amount = downloadableVouchers.loaded.sumOf { it.amount }
        loadedAmount.set(PriceFormatter.format(countryLocale, currency, amount, true))
        countOffers.set(downloadableVouchers.loaded.size)
        isFirstUseMode.set(downloadableVouchers.loaded.isEmpty())
        hasData.set(true)
    }

    private fun onError(throwable: Throwable) {
        hasData.set(false)
        error.set(throwable.toCommonErrorStringRes())
    }
}
