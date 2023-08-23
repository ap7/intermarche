package com.intermarche.moninter.ui.account.management.discount

import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.advantages.BenefitsAdvantages
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.isFrFlavor
import com.intermarche.moninter.isPtFlavor
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.management.AdvantageTileTypeUI
import com.intermarche.moninter.ui.home.LoyaltyBalanceUiState
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.loyalty.mapToUiState
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.formatPrice
import com.intermarche.moninter.utils.formatPriceFromDecimals
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await
import timber.log.Timber

const val MaxVisitNumber = 4
const val MaxVisitBonus = 10
const val RegularBonus = 5

class AccountAdvantagesViewModelFactory(
    private val useCase: AccountAdvantagesUseCase,
    private val remoteParamsUseCase: RemoteParamsUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AccountAdvantagesViewModel(
            useCase,
            remoteParamsUseCase,
        ) as T
    }
}

@Suppress("TooManyFunctions")
class AccountAdvantagesViewModel(
    private val useCase: AccountAdvantagesUseCase,
    private val remoteParamsUseCase: RemoteParamsUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(),
    LifecycleObserver {

    val updateOptionsMenu = MutableLiveData<Boolean>()
    val signedOutRedirection = MutableLiveData<Boolean>()
    val redirectToUrl = MutableLiveData<String>()

    private val _loyaltyState = MutableStateFlow<State<LoyaltyInfosUIData>>(loading())
    val loyaltyState: StateFlow<State<LoyaltyInfosUIData>> = _loyaltyState

    private val _loyaltyStatus = MutableStateFlow<LoyaltyStatus>(LoyaltyStatus.None)
    val loyaltyStatus: StateFlow<LoyaltyStatus> = _loyaltyStatus

    val visitsInfosData = MutableLiveData(if (isPtFlavor()) null else VisitDiscountUIData())
    val voucherInfosData = MutableLiveData(VoucherInfosUIData())

    private val _listAdvantagesTiles = MutableStateFlow<List<AdvantageTileTypeUI>>(emptyList())
    val listAdvantagesTiles: StateFlow<List<AdvantageTileTypeUI>> = _listAdvantagesTiles

    private val _eVouchersUrl = MutableStateFlow("")
    val eVouchersUrl: StateFlow<String> = _eVouchersUrl

    fun getEVouchers(redirect: Boolean) {
        viewModelScope.launch(backgroundDispatcher) {
            if (FeatureFlippingConfig.isEvouchersEnabled()) {
                useCase.getEVouchersUrl().onSuccess {
                    _eVouchersUrl.emit(it)
                    if (redirect) redirectToUrl.postValue(it)
                }
            }
        }
    }

    fun prepareAccountAdvantagesInfos() {
        viewModelScope.launch(backgroundDispatcher) {
            getLoyaltyStatus()
            getVouchers()
            useCase.getBenefits()
                .onSuccess { updateTiles(it) }
                .onFailure {
                    updateTiles()
                    Timber.e("Error while fetching benefits")
                }
        }
    }

    @Suppress("CyclomaticComplexMethod")
    private fun updateTiles(benefits: BenefitsAdvantages? = null) {
        viewModelScope.launch(backgroundDispatcher) {
            val listTiles = AdvantageTileTypeUI.values()
                .sortedBy { it.pos }
                .filter {
                    it.isVisible(benefits, _loyaltyStatus.value)
                }
            _listAdvantagesTiles.emit(listTiles)
        }
    }

    private fun getLoyaltyStatus() {
        viewModelScope.launch(backgroundDispatcher) {
            kotlin.runCatching {
                val status = useCase.getLoyaltyStatus(true).await()
                _loyaltyStatus.emit(status)
                updateOptionsMenu.postValue(true)
                if (status is LoyaltyStatus.Card) {
                    getLoyaltyInfos(status.account)
                } else {
                    _loyaltyState.emit(State.Success(LoyaltyInfosUIData()))
                }
                if (status == LoyaltyStatus.SignedOut) signedOutRedirection.postValue(true)
            }.onFailure {
                _loyaltyState.emit(State.Error(it, null))
                Timber.e("Error while fetching loyalty status")
            }
        }
    }

    private fun getLoyaltyInfos(account: Account) {
        viewModelScope.launch(backgroundDispatcher) {
            kotlin.runCatching {
                val loyaltyInfos = useCase.getLoyaltyInfos(account).await()

                val visits = if (isFrFlavor()) {
                    val visitsMax = remoteParamsUseCase.getRemoteNumberVisitToBonus().await()
                    val currentMonth = useCase.getCurrentMonth().await()
                    formatVisitsInfos(loyaltyInfos.infos, visitsMax, currentMonth)
                } else {
                    null
                }

                val loyalty = formatLoyaltyInfos(loyaltyInfos.infos)

                _loyaltyState.emit(State.Success(loyalty))
                visitsInfosData.postValue(visits)
            }.onFailure {
                _loyaltyState.emit(State.Error(it, null))
                Timber.e("Error while fetching loyalty infos")
            }
        }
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

        return LoyaltyInfosUIData(
            balance,
            balanceDate,
            balanceReset,
            dateReset,
            info.balanceList.map {
                it.mapToUiState()
            },
        )
    }

    private fun getVouchers() {
        viewModelScope.launch(backgroundDispatcher) {
            useCase.getStoreVoucher().onSuccess { voucher ->
                voucherInfosData.postValue(
                    VoucherInfosUIData(
                        voucher.coupons.sumOf { it.amount }.formatPrice(),
                        "${voucher.vocation} ${voucher.cityName}",
                    ),
                )
            }.onFailure { Timber.e("Error while fetching vouchers infos") }
        }
    }
}

data class LoyaltyInfosUIData(
    val amount: String = "-",
    val computedDate: String = "",
    val resetAmount: String? = null,
    val resetUseDate: String? = null,
    val balanceUiState: List<LoyaltyBalanceUiState> = emptyList(),
)

data class VoucherInfosUIData(
    val amount: String? = 0.0.formatPrice(),
    val store: String? = null,
)
