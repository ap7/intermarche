package com.intermarche.moninter.ui.account.management.discount

import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.intermarche.moninter.BackgroundDispatcher
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.SCREEN_WINNING_CHALLENGES
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.advantages.BenefitsAdvantages
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.isFrFlavor
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.games.UrlRedirectionData
import com.intermarche.moninter.ui.account.management.AdvantageTileTypeUI
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesActivity.Companion.INSTALL_TIME_KEY
import com.intermarche.moninter.ui.home.LoyaltyBalanceUiState
import com.intermarche.moninter.ui.loyalty.mapToUiState
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.formatPrice
import com.intermarche.moninter.utils.formatPriceFromDecimals
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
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
    override fun <T : ViewModel> create(modelClass: Class<T>, creationExtras: CreationExtras): T {
        return AccountAdvantagesViewModel(
            useCase,
            remoteParamsUseCase,
            creationExtras[DEFAULT_ARGS_KEY]?.getString(INSTALL_TIME_KEY) ?: "",
            creationExtras[DEFAULT_ARGS_KEY]?.getSerializable(
                AccountAdvantagesActivity.ADVANTAGES_REDIRECT_KEY,
            ) as? AccountAdvantagesRedirection,
        ) as T
    }
}

@Suppress("TooManyFunctions")
class AccountAdvantagesViewModel(
    private val useCase: AccountAdvantagesUseCase,
    private val remoteParamsUseCase: RemoteParamsUseCase,
    private val installTime: String,
    private val redirection: AccountAdvantagesRedirection?,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(),
    LifecycleObserver {

    private val _advantageUiState = MutableStateFlow(AccountAdvantageUiState())
    val advantageUiState: StateFlow<AccountAdvantageUiState> = _advantageUiState

    private val _event = MutableSharedFlow<AdvantagesEvent>()
    val event: SharedFlow<AdvantagesEvent> = _event

    init {
        viewModelScope.launch(backgroundDispatcher) {
            _advantageUiState.update {
                it.copy(dateInstall = installTime, redirection = redirection)
            }
        }
    }

    private fun fetchExternalUrls() {
        viewModelScope.launch(backgroundDispatcher) {
            if (FeatureFlippingConfig.isEvouchersEnabled()) {
                useCase.getEVouchersUrl().onSuccess { url ->
                    _advantageUiState.update {
                        it.copy(evoucherUrl = url)
                    }
                }.onFailure {
                    Timber.e(it)
                }
            }
            _advantageUiState.value.dateInstall?.let {
                useCase.getWinningChallengesUrl(it).onSuccess { url ->
                    _advantageUiState.update {
                        it.copy(winningChallengesUrl = url)
                    }
                }.onFailure {
                    Timber.e(it)
                }
            }
            _advantageUiState.value.redirection?.let {
                openExternalUrl(it)
                _advantageUiState.update { it.copy(redirection = null) }
            }
        }
    }

    fun openExternalUrl(redirection: AccountAdvantagesRedirection) {
        viewModelScope.launch(backgroundDispatcher) {
            if (_advantageUiState.value.loyaltyStatus is LoyaltyStatus.Card) {
                val redirectionData = when (redirection) {
                    AccountAdvantagesRedirection.EVOUCHER -> {
                        UrlRedirectionData(
                            _advantageUiState.value.evoucherUrl ?: "",
                            R.string.advantages_title_generic,
                            null,
                        )
                    }

                    AccountAdvantagesRedirection.WINNING_CHALLENGES -> {
                        UrlRedirectionData(
                            _advantageUiState.value.winningChallengesUrl ?: "",
                            R.string.advantages_title_generic,
                            SCREEN_WINNING_CHALLENGES,
                        )
                    }
                }
                _event.emit(AdvantagesEvent.RedirectionData(redirectionData))
            } else {
                _event.emit(AdvantagesEvent.RedirectToIncentive)
            }
        }
    }

    fun prepareAccountAdvantagesInfos() {
        viewModelScope.launch(backgroundDispatcher) {
            getLoyaltyStatus().join()
            fetchExternalUrls()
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
            val loyaltyStatus = _advantageUiState.value.loyaltyStatus
            val listTiles = AdvantageTileTypeUI.values()
                .sortedBy { it.pos }
                .filter {
                    it.isVisible(benefits, loyaltyStatus)
                }
            _advantageUiState.update {
                it.copy(
                    tilesLoading = false,
                    listAdvantagesTiles = listTiles,
                )
            }
        }
    }

    private fun getLoyaltyStatus() =
        viewModelScope.launch(backgroundDispatcher) {
            kotlin.runCatching {
                val status = useCase.getLoyaltyStatus(true).await()
                _advantageUiState.update {
                    it.copy(loyaltyStatus = status)
                }
                if (status is LoyaltyStatus.Card) {
                    getLoyaltyInfos(status.account)
                } else {
                    _advantageUiState.update {
                        it.copy(loyaltyData = State.Success(LoyaltyInfosUIData()))
                    }
                }
                val event = if (status == LoyaltyStatus.SignedOut) {
                    AdvantagesEvent.ForceSignOut
                } else {
                    AdvantagesEvent.UpdateOptionsMenu
                }
                _event.emit(event)
            }.onFailure { throwable ->
                _advantageUiState.update {
                    it.copy(loyaltyData = State.Error(throwable, null))
                }
                Timber.e("Error while fetching loyalty status")
            }
        }

    private fun getLoyaltyInfos(account: Account) =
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
                _advantageUiState.update {
                    it.copy(
                        visitsInfosData = visits,
                        loyaltyData = State.Success(loyalty),
                    )
                }
            }.onFailure { throwable ->
                _advantageUiState.update {
                    it.copy(loyaltyData = State.Error(throwable, null))
                }
                Timber.e("Error while fetching loyalty infos")
            }
        }

    private fun formatLoyaltyInfos(info: LoyaltyState.Infos?): LoyaltyInfosUIData {
        if (info == null) return LoyaltyInfosUIData()
        val balance = if (_advantageUiState.value.loyaltyStatus is LoyaltyStatus.Card) {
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

    private fun getVouchers() = viewModelScope.launch(backgroundDispatcher) {
        useCase.getStoreVoucher().onSuccess { voucher ->
            _advantageUiState.update {
                it.copy(
                    voucherInfosData = VoucherInfosUIData(
                        voucher.coupons.sumOf { it.amount }.formatPrice(),
                        "${voucher.vocation} ${voucher.cityName}",
                    ),
                )
            }
        }.onFailure { Timber.e("Error while fetching vouchers infos") }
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
