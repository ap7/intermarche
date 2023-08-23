package com.intermarche.moninter.ui.offers

import android.os.Parcelable
import androidx.annotation.Keep
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.advantages.CustomOffer
import com.intermarche.moninter.domain.advantages.CustomOfferResponse
import com.intermarche.moninter.domain.advantages.CustomOffersUseCase
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.toState
import com.intermarche.moninter.ui.utils.SnackBarComposeDataHolder
import com.intermarche.moninter.utils.runSuspendCatching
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
    private val now: Now,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CustomOffersViewModel(
            useCase,
            advantagesUseCase,
            resources,
            now,
        ) as T
    }
}

@Suppress("TooManyFunctions")
class CustomOffersViewModel(
    private val useCase: CustomOffersUseCase,
    private val advantagesUseCase: AccountAdvantagesUseCase,
    private val resources: AndroidResources,
    private val now: Now,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _customOffers = MutableStateFlow<State<CustomOffersUIData>>(loading())
    val customOffers: StateFlow<State<CustomOffersUIData>> = _customOffers

    private val _customFavOffers = MutableStateFlow<State<CustomOffersUIData>>(loading())
    val customFavOffers: StateFlow<State<CustomOffersUIData>> = _customFavOffers

    private val _wordingFeedback = MutableSharedFlow<SnackBarComposeDataHolder>()
    val wordingFeedback: SharedFlow<SnackBarComposeDataHolder> = _wordingFeedback

    private var offersCountInteractionSent: Boolean = false
    var maxOffers: Long = 0
    private val rawOffers = ArrayList<CustomOffer>()
    private val rawFavOffers = ArrayList<CustomOffer>()

    val trackingScreen = MutableLiveData<CustomOffersTracking>()
    var lastScreenView: String? = null
    val trackingInteraction = MutableLiveData<CustomOffersTrackingInteraction>()

    var regularPageData: Pair<Long, Long> = Pair(0, 1)
    var favPageData: Pair<Long, Long> = Pair(0, 1)

    var userId: String = ""
    var cardId: String = ""

    fun initOffersData() {
        viewModelScope.launch(backgroundDispatcher) {
            runSuspendCatching {
                val loyalty = advantagesUseCase.getLoyaltyStatus().await()
                if (loyalty is LoyaltyStatus.Card) {
                    userId = useCase.getAccountID() ?: ""
                    cardId = loyalty.account.loyaltyCard?.cardNumber ?: ""
                }
                getAllOffers()
            }
        }
    }

    private suspend fun getAllOffers() {
        val onlineStore = useCase.isOnlineStore()
        loadMoreRegularOffers(0)?.let { result ->
            result.getOrNull()?.let { response ->
                rawOffers.clear()
                rawOffers.addAll(response.offers)
                maxOffers = response.offersTotalNumber
                regularPageData =
                    regularPageData.copy(first = response.currentPage, second = response.totalPages)
                _customOffers.value = CustomOffersUIData(
                    onlineStore,
                    response.offersTotalNumber.toInt(),
                    convertOfferResponseToListOffers(response),
                    useCase.hasNavigationOptout(),
                ).toState()
            } ?: kotlin.run {
                trackingScreen.postValue(CustomOffersTracking.Error)
                result.exceptionOrNull()?.let {
                    _customOffers.value = it.toState()
                }
            }
        }
        loadMoreFavOffers(0)?.let { result ->
            result.getOrNull()?.let { response ->
                rawFavOffers.clear()
                rawFavOffers.addAll(response.offers)
                favPageData =
                    favPageData.copy(first = response.currentPage, second = response.totalPages)
                _customFavOffers.value = CustomOffersUIData(
                    onlineStore,
                    response.offersTotalNumber.toInt(),
                    convertOfferResponseToListOffers(response),
                ).toState()
            } ?: kotlin.run {
                trackingScreen.postValue(CustomOffersTracking.Error)
                result.exceptionOrNull()?.let {
                    _customFavOffers.value = it.toState()
                }
            }
        }
    }

    private suspend fun loadMoreRegularOffers(increment: Int = 1): Result<CustomOfferResponse>? {
        return if (
            regularPageData.first + 1 <= regularPageData.second ||
            increment == 0
        ) {
            useCase.getCustomOffers(userId, cardId, regularPageData.first + increment)
        } else {
            null
        }
    }

    private suspend fun loadMoreFavOffers(increment: Int = 1): Result<CustomOfferResponse>? {
        return if (
            favPageData.first + 1 <= favPageData.second ||
            increment == 0
        ) {
            useCase.getCustomFavOffers(userId, cardId, favPageData.first + increment)
        } else {
            null
        }
    }

    private fun convertOfferResponseToListOffers(response: CustomOfferResponse): List<CustomOfferUIData> {
        return response.offers.map {
            it.createUIDataFromOffer(now)
        }
    }

    fun loadMore() {
        viewModelScope.launch(backgroundDispatcher) {
            loadMoreRegularOffers()?.let { result ->
                result.getOrNull()?.let { response ->
                    (_customOffers.value as? State.Success)?.let {
                        rawOffers.addAll(response.offers)
                        regularPageData = regularPageData.copy(
                            first = response.currentPage,
                            second = response.totalPages,
                        )
                        val listUiData = ArrayList(it.data.listOffers)
                        listUiData.addAll(convertOfferResponseToListOffers(response))
                        _customOffers.value = it.data.copy(listOffers = listUiData).toState()
                    }
                } ?: kotlin.run {
                    _wordingFeedback.emit(
                        SnackBarComposeDataHolder(
                            resources.getString(R.string.custom_offers_pagination_error),
                        ),
                    )
                }
            }
        }
    }

    fun loadMoreFav() {
        viewModelScope.launch(backgroundDispatcher) {
            loadMoreFavOffers()?.let { result ->
                result.getOrNull()?.let { response ->
                    (_customFavOffers.value as? State.Success)?.let {
                        rawFavOffers.addAll(response.offers)
                        favPageData = favPageData.copy(
                            first = response.currentPage,
                            second = response.totalPages,
                        )
                        val listUiData = ArrayList(it.data.listOffers)
                        listUiData.addAll(convertOfferResponseToListOffers(response))
                        _customFavOffers.value = it.data.copy(listOffers = listUiData).toState()
                    }
                } ?: kotlin.run {
                    _wordingFeedback.emit(
                        SnackBarComposeDataHolder(
                            resources.getString(R.string.custom_offers_pagination_error),
                        ),
                    )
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
                            !offer.favorite,
                        ),
                    )
                    refreshFavoriteStatus(offer)
                    val wording = if (offer.favorite) {
                        R.string.custom_offers_unfav
                    } else {
                        R.string.custom_offers_fav
                    }
                    _wordingFeedback.emit(
                        SnackBarComposeDataHolder(resources.getString(wording)),
                    )
                } else {
                    _wordingFeedback.emit(
                        SnackBarComposeDataHolder(
                            resources.getString(R.string.custom_offers_fav_error),
                        ),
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
                _customOffers.value = uiData.data.copy(listOffers = refreshedOffers).toState()
            }
            (_customFavOffers.value as? State.Success)?.let { uiData ->
                rawFavOffers.firstOrNull {
                    it.offerId == offer.offerId
                }?.apply {
                    favorite = !favorite
                } ?: kotlin.run {
                    rawFavOffers.add(offer.data.copy(favorite = true))
                }
                val refreshedOffers = rawFavOffers
                    .filter { it.favorite }
                    .map { it.createUIDataFromOffer(now) }
                _customFavOffers.value = uiData.data.copy(
                    maxNbOffers = refreshedOffers.size,
                    listOffers = refreshedOffers,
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
    val optout: Boolean = false,
)

enum class CustomOfferUnavailabilityType {
    AVAILABLE,
    PERSONNAL_USES_REACHED,
    MAX_USES_REACHED,
}

@Parcelize
@Keep
data class CustomOfferUIData(
    val image: String,
    val discountValue: Pair<String, Int>,
    val discountType: Int,
    val discountQuantity: Long,
    val title: String,
    val daysRemaining: Long,
    val endDate: String,
    val offersRemaining: Long,
    val maxAvailableOffers: Long,
    val totalProducts: Int,
    val offerId: String,
    val favorite: Boolean,
    val freeBundleQty: Int,
    val data: CustomOffer,
    val availabilityType: CustomOfferUnavailabilityType = CustomOfferUnavailabilityType.AVAILABLE,
    val maxUsesReachedDate: String? = null,
) : Parcelable
