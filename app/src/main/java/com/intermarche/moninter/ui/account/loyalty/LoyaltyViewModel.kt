package com.intermarche.moninter.ui.account.loyalty

import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.LoyaltyCard
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.cart.SynchronizedItems.Empty
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyException.Type.CANCELED
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.BalanceReset
import com.intermarche.moninter.domain.loyalty.currentAdvantagePercent
import com.intermarche.moninter.domain.loyalty.toLoyaltyIdentifiers
import com.intermarche.moninter.domain.loyalty.voucher.GetUserVouchersInteractor
import com.intermarche.moninter.domain.stickers.StickersUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.formatToSimpleDate
import com.intermarche.moninter.domain.store.shop.PROMOTION_SHOP_ID
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.event.EmptyLiveEvent
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.shared.logic.SearchType
import com.intermarche.moninter.ui.shared.logic.observeSearchType
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.utils.databinding.observe
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.TimeFormatter
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.goTo
import io.reactivex.Maybe
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import timber.log.Timber
import java.util.Locale

class LoyaltyViewModelFactory(private val loyaltyRepository: LoyaltyRepository,
                              private val userProfile: UserProfile,
                              private val accountService: AccountService,
                              private val storeRepository: StoreRepository,
                              private val getUserVouchersInteractor: GetUserVouchersInteractor,
                              private val localPreferences: LocalPreferences,
                              private val userSession: UserSession,
                              private val stickersUseCase: StickersUseCase,
                              private val storesManager: UserStoresManager) {
    fun supply() = LoyaltyViewModel(loyaltyRepository, userProfile, accountService, storeRepository, getUserVouchersInteractor, localPreferences, userSession, stickersUseCase, storesManager)
}


