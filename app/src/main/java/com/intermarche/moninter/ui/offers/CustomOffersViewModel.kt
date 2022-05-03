package com.intermarche.moninter.ui.offers

import android.os.Parcelable
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.offers.CustomOffer
import com.intermarche.moninter.domain.offers.CustomOffersUseCase
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.designsystem.molecules.SnackBarComposeDataHolder
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.toState
import kotlinx.android.parcel.Parcelize
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await
import timber.log.Timber

const val DaysOffersThreshold = 10

class CustomOffersViewModelFactory(
    private val useCase: CustomOffersUseCase,
    private val advantagesUseCase: AccountAdvantagesUseCase,
    private val resources: AndroidResources,
    private val now: Now
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CustomOffersViewModel(
            useCase,
            advantagesUseCase,
            resources,
            now
        ) as T
    }
}

class CustomOffersViewModel(
    private val useCase: CustomOffersUseCase,
    private val advantagesUseCase: AccountAdvantagesUseCase,
    private val resources: AndroidResources,
    private val now: Now,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _customOffers = MutableStateFlow<State<CustomOffersUIData>>(loading())
    val customOffers: StateFlow<State<CustomOffersUIData>> = _customOffers

    private val _wordingFeedback = MutableSharedFlow<SnackBarComposeDataHolder>()
    val wordingFeedback: SharedFlow<SnackBarComposeDataHolder> = _wordingFeedback

    private var offersCountInteractionSent: Boolean = false
    var maxOffers: Long = 0
    private val rawOffers = ArrayList<CustomOffer>()

    val trackingScreen = MutableLiveData<CustomOffersTracking>()
    var lastScreenView: String? = null
    val trackingInteraction = MutableLiveData<CustomOffersTrackingInteraction>()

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
                        maxOffers = it.offersTotalNumber
                        rawOffers.addAll(
                            it.offers.filter { offer ->
                                offer.products.isNotEmpty()
                            }
                        )
                        Pair(
                            it.offersTotalNumber.toInt(),
                            rawOffers.map { offer ->
                                offer.createUIDataFromOffer(now)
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
                    val wording = if (offer.favorite) {
                        R.string.custom_offers_unfav
                    } else {
                        R.string.custom_offers_fav
                    }
                    _wordingFeedback.emit(
                        SnackBarComposeDataHolder(resources.getString(wording))
                    )
                } else {
                    _wordingFeedback.emit(
                        SnackBarComposeDataHolder(
                            resources.getString(R.string.custom_offers_fav_error)
                        )
                    )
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
                val refreshedOffers = rawOffers.map { it.createUIDataFromOffer(now) }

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

    fun canTagOffersCount(): Boolean {
        return if (!offersCountInteractionSent) {
            offersCountInteractionSent = true
            true
        } else {
            false
        }
    }

    fun storeLastScreenView(key: String) {
        lastScreenView = key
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
    val endDate: String,
    val offersRemaining: Long,
    val totalProducts: Int,
    val offerId: String,
    val favorite: Boolean,
    val freeBundleQty: Int,
    val data: CustomOffer
) : Parcelable
