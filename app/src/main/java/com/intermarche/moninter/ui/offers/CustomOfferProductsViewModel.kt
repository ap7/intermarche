package com.intermarche.moninter.ui.offers

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.AddToCartRules
import com.intermarche.moninter.domain.offers.CustomOffersUseCase
import com.intermarche.moninter.domain.offers.toBenefit
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.designsystem.molecules.SnackBarComposeDataHolder
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.ui.toState
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.disposables.CompositeDisposable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CustomOfferProductsViewModelFactory(
    private val useCase: CustomOffersUseCase,
    private val resources: AndroidResources,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CustomOfferProductsViewModel(
            useCase,
            resources
        ) as T
    }
}

class CustomOfferProductsViewModel(
    private val useCase: CustomOffersUseCase,
    private val resources: AndroidResources,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val compositeDisposable = CompositeDisposable()

    private val _customOfferProducts = MutableStateFlow<State<List<CellProductModel>>>(loading())
    val customOfferProducts: StateFlow<State<List<CellProductModel>>> = _customOfferProducts

    private val _wordingFeedback = MutableSharedFlow<SnackBarComposeDataHolder>()
    val wordingFeedback: SharedFlow<SnackBarComposeDataHolder> = _wordingFeedback

    val customOffer = MutableLiveData<CustomOfferUIData>()
    val isOnlineStore = MutableLiveData(false)

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    fun getCustomOffersData(displayLoading: Boolean = false) {
        if (displayLoading) {
            _customOfferProducts.value = loading()
        }
        customOffer.value?.let { customOffer ->
            viewModelScope.launch(backgroundDispatcher) {
                isOnlineStore.postValue(useCase.isOnlineStore())
                val products = useCase.getCustomOfferProducts(customOffer.offerId)
                val overriddenBenefits = arrayListOf(customOffer.data.discount.toBenefit())
                // We override the benefits and the cart rules to force custom offer benefits
                // and hide the addToCart icon
                products.getOrNull()?.map {
                    it.copy(
                        benefits = overriddenBenefits,
                        addToCartRules = AddToCartRules(false, false, false, false, false)
                    )
                        .toCellModel(resources = resources, locale = countryLocale)
                }?.let {
                    _customOfferProducts.value = it.toState()
                    _wordingFeedback.emit(
                        SnackBarComposeDataHolder(
                            resources.getString(R.string.advantages_custom_offer_startup_message)
                        )
                    )
                } ?: kotlin.run {
                    _customOfferProducts.value =
                        State.Error(Throwable("Error while fetching products"))
                }
            }
        }
    }

    fun storeOfferInfos(offer: CustomOfferUIData?) {
        offer?.let {
            customOffer.value = it
        }
    }
}
