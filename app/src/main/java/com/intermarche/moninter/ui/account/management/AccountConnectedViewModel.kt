package com.intermarche.moninter.ui.account.management

import androidx.annotation.Keep
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.account.SignOutUseCase
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.bilanconso.SavingsUseCase
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.order.ItmOrdersUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.home.toLabel
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.smartconsoDesignSystem.InnitColors
import com.intermarche.moninter.ui.toState
import com.intermarche.moninter.utils.defaultZone
import com.intermarche.moninter.utils.formatPrice
import com.intermarche.moninter.utils.formatPriceFromDecimals
import com.intermarche.moninter.utils.now
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.openid.appauth.AppAuthConfiguration
import timber.log.Timber

@Suppress("LongParameterList")
class AccountConnectedViewModel(
    private val itmOrdersUseCase: ItmOrdersUseCase,
    private val advantagesUseCase: AccountAdvantagesUseCase,
    private val savingsUseCase: SavingsUseCase,
    appAuthConfiguration: AppAuthConfiguration,
    luckyCartUseCase: LuckyCartUseCase,
    signOutUseCase: SignOutUseCase,
    private val tagManager: TagManager,
    val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : SignOutViewModel(
    signOutUseCase = signOutUseCase,
    authConfig = appAuthConfiguration,
    luckyCartUseCase = luckyCartUseCase,
    tagManager = tagManager
) {
    private val _accountHeaderState = MutableStateFlow<State<DashBoardHeaderAccountDisplay>>(
        loading()
    )
    val accountHeaderState: StateFlow<State<DashBoardHeaderAccountDisplay>> = _accountHeaderState
    private val _ordersState = MutableLiveData<DashBoardEntryState>()
    val ordersState = _ordersState
    private val _loyaltyState = MutableLiveData<DashBoardEntryState>()
    val loyaltyState = _loyaltyState
    val shouldShowConsoMieux = FeatureFlippingConfig.isGlobalSmartConsoEnabled()
    val shouldShowGamesHub =
        FeatureFlippingConfig.isGameHubEnabled() && !itmOrdersUseCase.isUserProfessional()
    private val _consoMieuxState = MutableLiveData<DashBoardEntryState>()
    val consoMieuxState = _consoMieuxState
    private val disposable = CompositeDisposable()
    private val _dashBoardEntryTextItems: MutableStateFlow<List<DashBoardEntryTextItem>> =
        MutableStateFlow(emptyList())
    val dashBoardEntryTextItems: StateFlow<List<DashBoardEntryTextItem>> = _dashBoardEntryTextItems

    val hasLoyaltyCard = MutableLiveData(false)

    private val _loyaltyResiliated = MutableSharedFlow<Boolean>()
    val loyaltyResiliated: SharedFlow<Boolean> = _loyaltyResiliated

    init {
        observerLastOrders()
        if (shouldShowConsoMieux) observeSavedAmount()
        viewModelScope.launch(backgroundDispatcher) {
            _dashBoardEntryTextItems.update {
                listOfNotNull(
                    DashBoardEntryTextItem(
                        displayName = R.string.account_dashboard_entry_infos_title,
                        action = AccountDashboardActions.GoToAccountInformation
                    ),
                    if (FeatureFlippingConfig.isGlobalHelpCenterEnabled()) {
                        DashBoardEntryTextItem(
                            displayName = R.string.account_dashboard_entry_sav_title,
                            action = AccountDashboardActions.GoToSAV
                        )
                    } else null,
                    DashBoardEntryTextItem(
                        displayName = R.string.account_dashboard_entry_legal_notice,
                        action = AccountDashboardActions.GoToLegalNotice
                    )
                )
            }
        }
    }

    private fun observerLastOrders() {
        disposable += itmOrdersUseCase.getLastOrdersInProgressWithoutDetails()
            .doOnSubscribe {
                _ordersState.postValue(
                    DashBoardEntryState.LOADING(
                        accountDashboardEntry = AccountDashboardEntry.ORDERS_NO_TICKETS
                    )
                )
            }
            .subscribe({
                val entryType = if (!itmOrdersUseCase.isUserProfessional()) {
                    AccountDashboardEntry.ORDERS_TICKETS
                } else {
                    AccountDashboardEntry.ORDERS_NO_TICKETS
                }
                _ordersState.postValue(
                    DashBoardEntryState.SUCCESS(
                        accountDashboardEntry = entryType,
                        value = it.count().toString(),
                        lastUpdate = now().toLabel(defaultZone)
                    )
                )
            }, {
                _ordersState.postValue(
                    DashBoardEntryState.ERROR(
                        accountDashboardEntry = AccountDashboardEntry.ORDERS_NO_TICKETS
                    )
                )
            })
    }

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        updateNameAndLoyaltyStatus()
    }

    private fun updateNameAndLoyaltyStatus() {
        compositeDisposable += Single.zip(
            advantagesUseCase.getUserDisplayName(),
            advantagesUseCase.getLoyaltyStatus()
        ) { userName, cardStatus ->
            Pair(userName, cardStatus)
        }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ (name, card) ->
                _accountHeaderState.value = DashBoardHeaderAccountDisplay(
                    name,
                    card,
                    card !is LoyaltyStatus.Pro
                ).toState()
                when (card) {
                    is LoyaltyStatus.Card -> {
                        hasLoyaltyCard.postValue(true)
                        observeLoyaltyAmount(card.account)
                    }

                    LoyaltyStatus.Pro -> {
                        hasLoyaltyCard.postValue(false)
                        _loyaltyState.postValue(
                            DashBoardEntryState.INIT(
                                accountDashboardEntry = AccountDashboardEntry.LOYALTY_PRO
                            )
                        )
                    }

                    else -> {
                        hasLoyaltyCard.postValue(false)
                        _loyaltyState.postValue(
                            DashBoardEntryState.INIT(
                                accountDashboardEntry = AccountDashboardEntry.LOYALTY
                            )
                        )
                    }
                }
            }, {
                Timber.e("Error while fetching loyalty status")
            })
    }

    private fun observeLoyaltyAmount(account: Account) {
        disposable += advantagesUseCase.getLoyaltyInfos(account)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe {
                _loyaltyState.postValue(
                    DashBoardEntryState.LOADING(
                        accountDashboardEntry = AccountDashboardEntry.LOYALTY
                    )
                )
            }
            .subscribe({
                tagManager.updateLoyaltyInfos(it.infos)
                _loyaltyState.postValue(
                    DashBoardEntryState.SUCCESS(
                        accountDashboardEntry = AccountDashboardEntry.LOYALTY,
                        value = it.infos?.balance.formatPriceFromDecimals(),
                        lastUpdate = now().toLabel(defaultZone)
                    )
                )
            }, {
                if (it is LoyaltyException && it.type == LoyaltyException.Type.CARD_RESILATED) {
                    viewModelScope.launch(backgroundDispatcher) {
                        _loyaltyResiliated.emit(true)
                        val resultDelete = advantagesUseCase.forceDeleteCard()
                        if (resultDelete.isSuccess) updateNameAndLoyaltyStatus() else {
                            resultDelete.exceptionOrNull()?.let {
                                CrashlyticsExceptionReporter.reportNotFatalException(
                                    ResiliatedCardRemovalException(it),
                                    "${this::class.simpleName} remove invalid card"
                                )
                            }
                        }
                    }
                }
                _loyaltyState.postValue(
                    DashBoardEntryState.ERROR(
                        accountDashboardEntry = AccountDashboardEntry.LOYALTY
                    )
                )
            })
    }

    private fun observeSavedAmount() {
        disposable += savingsUseCase.getSavingsForCurrentTime()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe {
                _consoMieuxState.postValue(
                    DashBoardEntryState.LOADING(
                        accountDashboardEntry = AccountDashboardEntry.SMARTCONSO
                    )
                )
            }
            .subscribe({
                it.totalSavedAmount
                _consoMieuxState.postValue(
                    DashBoardEntryState.SUCCESS(
                        accountDashboardEntry = AccountDashboardEntry.SMARTCONSO,
                        value = it.totalSavedAmount.formatPrice(),
                        lastUpdate = now().toLabel(defaultZone)
                    )
                )
            }, {
                _consoMieuxState.postValue(
                    DashBoardEntryState.ERROR(
                        accountDashboardEntry = AccountDashboardEntry.SMARTCONSO
                    )
                )
            })
    }

    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }

    @Keep
    data class DashBoardHeaderAccountDisplay(
        val displayName: String = "",
        val loyaltyStatus: LoyaltyStatus = LoyaltyStatus.None,
        val headerExpandedVisible: Boolean = false,
        val headerOffset: Int = 0
    )

    @Keep
    data class DashBoardEntryTextItem(
        @StringRes val displayName: Int,
        val action: AccountDashboardActions
    )

    sealed class DashBoardEntryState(open val accountDashboardEntry: AccountDashboardEntry) {
        data class INIT(override val accountDashboardEntry: AccountDashboardEntry) :
            DashBoardEntryState(accountDashboardEntry = accountDashboardEntry)

        data class ERROR(override val accountDashboardEntry: AccountDashboardEntry) :
            DashBoardEntryState(accountDashboardEntry = accountDashboardEntry)

        data class SUCCESS(
            override val accountDashboardEntry: AccountDashboardEntry,
            val value: String,
            val lastUpdate: String
        ) : DashBoardEntryState(accountDashboardEntry = accountDashboardEntry)

        data class LOADING(override val accountDashboardEntry: AccountDashboardEntry) :
            DashBoardEntryState(accountDashboardEntry = accountDashboardEntry)
    }

    @Suppress("LongParameterList")
    enum class AccountDashboardEntry(
        val iconRes: Int,
        val titleRes: Int,
        val defaultDescRes: Int,
        val descRes: Int,
        val defaultValueRes: Int,
        val color: Color,
        val action: AccountDashboardActions,
        val defaultDescResStyle: FontWeight = FontWeight.Bold,
        val isOrderRelated: Boolean = false
    ) {
        ORDERS_TICKETS(
            iconRes = R.drawable.ic_account_orders_entry,
            titleRes = R.string.account_dashboard_entry_order_title,
            defaultDescRes = R.string.account_dashboard_entry_order_desc_none,
            descRes = R.plurals.account_dashboard_entry_order_desc,
            defaultValueRes = R.string.upper_dash,
            color = ItmColors.defaultTextColor,
            action = AccountDashboardActions.GoToOrders,
            isOrderRelated = true
        ),
        ORDERS_NO_TICKETS(
            iconRes = R.drawable.ic_account_orders_entry,
            titleRes = R.string.account_dashboard_entry_order_title,
            defaultDescRes = R.string.account_dashboard_entry_order_desc_none_no_tickets,
            descRes = R.plurals.account_dashboard_entry_order_desc,
            defaultValueRes = R.string.upper_dash,
            color = ItmColors.defaultTextColor,
            action = AccountDashboardActions.GoToOrders,
            isOrderRelated = true
        ),
        LOYALTY(
            iconRes = R.drawable.ic_account_loyalty_entry,
            titleRes = R.string.account_dashboard_entry_loyalty_title,
            defaultDescRes = R.string.account_dashboard_entry_loyalty_default_desc,
            descRes = R.string.account_dashboard_entry_loyalty_desc,
            defaultValueRes = R.string.account_dashboard_default_value_euros,
            color = ItmColors.loyaltyColor,
            action = AccountDashboardActions.GoToLoyalty
        ),
        LOYALTY_PRO(
            iconRes = R.drawable.ic_account_loyalty_entry,
            titleRes = R.string.account_dashboard_entry_loyalty_title,
            defaultDescRes = R.string.account_dashboard_entry_loyalty_pro_desc,
            descRes = R.string.account_dashboard_entry_loyalty_desc,
            defaultValueRes = R.string.account_dashboard_default_value_empty,
            color = ItmColors.loyaltyColor,
            action = AccountDashboardActions.GoToLoyalty,
            defaultDescResStyle = FontWeight.Normal
        ),
        GAMES(
            iconRes = R.drawable.ic_account_games_entry,
            titleRes = R.string.account_dashboard_entry_games_title,
            defaultDescRes = R.string.account_dashboard_entry_games_default_desc,
            descRes = R.string.account_dashboard_entry_games_default_desc,
            defaultValueRes = R.string.account_dashboard_default_value_euros,
            color = InnitColors.extInnit,
            action = AccountDashboardActions.GoToGames,
            isOrderRelated = true
        ),
        SMARTCONSO(
            iconRes = R.drawable.ic_account_conso_entry,
            titleRes = R.string.account_dashboard_entry_conso_title,
            defaultDescRes = R.string.account_dashboard_entry_conso_default_desc,
            descRes = R.string.account_dashboard_entry_conso_desc,
            defaultValueRes = R.string.account_dashboard_default_value_euros,
            color = InnitColors.extInnit,
            action = AccountDashboardActions.GoToConso
        );
    }

    sealed class AccountDashboardActions {
        object GoToOrders : AccountDashboardActions()
        object GoToLoyalty : AccountDashboardActions()
        object GoToCard : AccountDashboardActions()
        object GoToCreateCard : AccountDashboardActions()
        object GoToLinkCard : AccountDashboardActions()
        object GoToConso : AccountDashboardActions()
        object GoToGames : AccountDashboardActions()
        object GoToAccountInformation : AccountDashboardActions()
        object GoToSAV : AccountDashboardActions()
        object GoToLegalNotice : AccountDashboardActions()
    }
}

@Suppress("LongParameterList")
class AccountConnectedViewModelFactory(
    val itmOrdersUseCase: ItmOrdersUseCase,
    val advantagesUseCase: AccountAdvantagesUseCase,
    val savingsUseCase: SavingsUseCase,
    val appAuthConfiguration: AppAuthConfiguration,
    val luckyCartUseCase: LuckyCartUseCase,
    val signOutUseCase: SignOutUseCase,
    val tagManager: TagManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AccountConnectedViewModel(
            itmOrdersUseCase = itmOrdersUseCase,
            advantagesUseCase = advantagesUseCase,
            savingsUseCase = savingsUseCase,
            signOutUseCase = signOutUseCase,
            appAuthConfiguration = appAuthConfiguration,
            luckyCartUseCase = luckyCartUseCase,
            tagManager = tagManager
        ) as T
    }
}

@Keep
class ResiliatedCardRemovalException(val throwable: Throwable) : Exception(throwable)
