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
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.formatPrice
import com.intermarche.moninter.utils.formatPriceFromDecimals
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlin.math.ceil
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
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

    val loyaltyStatus = MutableLiveData<LoyaltyStatus>()

    val loyaltyInfosData = MutableLiveData(LoyaltyInfosUIData())
    val visitsInfosData = MutableLiveData(VisitDiscountUIData())
    val voucherInfosData = MutableLiveData(VoucherInfosUIData())

    val listAdvantagesTiles = MutableLiveData(listOf<AdvantageTileTypeUI>())
    private val tilesDataHolder = AdvantageTiles()

    fun prepareAccountAdvantagesInfos() {
        getLoyaltyStatus()
        getVouchers()
        getDiscountCodes()
    }

    private fun updateTiles() {
        val listTiles = arrayListOf<AdvantageTileTypeUI>()
        if (FeatureFlippingConfig.isCardMesOffresPersonnaliseesEnabled() &&
            loyaltyStatus.value is LoyaltyStatus.Card
        ) {
            listTiles.add(AdvantageTileTypeUI.CustomOffers(tilesDataHolder.customOffers))
        }
        if (FeatureFlippingConfig.isCardVignettesEnabled() &&
            loyaltyStatus.value is LoyaltyStatus.Card
        ) {
            listTiles.add(AdvantageTileTypeUI.Stickers(tilesDataHolder.stickers))
        }
        if (FeatureFlippingConfig.isCardAvantagesPetitsBudgetsEnabled() &&
            loyaltyStatus.value != LoyaltyStatus.Pro
        ) {
            listTiles.add(AdvantageTileTypeUI.CommunityBudget)
        }
        if (FeatureFlippingConfig.isCardBaEnabled()) {
            listTiles.add(AdvantageTileTypeUI.Vouchers(tilesDataHolder.vouchers))
        }
        if (FeatureFlippingConfig.isCardCodeDeReductionEnabled()) {
            listTiles.add(AdvantageTileTypeUI.DiscountCode(tilesDataHolder.discountCode))
        }
        listAdvantagesTiles.postValue(listTiles.toList())
    }

    private fun getLoyaltyStatus() {
        compositeDisposable += useCase.getLoyaltyStatus(true)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ status ->
                loyaltyStatus.value = status
                updateOptionsMenu.value = true
                if (status is LoyaltyStatus.Card) {
                    getLoyaltyRelatedInfos(status)
                } else {
                    loyaltyInfosData.value = LoyaltyInfosUIData()
                }
                if (status == LoyaltyStatus.SignedOut) signedOutRedirection.value = true
                updateTiles()
            }, {
                loyaltyStatus.value = LoyaltyStatus.None
                Timber.e("Error while fetching loyalty status")
            })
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

    private fun getCustomOffers(card: LoyaltyStatus.Card) {
        if (FeatureFlippingConfig.isOffresPersonnaliseesEnabled()) {
            viewModelScope.launch(backgroundDispatcher) {
                val userId = customOffersUseCase.getAccountID()
                val cardId = card.account.loyaltyCard?.cardNumber

                if (userId != null && cardId != null) {
                    val offersNb = customOffersUseCase.getCustomOffers(userId, cardId)
                        .map { it.offersTotalNumber }.getOrDefault(0)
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
        compositeDisposable += Single.zip(
            useCase.getLoyaltyInfos(account),
            remoteParamsUseCase.getRemoteNumberVisitToBonus(),
            useCase.getCurrentMonth()
        ) { loyaltyInfos, visitsMax, currentMonth ->
            val loyalty = formatLoyaltyInfos(loyaltyInfos.infos)
            val visits = formatVisitsInfos(loyaltyInfos.infos, visitsMax, currentMonth)
            Pair(loyalty, visits)
        }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                {
                    loyaltyInfosData.value = it.first
                    visitsInfosData.value = it.second
                },
                {
                    Timber.e("Error while fetching loyalty infos")
                }
            )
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

    private fun formatVisitsInfos(
        info: LoyaltyState.Infos?,
        maxVisits: Int,
        currentMonth: Int
    ): VisitDiscountUIData {
        if (info == null) return VisitDiscountUIData()
        val currentVisits = info.visitsInProgress

        val listVisits = arrayListOf<VisitDiscountInfosUIData>()

        for (i in 1.rangeTo(maxVisits)) {
            listVisits.add(
                VisitDiscountInfosUIData(
                    i <= currentVisits,
                    if (i == maxVisits) MaxVisitBonus else RegularBonus
                )
            )
        }
        val maxVisitsNumber = getRemainingVisitsNeeded(maxVisits, currentVisits)
        return VisitDiscountUIData(
            currentMonth,
            currentVisits,
            maxVisits,
            MaxVisitBonus,
            maxVisitsNumber.first,
            maxVisitsNumber.second,
            listVisits
        )
    }

    private fun getRemainingVisitsNeeded(maxVisits: Int, currentVisit: Int): Pair<Int, Int> {
        val storeVisits = maxVisits - currentVisit
        val onlineOrder = if (storeVisits > 0) ceil(storeVisits.toFloat() / 2f).toInt() else 0
        return Pair(onlineOrder, storeVisits)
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

data class VisitDiscountUIData(
    val month: Int = 1,
    val currentVisits: Int = 0,
    val maxVisit: Int = MaxVisitNumber,
    val maxVisitBonus: Int = MaxVisitBonus,
    val remainingOrderOnline: Int = 0,
    val remainingVisitStore: Int = 0,
    val listVisits: ArrayList<VisitDiscountInfosUIData> = arrayListOf()
)

data class VisitDiscountInfosUIData(
    val activated: Boolean = false,
    val discountAmount: Int = RegularBonus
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

sealed class AdvantageTileTypeUI {
    class Stickers(var data: StickersInfosUIData? = null) : AdvantageTileTypeUI()
    object CommunityBudget : AdvantageTileTypeUI()
    class Vouchers(var data: VouchersTileUIData? = null) : AdvantageTileTypeUI()
    class DiscountCode(var data: VouchersTileUIData? = null) : AdvantageTileTypeUI()
    class CustomOffers(var data: CustomOffersInfosUIData? = null) : AdvantageTileTypeUI()
}

data class AdvantageTiles(
    var stickers: StickersInfosUIData? = null,
    var vouchers: VouchersTileUIData? = null,
    var discountCode: VouchersTileUIData? = null,
    var customOffers: CustomOffersInfosUIData? = null
)
