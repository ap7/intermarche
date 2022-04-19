package com.intermarche.moninter.ui.offers

import android.os.Parcelable
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.offers.CustomOffer
import com.intermarche.moninter.domain.offers.CustomOfferDiscount
import com.intermarche.moninter.domain.offers.CustomOfferType
import com.intermarche.moninter.domain.offers.CustomOfferUnit
import com.intermarche.moninter.domain.offers.CustomOffersUseCase
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.toState
import com.intermarche.moninter.utils.PriceFormatter
import kotlinx.android.parcel.Parcelize
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await
import org.threeten.bp.Period
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

const val DaysOffersThreshold = 10

class CustomOffersViewModelFactory(
    private val useCase: CustomOffersUseCase,
    private val advantagesUseCase: AccountAdvantagesUseCase,
    private val now: Now
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CustomOffersViewModel(
            useCase,
            advantagesUseCase,
            now
        ) as T
    }
}

class CustomOffersViewModel(
    private val useCase: CustomOffersUseCase,
    private val advantagesUseCase: AccountAdvantagesUseCase,
    private val now: Now,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _customOffers = MutableStateFlow<State<CustomOffersUIData>>(loading())
    val customOffers: StateFlow<State<CustomOffersUIData>> = _customOffers

    private val rawOffers = ArrayList<CustomOffer>()

    val trackingScreen = MutableLiveData<CustomOffersTracking>()
    val trackingInteraction = MutableLiveData<CustomOffersTrackingInteraction>()
    val favouriteWordingFeedback = MutableLiveData<Int>()

    init {
        getCustomOffersData()
    }

    private fun getCustomOffersData() {
        viewModelScope.launch(backgroundDispatcher) {
            val loyalty = advantagesUseCase.getLoyaltyStatus().await()
            val onlineStore = useCase.isOnlineStore()

            if (loyalty is LoyaltyStatus.Card) {
                val userId = useCase.getAccountID()
                val cardId = loyalty.account.loyaltyCard?.cardNumber

                if (userId != null && cardId != null) {
                    val offersRawResponse = useCase.getCustomOffers(userId, cardId).map {
                        trackingInteraction.postValue(
                            CustomOffersTrackingInteraction.OffersLoaded(
                                it.offersTotalNumber.toString()
                            )
                        )
                        rawOffers.addAll(
                            it.offers.filter { offer ->
                                offer.products.isNotEmpty()
                            }
                        )
                        Pair(
                            it.offersTotalNumber.toInt(),
                            rawOffers.map { offer ->
                                createUIDataFromOffer(offer)
                            }
                        )
                    }
                    val offersResponse = offersRawResponse.getOrDefault(Pair(0, emptyList()))
                    if (offersRawResponse.isFailure) {
                        trackingScreen.postValue(CustomOffersTracking.Error)
                    }
                    val offers = offersResponse.second
                    _customOffers.value = CustomOffersUIData(
                        onlineStore,
                        offersResponse.first,
                        offers,
                        offers.filter { it.favorite }
                    ).toState()
                }
            }
        }
    }

    private fun createUIDataFromOffer(offer: CustomOffer): CustomOfferUIData {
        return CustomOfferUIData(
            offer.image,
            getDiscountUnit(offer.discount),
            getDiscountType(offer.discount),
            offer.discount.minimumNumberProduct,
            offer.name,
            getEndDays(offer.endDate),
            offer.numberOfRemainingOffers,
            offer.products.size,
            offer.offerId,
            offer.favorite,
            offer
        )
    }

    private fun getEndDays(endDate: ZonedDateTime): Long {
        return Period.between(now.localDate(), endDate.toLocalDate()).days.toLong()
    }

    private fun getDiscountUnit(discount: CustomOfferDiscount): Pair<String, Int> {
        val prefix = if (discount.minimumNumberProduct > 1) "-" else ""
        return when (discount.unit) {
            CustomOfferUnit.PERCENTAGE -> Pair(
                prefix + discount.value.toInt().toString(),
                R.string.custom_offers_discount_value_percentage
            )
            CustomOfferUnit.CURRENCY -> Pair(
                prefix + PriceFormatter.format(price = discount.value),
                R.string.custom_offers_discount_value_currency
            )
        }
    }

    private fun getDiscountType(discount: CustomOfferDiscount): Int {
        return if (discount.minimumNumberProduct > 1) {
            R.string.custom_offers_discount_type_package
        } else {
            when (discount.type) {
                CustomOfferType.IMMEDIATE -> R.string.custom_offers_discount_type_immediate
                CustomOfferType.LOYALTY -> R.string.custom_offers_discount_type_loyalty
            }
        }
    }

    fun favoriteOffer(offer: CustomOfferUIData) {
        viewModelScope.launch(backgroundDispatcher) {
            rawOffers.firstOrNull {
                it.offerId == offer.offerId
            }?.let {
                val favResult = useCase.handleFavoriteOffer(it)
                if (favResult.isSuccess) {
                    trackingInteraction.postValue(
                        CustomOffersTrackingInteraction.FavInteraction(
                            offer.title,
                            !offer.favorite
                        )
                    )
                    refreshFavoriteStatus(offer)
                    if (offer.favorite) {
                        favouriteWordingFeedback.postValue(R.string.custom_offers_unfav)
                    } else {
                        favouriteWordingFeedback.postValue(R.string.custom_offers_fav)
                    }
                } else {
                    favouriteWordingFeedback.postValue(R.string.custom_offers_fav_error)
                    Timber.e("Failure to switch fav status")
                }
            }
        }
    }

    private fun refreshFavoriteStatus(offer: CustomOfferUIData) {
        viewModelScope.launch(backgroundDispatcher) {
            (_customOffers.value as? State.Success)?.let { uiData ->
                rawOffers.firstOrNull {
                    it.offerId == offer.offerId
                }?.apply {
                    favorite = !favorite
                }
                val refreshedOffers = rawOffers.map { createUIDataFromOffer(it) }
                _customOffers.value =
                    CustomOffersUIData(
                        uiData.data.onlineStore,
                        uiData.data.maxNbOffers,
                        refreshedOffers,
                        refreshedOffers.filter { it.favorite }
                    ).toState()
            }
        }
    }
}

data class CustomOffersUIData(
    val onlineStore: Boolean = false,
    val maxNbOffers: Int = 0,
    val listOffers: List<CustomOfferUIData> = emptyList(),
    val listOffersFav: List<CustomOfferUIData> = emptyList()
)

@Parcelize
data class CustomOfferUIData(
    val image: String,
    val discountValue: Pair<String, Int>,
    val discountType: Int,
    val discountQuantity: Long,
    val title: String,
    val daysRemaining: Long,
    val offersRemaining: Long,
    val totalProducts: Int,
    val offerId: String,
    val favorite: Boolean,
    val data: CustomOffer
) : Parcelable

fun CustomOfferUIData.getRemainingDaysUIInfos(): Pair<Color, Int> {
    val expiresSoon = daysRemaining <= DaysOffersThreshold
    val color = if (expiresSoon) ItmColors.orange500 else ItmColors.conifer500
    val icon = if (expiresSoon) R.drawable.ic_time_orange
    else R.drawable.ic_time_green
    return Pair(color, icon)
}
