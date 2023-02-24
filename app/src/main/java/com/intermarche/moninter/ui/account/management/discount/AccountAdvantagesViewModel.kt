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
import com.intermarche.moninter.domain.coupon.StoreCoupons
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.offers.CustomOffersUseCase
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.domain.stickers.StickersUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.offers.CustomOfferUnavailabilityType
import com.intermarche.moninter.ui.offers.getUnavailabilityType
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.formatPrice
import com.intermarche.moninter.utils.formatPriceFromDecimals
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

const val MaxVisitNumber = 4
const val MaxVisitBonus = 10
const val RegularBonus = 5

class AccountAdvantagesViewModelFactory(
    private val useCase: AccountAdvantagesUseCase,
    private val customOffersUseCase: CustomOffersUseCase,
    private val remoteParamsUseCase: RemoteParamsUseCase,
    private val stickersUseCase: StickersUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AccountAdvantagesViewModel(
            useCase, customOffersUseCase, remoteParamsUseCase, stickersUseCase
        ) as T
    }
}

@Suppress("TooManyFunctions")
class AccountAdvantagesViewModel(
    private val useCase: AccountAdvantagesUseCase,
    private val customOffersUseCase: CustomOffersUseCase,
    private val remoteParamsUseCase: RemoteParamsUseCase,
    private val stickersUseCase: StickersUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel(),
    LifecycleObserver {

    private val compositeDisposable = CompositeDisposable()

    val updateOptionsMenu = MutableLiveData<Boolean>()
    val signedOutRedirection = MutableLiveData<Boolean>()
    val redirectToUrl = MutableLiveData<String>()

    private val _loyaltyState = MutableStateFlow<State<LoyaltyInfosUIData>>(loading())
    val loyaltyState: StateFlow<State<LoyaltyInfosUIData>> = _loyaltyState

    private val _loyaltyStatus = MutableStateFlow<LoyaltyStatus>(LoyaltyStatus.None)
    val loyaltyStatus: StateFlow<LoyaltyStatus> = _loyaltyStatus

    val visitsInfosData = MutableLiveData(VisitDiscountUIData())
    val voucherInfosData = MutableLiveData(VoucherInfosUIData())

    private val _listAdvantagesTiles = MutableStateFlow<List<AdvantageTileTypeUI>>(emptyList())
    val listAdvantagesTiles: StateFlow<List<AdvantageTileTypeUI>> = _listAdvantagesTiles

    val tilesDataHolder = AdvantageTiles()

    var winningChallengesUrl: String = ""
    var hasCustomOffers: Boolean = false

    fun getWinningChallenges(redirect: Boolean) {
        viewModelScope.launch(backgroundDispatcher) {
            useCase.getWinningChallengesUrl().onSuccess {
                winningChallengesUrl = it
                if (redirect) redirectToUrl.postValue(it)
            }
        }
    }

    fun prepareAccountAdvantagesInfos() {
        getLoyaltyStatus()
        getVouchers()
        getDiscountCodes()
    }

    /**
     * Each card has a mandatory Feature Flipping condition
     * and sometimes another one that depends on the fidelity status of the user
     */
    @Suppress("ComplexMethod")
    private fun updateTiles() {
        viewModelScope.launch(backgroundDispatcher) {
            val listTiles = arrayListOf<AdvantageTileTypeUI>()
            if (loyaltyStatus.value is LoyaltyStatus.Card) {
                if (FeatureFlippingConfig.isWinningChallengesEnabled() &&
                    winningChallengesUrl.isNotBlank()
                ) {
                    listTiles.add(AdvantageTileTypeUI.WinningChallenges)
                }
                if (FeatureFlippingConfig.isCardVignettesEnabled()) {
                    listTiles.add(AdvantageTileTypeUI.Stickers(tilesDataHolder.stickers))
                }
                if (FeatureFlippingConfig.isCardCommunautesEnabled()) {
                    listTiles.add(AdvantageTileTypeUI.Communities)
                }
                if (FeatureFlippingConfig.isCardAvantagesPetitsBudgetsEnabled()) {
                    listTiles.add(AdvantageTileTypeUI.CommunityBudget)
                }
                if (FeatureFlippingConfig.isCardMesOffresPersonnaliseesEnabled() && hasCustomOffers) {
                    listTiles.add(AdvantageTileTypeUI.CustomOffers(tilesDataHolder.customOffers))
                }
            }
            if (loyaltyStatus.value is LoyaltyStatus.None &&
                FeatureFlippingConfig.isWinningChallengesEnabled()
            ) {
                listTiles.add(AdvantageTileTypeUI.WinningChallenges)
            }
            if (FeatureFlippingConfig.isCardBaEnabled()) {
                listTiles.add(AdvantageTileTypeUI.Vouchers(tilesDataHolder.vouchers))
            }
            if (FeatureFlippingConfig.isCardCodeDeReductionEnabled()) {
                listTiles.add(AdvantageTileTypeUI.DiscountCode(tilesDataHolder.discountCode))
            }

            listTiles.sortedBy {
                it.order
            }
            _listAdvantagesTiles.emit(listTiles.toList())
        }
    }

    private fun getLoyaltyStatus() {
        viewModelScope.launch(backgroundDispatcher) {
            kotlin.runCatching {
                val status = useCase.getLoyaltyStatus(true).await()
                _loyaltyStatus.emit(status)
                updateTiles()
                updateOptionsMenu.postValue(true)
                if (status is LoyaltyStatus.Card) {
                    getLoyaltyRelatedInfos(status)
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

    private fun getLoyaltyRelatedInfos(status: LoyaltyStatus.Card) {
        getLoyaltyInfos(status.account)
        if (FeatureFlippingConfig.isCardVignettesEnabled()) {
            getStickers()
        }
        if (FeatureFlippingConfig.isCardMesOffresPersonnaliseesEnabled()) {
            getCustomOffers(status)
        }
    }

    fun getCustomOffers(card: LoyaltyStatus.Card) {
        if (FeatureFlippingConfig.isOffresPersonnaliseesEnabled()) {
            viewModelScope.launch(backgroundDispatcher) {
                val userId = customOffersUseCase.getAccountID()
                val cardId = card.account.loyaltyCard?.cardNumber

                if (userId != null && cardId != null) {
                    val customOffers = customOffersUseCase.getCustomOffers(userId, cardId)
                    val offersNb = customOffers.map { it.offersTotalNumber }.getOrDefault(0)
                    hasCustomOffers = customOffers.getOrNull()?.offers?.any {
                        it.getUnavailabilityType() == CustomOfferUnavailabilityType.AVAILABLE
                    } ?: false
                    tilesDataHolder.customOffers = CustomOffersInfosUIData(offersNb.toInt())
                    updateTiles()
                }
            }
        } else {
            compositeDisposable += useCase
                .getUserVoucherNumber()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                    {
                        tilesDataHolder.customOffers = CustomOffersInfosUIData(it)
                        updateTiles()
                    },
                    {
                        Timber.e("Error while fetching custom offers")
                    }
                )
        }
    }

    private fun getLoyaltyInfos(account: Account) {
        viewModelScope.launch(backgroundDispatcher) {
            kotlin.runCatching {
                val loyaltyInfos = useCase.getLoyaltyInfos(account).await()
                val visitsMax = remoteParamsUseCase.getRemoteNumberVisitToBonus().await()
                val currentMonth = useCase.getCurrentMonth().await()

                val loyalty = formatLoyaltyInfos(loyaltyInfos.infos)
                val visits = formatVisitsInfos(loyaltyInfos.infos, visitsMax, currentMonth)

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
        return LoyaltyInfosUIData(balance, balanceDate, balanceReset, dateReset)
    }

    private fun getVouchers() {
        compositeDisposable += useCase
            .getAllVouchersInfos()
            .map { voucherDataHolder ->
                val voucherStore = formatVoucherInfo(voucherDataHolder.storeCoupons)
                val voucherTileStore = formatVoucherTileInfo(
                    voucherDataHolder.nbVouchers,
                    voucherDataHolder.dateEndUsage,
                    voucherDataHolder.nbVouchersUsage
                )
                Pair(voucherStore, voucherTileStore)
            }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ (storeVoucher, vouchersInfos) ->
                voucherInfosData.value = storeVoucher
                tilesDataHolder.vouchers = vouchersInfos
                updateTiles()
            }, {
                Timber.e("Error while fetching vouchers infos")
            })
    }

    private fun formatVoucherInfo(voucher: StoreCoupons?): VoucherInfosUIData {
        if (voucher == null) return VoucherInfosUIData()
        return VoucherInfosUIData(
            voucher.coupons.sumOf { it.amount }.formatPrice(),
            voucher.vocation + " " + voucher.cityName
        )
    }

    private fun formatVoucherTileInfo(
        nbVouchers: Int,
        usageDate: ZonedDateTime?,
        nbVouchersUsage: Int
    ): VouchersTileUIData {
        val date = if (usageDate == null) "" else DateFormatter.format(usageDate)
        return VouchersTileUIData(nbVouchers, date, nbVouchersUsage)
    }

    private fun getDiscountCodes() {
        compositeDisposable += useCase
            .getDiscountCodes()
            .map { voucherDataHolder ->
                formatVoucherTileInfo(
                    voucherDataHolder.nbVouchers,
                    voucherDataHolder.dateEndUsage,
                    voucherDataHolder.nbVouchersUsage
                )
            }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ vouchersInfos ->
                tilesDataHolder.discountCode = vouchersInfos
                updateTiles()
            }, {
                Timber.e("Error while fetching discount codes infos")
            })
    }

    private fun getStickers() {
        compositeDisposable += stickersUseCase
            .getOperations()
            .map {
                formatStickersData(it)
            }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                tilesDataHolder.stickers = it
                updateTiles()
            }, {
                Timber.e("Error while fetching stickers")
            })
    }

    private fun formatStickersData(listStickers: List<StickersOperation>): StickersInfosUIData {
        var matchingBalance = 0
        var closestDate: LocalDate? = null
        var type: StickersOperation.Status = StickersOperation.Status.EARN

        val burnStickers = listStickers.filter {
            it.status == StickersOperation.Status.BURN_ONLY && it.balance > 0
        }
        if (burnStickers.isNotEmpty()) {
            burnStickers.forEach {
                val newDate = DateFormatter.parse(it.burnEndDate)
                if (closestDate?.isBefore(newDate) != false) {
                    closestDate = newDate
                    matchingBalance = it.balance
                }
            }
            type = StickersOperation.Status.BURN_ONLY
        }
        val earnStickers = listStickers.filter {
            it.status != StickersOperation.Status.BURN_ONLY
        }
        if (earnStickers.isNotEmpty() && burnStickers.isEmpty()) {
            earnStickers.forEach {
                val newDate = DateFormatter.parse(it.earnEndDate)
                if (closestDate?.isBefore(newDate) != false) {
                    closestDate = newDate
                }
            }
            matchingBalance = earnStickers.size
        }
        closestDate?.let {
            return StickersInfosUIData(
                nbStickers = matchingBalance,
                endDateClosestSticker = DateFormatter.format(it),
                stickerStatus = type
            )
        } ?: run {
            return StickersInfosUIData()
        }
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

data class StickersInfosUIData(
    val nbStickers: Int = 0,
    val endDateClosestSticker: String = "",
    val stickerStatus: StickersOperation.Status = StickersOperation.Status.EARN
)

data class VouchersTileUIData(
    val nbVouchers: Int = 0,
    val endDateClosestVoucher: String = "",
    val endDateVoucherQuantity: Int = 0
)

data class CustomOffersInfosUIData(val nbOffers: Int)

@Suppress("MagicNumber")
sealed class AdvantageTileTypeUI(val order: Int) {
    class Stickers(var data: StickersInfosUIData? = null) : AdvantageTileTypeUI(10)
    object WinningChallenges : AdvantageTileTypeUI(1)
    object CommunityBudget : AdvantageTileTypeUI(21)
    object Communities : AdvantageTileTypeUI(20)
    class Vouchers(var data: VouchersTileUIData? = null) : AdvantageTileTypeUI(30)
    class DiscountCode(var data: VouchersTileUIData? = null) : AdvantageTileTypeUI(31)
    class CustomOffers(var data: CustomOffersInfosUIData? = null) : AdvantageTileTypeUI(40)
}

data class AdvantageTiles(
    var stickers: StickersInfosUIData? = null,
    var vouchers: VouchersTileUIData? = null,
    var discountCode: VouchersTileUIData? = null,
    var customOffers: CustomOffersInfosUIData? = null
)
