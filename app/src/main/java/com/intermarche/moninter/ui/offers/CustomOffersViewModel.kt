package com.intermarche.moninter.ui.offers

import android.os.Parcelable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.offers.CustomOfferDiscount
import com.intermarche.moninter.domain.offers.CustomOfferType
import com.intermarche.moninter.domain.offers.CustomOfferUnit
import com.intermarche.moninter.domain.offers.CustomOffersUseCase
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.toState
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.disposables.CompositeDisposable
import kotlinx.android.parcel.Parcelize
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await

class CustomOffersViewModelFactory(
    private val useCase: CustomOffersUseCase,
    private val advantagesUseCase: AccountAdvantagesUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CustomOffersViewModel(
            useCase,
            advantagesUseCase
        ) as T
    }
}

class CustomOffersViewModel(
    private val useCase: CustomOffersUseCase,
    private val advantagesUseCase: AccountAdvantagesUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val compositeDisposable = CompositeDisposable()

    private val _customOffers = MutableStateFlow<State<CustomOffersUIData>>(loading())
    val customOffers: StateFlow<State<CustomOffersUIData>> = _customOffers

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    fun getCustomOffersData() {
        viewModelScope.launch(backgroundDispatcher) {
            val loyalty = advantagesUseCase.getLoyaltyStatus().await()
            val onlineStore = useCase.isOnlineStore()

            if (loyalty is LoyaltyStatus.Card) {
                val userId = useCase.getAccountID()
                val cardId = loyalty.account.loyaltyCard?.cardNumber

                if (userId != null && cardId != null) {
                    val listOffers = useCase.getCustomOffers(userId, cardId).map {
                        it.offers
                            .filter { offer ->
                                offer.products.isNotEmpty()
                            }
                            .map { offer ->
                                CustomOfferUIData(
                                    offer.image,
                                    getDiscountUnit(offer.discount),
                                    getDiscountType(offer.discount),
                                    offer.discount.minimumNumberProduct,
                                    offer.name,
                                    offer.nbDaysRemaining,
                                    offer.numberOfRemainingOffers,
                                    offer.products.size,
                                    offer.offerId
                                )
                            }
                    }.getOrDefault(emptyList())
                    _customOffers.value = CustomOffersUIData(onlineStore, listOffers).toState()
                }
            }
        }
    }

    private fun getDiscountUnit(discount: CustomOfferDiscount): Pair<String, Int> {
        return when (discount.unit) {
            CustomOfferUnit.PERCENTAGE -> Pair(
                discount.value.toInt().toString(),
                R.string.custom_offers_discount_value_percentage
            )
            CustomOfferUnit.CURRENCY -> Pair(
                PriceFormatter.format(price = discount.value),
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
}

data class CustomOffersUIData(
    val onlineStore: Boolean = false,
    val listOffers: List<CustomOfferUIData> = emptyList()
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
    val offerId: String
) : Parcelable