class LoyaltyViewModel(private val loyaltyRepository: LoyaltyRepository,
                       private val userProfile: UserProfile,
                       private val accountService: AccountService,
                       private val storeRepository: StoreRepository,
                       getUserVouchersInteractor: GetUserVouchersInteractor,
                       private val localPreferences: LocalPreferences,
                       private val userSession: UserSession,
                       private val stickersUseCase: StickersUseCase,
                       private val storesManager: UserStoresManager) : ViewModel(), LifecycleObserver {

    /* *********************************************
     * Exposed
     * *********************************************/
    val actionGoToStickersActivity = LiveEvent<String>()
    val actionShowAdvantages = EmptyLiveEvent()
    val actionGoPromotions = EmptyLiveEvent()
    val actionGoToLinkLoyalty = EmptyLiveEvent()
    val actionGoToCreateLoyalty = EmptyLiveEvent()
    val actionGotoStoreSummary = LiveEvent<Store>()
    val actionShowFullScreenCard = EmptyLiveEvent()
    val actionDataChanged = LiveEvent<Boolean>()
    //(showLoadedVouchers: Boolean, isPressOnZone: Boolean)
    val actionGotoVouchers = LiveEvent<Pair<Boolean, Boolean>>()
    val actionShowAuthenticateOrSigintUp = EmptyLiveEvent()
    val actionShowCreationLoyaltyFlow = EmptyLiveEvent()
    val actionSendLoyaltyScreenTag = EmptyLiveEvent()


    val isLoading = ObservableBoolean(false)
    val hasData = ObservableBoolean(false)
    val emptyState = ObservableField<EmptyStateViewModel>()
    val loyaltyInfoEmptyState = ObservableField<EmptyStateViewModel>()
    val loyaltyVisitsContents = ObservableField<String>()
    val loyaltyDiscountPercent = ObservableInt(0)
    val balance = ObservableField<String>()
    val nbVisits = ObservableInt(0)
    val nbVisitsForBonus = ObservableInt(0)
    val cardNumber = ObservableField<String>()
    fun getRotateCardTextDescription(context: Context) = context.resources.getString(R.string.loyalty_rotate_phone_description).toHtmlSpanned()
    var localAccount: Account? = null
    var loyaltyBalanceSectionVisibility = ObservableBoolean(true)
    var loyaltyAdvantagesSectionVisibility = ObservableBoolean(true)
    val loyaltyWarningSectionVisibility = ObservableBoolean(true)
    val updateDate = ObservableField<String>()
    val updateTime = ObservableField<String>()
    var isWaitingForActivation = false
    val stickersBanner = ObservableField<String>()

    val reset = ObservableField<ResetViewModel>()

    val storeSummary = ObservableField<LoyaltyStoreSummaryViewModel>()

    val downloadableVouchers = LoyaltyDownloadableVouchersViewModel(getUserVouchersInteractor)

    private var fullScreenWasShown = false

    var cardAssociationRequestNotAuth: Boolean? = null
    var cardCreationRequestNotAuth: Boolean? = null
    var autoRefresh = true
    fun onShowAdvantages()  {
        actionShowAdvantages.pushEvent()
    }

    fun onClickMiniatureCard() {
        actionShowFullScreenCard.pushEvent()
        fullScreenWasShown = true
    }

    private var stickersBannerOperationCode: String? = null
    fun onClickStickersBanner(view: View?) {
        stickersBannerOperationCode?.let { actionGoToStickersActivity.pushEvent(it) }
    }

    fun getAdvantagesTitle(context: Context): String {
        val indexOfMonth = LocalDate.now().monthValue - 1
        return context.resources.getStringArray(R.array.loyalty_advantages_title)[indexOfMonth]
    }

    data class ResetViewModel(val balance: String, val ceilingDate: String, val updateDate: String)

    fun isUserSignIn(): Boolean {
        return userSession.isSignedIn()
    }
    /* *********************************************
     * Show / Hide card
     * *********************************************/

    fun shouldShowFullScreenCardOnCreate(isLandscape: Boolean): Boolean = when {
        !isLandscape -> false
        !userProfile.hasLoyaltyCard() -> false
        fullScreenWasShown -> false
        else -> true
    }.also { fullScreenWasShown = it }

    /* *********************************************
     * Lifecycle
     * *********************************************/

    private val compositeDisposable = CompositeDisposable()

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    fun refresh() {
        if (autoRefresh) {
            refreshData(force = userSession.isSignedIn())
        } else {
            autoRefresh = true
            cardCreationRequestNotAuth = false
            cardAssociationRequestNotAuth = false
        }
    }

    fun refreshData(force: Boolean) {


        if (!userSession.isSignedIn()) {
            manageNoLoyalty()
            actionSendLoyaltyScreenTag.pushEvent()
            return
        }


        val localAccount = userProfile.getAccount()
        val accountId = userProfile.getAuthProfile()?.accountId
        if (localAccount == null || accountId == null) {
            manageNoAccount()
            return
        }
        if (localPreferences.isLSUpdateRequested()) {
            setWaitingActivation()
            actionSendLoyaltyScreenTag.pushEvent()
        }

        val getAccount = if (localAccount.isLoyaltyPending) {
            accountService.fetchAccount(accountId)
                    .doOnSubscribe { isLoading.set(true) }
                    .subscribeOn(ItmSchedulers.io())
        } else {
            Single.just(localAccount)
        }

        compositeDisposable += getAccount.observeOn(ItmSchedulers.mainThread())
                .subscribe({ account ->
                               val loyaltyCard = account.loyaltyCard
                               when {
                                   account.isPro -> managePro()
                                   account.isLoyaltyPending -> if (!isWaitingForActivation) manageLoyaltyPending(account)
                                   loyaltyCard == null -> {
                                       if (!isWaitingForActivation) {
                                           when {
                                               cardCreationRequestNotAuth == true -> {
                                                   actionGoToCreateLoyalty.pushEvent()
                                                   cardCreationRequestNotAuth = null
                                               }
                                               cardAssociationRequestNotAuth == true -> {
                                                   actionGoToLinkLoyalty.pushEvent()
                                                   cardAssociationRequestNotAuth = null
                                               }
                                               else -> manageNoLoyalty()
                                           }
                                       }
                                   }
                                   else -> manageLoyalty(account, force)
                               }
                               actionSendLoyaltyScreenTag.pushEvent()
                           },
                           { t ->
                               actionSendLoyaltyScreenTag.pushEvent()
                               if (!isWaitingForActivation) {
                                   onError(t)
                               }
                           })

        compositeDisposable += stickersUseCase.getOperationBanner()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               stickersBanner.set("${BuildConfig.CDN_URL}${it.url}")
                               stickersBannerOperationCode = it.target
                           }, {
                               Timber.e(it)
                               stickersBanner.set(null)
                           })
    }

    init {
        compositeDisposable += hasData.observe()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ actionDataChanged.pushEvent(it) }, {
                    Timber.e(it)
                    CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.hasData.observe()")
                })
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
        downloadableVouchers.tearDown()
    }

    /* *********************************************
     * Base cases
     * *********************************************/


    private fun manageLoyalty(account: Account, force: Boolean) {
        localAccount = account
        loadVouchers(force)
        isWaitingForActivation = false

        val loyaltyIdentifier = account.toLoyaltyIdentifiers()!!
        compositeDisposable += loyaltyRepository.getLoyaltyInfos(
                loyaltyIdentifiers = loyaltyIdentifier,
                dateTime = ZonedDateTime.now(),
                forceLoad = force
        )
                .doOnSubscribe { isLoading.set(true) }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                        ::onLoyaltyResult,
                        ::onError
                )
    }

    private fun onLoyaltyResult(loyaltyState: LoyaltyState) {
        val info = loyaltyState.infos
                ?: return onError(IllegalStateException("Should have loyaltyState.infos at that point !"))

        loyaltyVisitsContents.set(info.bonusSentence)
        loyaltyDiscountPercent.set(info.currentAdvantagePercent)
        balance.set(PriceFormatter.format(Locale.getDefault(), currency, info.balance / 100.0, true))
        nbVisits.set(info.visitsInProgress)
        nbVisitsForBonus.set(info.minVisitsForBonus)
        updateDate.set(info.dateTime.toLocalDate().formatToSimpleDate())
        updateTime.set(TimeFormatter.format(info.dateTime))
        cardNumber.set(info.loyaltyNumber)

        info.balanceReset?.let {
            reset.set(it.toUIReset())
            loyaltyWarningSectionVisibility.set(true)
        } ?: loyaltyWarningSectionVisibility.set(false)


        isLoading.set(false)
        emptyState.set(null)
        loyaltyInfoEmptyState.set(null)
        hasData.set(true)

        asyncFetchStoreDetails(info.storeId)
    }

    private fun asyncFetchStoreDetails(storeId: String) {
        compositeDisposable += Maybe.create<Store> { emitter ->
            userProfile.getLoyaltyStore()?.let { emitter.onSuccess(it) } ?: emitter.onComplete()
        }.switchIfEmpty { observer ->
            storeRepository.getStoreDetails(storeId)
                    .subscribe({ observer.onSuccess(it) },
                               { observer.onError(it) })
        }
                .subscribeOn(ItmSchedulers.computation())
                .doOnError(Timber::w)
                .onErrorComplete()
                .subscribe({ store ->
                               storeSummary.set(LoyaltyStoreSummaryViewModel(store) { actionGotoStoreSummary.pushEvent(store) })
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.getLoyaltyStore()")
                           })
    }

    private fun BalanceReset.toUIReset(): ResetViewModel = ResetViewModel(
            balance = PriceFormatter.format(locale = Locale.getDefault(),
                                            currency = currency,
                                            price = amount / 100.0,
                                            round = true),
            ceilingDate = DateFormatter.format(endDate),
            updateDate = DateFormatter.format(lastUpdateDate)
    )

    private fun onError(throwable: Throwable) {
        Timber.e(throwable)
        isLoading.set(false)
        if (throwable is LoyaltyException && throwable.type == CANCELED) {
            userProfile.getAccount()?.let { account ->
                userProfile.getAuthProfile()?.accountId?.let { accountId ->
                    compositeDisposable.add(loyaltyRepository.deleteLoyaltyCard(accountId = accountId, oldCartNumber = account.loyaltyCard?.cardNumber, lastName = account.lastName, firstName = account.firstName)
                                                    .subscribeOn(ItmSchedulers.io())
                                                    .observeOn(ItmSchedulers.mainThread())
                                                    .subscribe({

                                                               }, {
                                                                   Timber.e(it.toString())
                                                                   CrashlyticsExceptionReporter.reportNotFatalException(it, "deleteLoyaltyCard")
                                                               }))

                }
            }
            emptyState.set(EmptyStateViewModel(titleRes = R.string.card_loyalty_canceled_title_dialog,
                                               imageRes = R.drawable.img_loyalty, infoRes = R.string.card_loyalty_canceled_message_dialog,
                                               actions = listOf(
                                                       ActionViewModel(actionRes = R.string.card_loyalty_canceled_button_positive_dialog,
                                                                       onClick = {
                                                                           refresh()
                                                                       },
                                                                       isPrimary = true),
                                                       ActionViewModel(actionRes = R.string.card_loyalty_canceled_button_cancel,
                                                                       onClick = {
                                                                           refreshData(true)
                                                                       },
                                                                       isPrimary = false)
                                               )))
            return
        }

        loyaltyBalanceSectionVisibility.set(false)
        loyaltyAdvantagesSectionVisibility.set(false)
        loyaltyWarningSectionVisibility.set(false)
        localAccount?.loyaltyCard?.let {
            showLocalAccountInfoIfPossible(it, throwable)
        } ?: showGlobalEmptyState(throwable)
    }

    private fun showLocalAccountInfoIfPossible(it: LoyaltyCard, throwable: Throwable) {
        cardNumber.set(it.cardNumber)
        hasData.set(true)
        emptyState.set(null)
        loyaltyInfoEmptyState.set(EmptyStateViewModel(titleRes = throwable.toCommonErrorStringRes(), imageRes = R.drawable.img_warning_connect, actions = listOf(
                ActionViewModel(actionRes = R.string.retry, onClick = ::refresh, isPrimary = false)
        )))
        it.storeId?.let { storeId ->
            asyncFetchStoreDetails(storeId)
        } ?: storeSummary.set(null)
    }


    private fun showGlobalEmptyState(throwable: Throwable) {
        hasData.set(false)
        storeSummary.set(null)
        loyaltyInfoEmptyState.set(null)
        emptyState.set(EmptyStateViewModel(titleRes = throwable.toCommonErrorStringRes(), imageRes = R.drawable.img_warning_connect, actions = listOf(
                ActionViewModel(actionRes = R.string.retry, onClick = ::refresh, isPrimary = false)
        )))
    }

    /* *********************************************
     * Vouchers
     * *********************************************/
    private fun loadVouchers(force: Boolean) {
        downloadableVouchers.listener = object : LoyaltyDownloadableVouchersViewModel.Listener {
            override fun onShowMore(isMaximumReached: Boolean, isPressOnZone: Boolean) {
                actionGotoVouchers.pushEvent(isMaximumReached to isPressOnZone)
            }
        }
        downloadableVouchers.load(force)
    }


    /* *********************************************
     * Empty states
     * *********************************************/

    private fun manageNoLoyalty() {
        emptyState.set(EmptyStateViewModel(
                titleRes = R.string.loyalty_setup_title,
                infoRes = R.string.loyalty_setup_text,
                imageRes = R.drawable.img_loyalty,
                actions = listOf(
                        ActionViewModel(
                                actionRes = R.string.loyalty_cta_create_card,
                                isPrimary = true,
                                onClick = {
                                    if (userSession.isSignedIn()) {
                                        actionGoToCreateLoyalty.pushEvent()
                                    } else {
                                        cardCreationRequestNotAuth = true
                                        cardAssociationRequestNotAuth = false
                                        actionShowAuthenticateOrSigintUp.pushEvent()
                                        autoRefresh = false
                                    }
                                }),
                        ActionViewModel(
                                actionRes = R.string.loyalty_setup_linking_cta,
                                isPrimary = false,
                                onClick = {
                                    if (userSession.isSignedIn()) {
                                        actionGoToLinkLoyalty.pushEvent()
                                    } else {
                                        cardAssociationRequestNotAuth = true
                                        cardCreationRequestNotAuth = false
                                        actionShowAuthenticateOrSigintUp.pushEvent()
                                        autoRefresh = false
                                    }
                                }
                        )
                )
        ))
        hasData.set(false)
        isLoading.set(false)
    }

    private fun manageLoyaltyPending(account: Account) {
        emptyState.set(EmptyStateViewModel(
                titleRes = R.string.loyalty_pending_title,
                imageRes = R.drawable.img_loyalty,
                infoRes = R.string.loyalty_pending_msg,
                infoArgs = arrayOf(account.email)
        ))
        isLoading.set(false)
        hasData.set(false)
    }

    private fun manageNoAccount() {
        emptyState.set(EmptyStateViewModel(
                titleRes = R.string.error_unexpected
        ))
        isLoading.set(false)
        hasData.set(false)
    }

    private fun managePro() {
        compositeDisposable += observeSearchType(storesManager)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    if (it == SearchType.TEXT_AND_SCAN) {
                        emptyState.set(EmptyStateViewModel(
                                titleRes = R.string.conso_mieux_savings_pro_title_ecommerce,
                                infoRes = R.string.conso_mieux_savings_pro_message_ecommerce,
                                actions = listOf(ActionViewModel(
                                        actionRes = R.string.conso_mieux_spendable_cta_money,
                                        onClick = {
                                            actionGoPromotions.pushEvent()
                                        },
                                        isPrimary = true
                                )),
                                imageRes = R.drawable.img_loyalty
                        ))
                    } else {
                        emptyState.set(EmptyStateViewModel(
                                titleRes = R.string.conso_mieux_savings_pro_title_not_ecommerce,
                                infoRes = R.string.conso_mieux_savings_pro_message_not_ecommerce,
                                imageRes = R.drawable.img_loyalty
                        ))
                    }

                    isLoading.set(false)
                    hasData.set(false)

                }, { error -> Timber.w(error) })

    }

    /* *********************************************
    * LS card activation
    * *********************************************/
    fun loyaltyActivationReceiverRegistration(action: () -> Unit): LoyaltyCardActivationReceiver? {
        if (localPreferences.isLSUpdateRequested()) {
            return LoyaltyCardActivationReceiver(localPreferences, accountService, userProfile, action)
        }
        return null
    }

    private fun setWaitingActivation() {
        isWaitingForActivation = true
        emptyState.set(EmptyStateViewModel(titleRes = R.string.loyalty_state_waiting_association_title,
                                           imageRes = R.drawable.img_loyalty,
                                           infoRes = R.string.loyalty_state_waiting_association_message))
        hasData.set(false)
        isLoading.set(false)
    }


}


