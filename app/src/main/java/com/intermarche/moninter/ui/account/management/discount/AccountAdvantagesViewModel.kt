package com.intermarche.moninter.ui.account.management.discount

import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.coupon.StoreCoupons
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.formatPrice
import com.intermarche.moninter.utils.formatPriceFromDecimals
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class AccountAdvantagesViewModelFactory(
    private val useCase: AccountAdvantagesUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return AccountAdvantagesViewModel(
            useCase,
        ) as T
    }
}

class AccountAdvantagesViewModel(
    private val useCase: AccountAdvantagesUseCase
) : ViewModel(),
    LifecycleObserver {

    private val compositeDisposable = CompositeDisposable()

    val loyaltyStatus = MutableLiveData<LoyaltyStatus>()

    val loyaltyInfosData = MutableLiveData(LoyaltyInfosUIData())
    val voucherInfosData = MutableLiveData(VoucherInfosUIData())

    fun getInfos() {
        getLoyaltyStatus()
        getVouchers()
    }

    private fun getLoyaltyStatus() {
        compositeDisposable += useCase.getLoyaltyStatus()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ status ->
                loyaltyStatus.value = status
                if (status is LoyaltyStatus.Card) {
                    getLoyaltyInfos(status.account)
                }
            }, {
                loyaltyStatus.value = LoyaltyStatus.None
                Timber.e("Error while fetching loyalty status")
            })
    }

    private fun getLoyaltyInfos(account: Account) {
        compositeDisposable += useCase
            .getLoyaltyInfos(account)
            .map {
                formatLoyaltyInfos(it.infos)
            }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                loyaltyInfosData.value = it
            }, {
                Timber.e("Error while fetching loyalty infos")
            })
    }

    private fun formatLoyaltyInfos(info: LoyaltyState.Infos?): LoyaltyInfosUIData {
        if (info == null) return LoyaltyInfosUIData()
        val balance = if (loyaltyStatus.value is LoyaltyStatus.Card) {
            info.balance.formatPriceFromDecimals()
        } else {
            "-"
        }
        val balanceDate = DateFormatter.format(info.dateTime)

        var balanceReset: String? = null
        var dateReset: String? = null
        info.balanceReset?.let {
            if (it.amount != 0) {
                balanceReset = it.amount.formatPriceFromDecimals()
                info.balanceReset?.endDate?.let {
                    dateReset = DateFormatter.format(it)
                }
            }
        }
        return LoyaltyInfosUIData(balance, balanceDate, balanceReset, dateReset)
    }

    private fun getVouchers() {
        compositeDisposable += useCase
            .getVouchersInfosForStore()
            .map {
                formatVoucherInfo(it)
            }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                voucherInfosData.value = it
            }, {
                Timber.e("Error while fetching loyalty infos")
            })
    }

    private fun formatVoucherInfo(voucher: StoreCoupons): VoucherInfosUIData {
        return VoucherInfosUIData(
            voucher.coupons.sumOf { it.amount }.formatPrice(),
            voucher.vocation + " " + voucher.cityName
        )
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}

data class LoyaltyInfosUIData(
    val amount: String = "-",
    val computedDate: String = "",
    val resetAmount: String? = null,
    val resetUseDate: String? = null
)

data class VoucherInfosUIData(
    val amount: String? = 0.0.formatPrice(),
    val store: String? = null
)
