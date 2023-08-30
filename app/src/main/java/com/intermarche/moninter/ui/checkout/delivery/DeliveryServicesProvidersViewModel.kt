package com.intermarche.moninter.ui.checkout.delivery

import android.content.Context
import android.view.View
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.INTERACTION_CHOOSE_PARTNER_CLICK
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProviderMetaData
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import com.intermarche.moninter.utils.PriceFormatter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

class DeliveryServicesProvidersViewModel(
    val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val totalCommandUseCase: TotalCommandUseCase,
    private val tagManager: TagManager,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val _state = MutableStateFlow(
        CheckoutFooterUiState(
            actionLabelRes = R.string.common_continue,
            enabled = false,
            onClick = ::goToNextActivity,
        ),
    )
    val state: StateFlow<CheckoutFooterUiState> = _state

    private val selectedDeliveryProviderId: MutableLiveData<String> = MutableLiveData()
    val items = MediatorLiveData<List<AutobindedViewModel>>()

    init {
        items.addSource(selectedDeliveryProviderId) { items.postValue(buildItems()) }
        items.postValue(buildItems())
    }

    suspend fun doOnStart() = withContext(backgroundDispatcher) {
        totalCommandUseCase.totalCommand.collect { totalCommand ->
            _state.update { it.copyTotalCommand(totalCommand) }
        }
    }

    val chosenPartnerLabel: String?
        get() = chooseDeliveryUseCase.getDeliveryServiceMetadatasById(selectedDeliveryProviderId.value)?.label

    var cartHeaderViewModel: CartHeaderViewModel = CartHeaderViewModel(
        sellerId = ITM_SELLER_ID,
        sellerName = ITM_SELLER_NAME,
        cartsCount = totalCommandUseCase.sellerCount,
        cartNumber = 1,
        productCount = totalCommandUseCase.getProductCount(ITM_SELLER_ID),
        price = totalCommandUseCase.getCartPrice(ITM_SELLER_ID),
        clearCart = null,
    )

    private fun buildItems(): List<AutobindedViewModel> {
        val serviceProviderList = chooseDeliveryUseCase.getDeliveryServiceProviders()

        val list = ArrayList<AutobindedViewModel>()
        list.add(DeliveryServiceProviderHeaderViewModel())

        list.addAll(
            serviceProviderList.map { serviceProvider ->
                chooseDeliveryUseCase.getDeliveryServiceMetadatasById(serviceProvider.id)
                    ?.let { serviceProviderMetaData ->
                        DeliveryServicesProviderItemViewModel(
                            providerMetaData = serviceProviderMetaData,
                            deliveryCost = serviceProvider.deliveryCost,
                            onDeliveryServiceProviderPicked = ::onClickItem,
                            isSelected = serviceProvider.id == selectedDeliveryProviderId.value,
                        )
                    }
            }.filterNotNull(),
        )

        list.add(DeliverServiceProviderFooterViewModel(chooseDeliveryUseCase.getSelectedMethod()))
        return list
    }

    private fun onClickItem(partnerId: String) {
        selectedDeliveryProviderId.postValue(partnerId)
        _state.update { it.copy(enabled = true) }
        chooseDeliveryUseCase.setDeliveryServiceProvider(partnerId)
    }

    enum class NextActivityType {
        CHECKOUT_RECAP_ACTIVITY,
        MKP_PACKAGES_SELLER,
    }

    val nextActivityToDisplay = MutableLiveData<NextActivityType>()
    private fun goToNextActivity() {
        tagManager.tagEvent(
            appellant = INTERACTION_CHOOSE_PARTNER_CLICK,
            eventLabel = chosenPartnerLabel,
        )
        tagManager.sendCheckoutNext(DeliveryServicesProvidersActivity::class.java.simpleName)

        val next: NextActivityType
        if (chooseDeliveryUseCase.hasMkpDeliveries) {
            next = NextActivityType.MKP_PACKAGES_SELLER
        } else {
            next = NextActivityType.CHECKOUT_RECAP_ACTIVITY
        }

        nextActivityToDisplay.postValue(next)
    }
}

class DeliveryServicesProvidersViewModelFactory(
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val totalCommandUseCase: TotalCommandUseCase,
    private val tagManager: TagManager,

) {
    fun supply() = DeliveryServicesProvidersViewModel(
        chooseDeliveryUseCase,
        totalCommandUseCase,
        tagManager,
    )
}

class DeliveryServicesProviderItemViewModel(
    val providerMetaData: ServiceProviderMetaData,
    deliveryCost: DeliveryMethod.DeliveryCost,
    val onDeliveryServiceProviderPicked: (String) -> Unit,
    val isSelected: Boolean,
) : AutobindedViewModel {
    override val layout: Int = R.layout.delivery_service_provider_item_layout
    override val variable: Int = BR.model

    val totalFees: Double? = deliveryCost.totalCost
    private val locationFee: Double = deliveryCost.locationFees
    private val volumeFee: Double = deliveryCost.volumeFees

    fun onClick(view: View?) {
        onDeliveryServiceProviderPicked.invoke(providerMetaData.idServiceProvider)
    }

    fun getSpecialMentionText(context: Context): String {
        return when {
            volumeFee > 0.0 && locationFee > 0.0 -> context.getString(
                R.string.delivery_services_provider_fees_remak_all_fees,
                PriceFormatter.format(price = locationFee),
                PriceFormatter.format(price = volumeFee),
            )
            volumeFee > 0.0 && locationFee <= 0.0 -> context.getString(
                R.string.delivery_services_provider_fees_remak_volume_fees_only,
                PriceFormatter.format(price = volumeFee),
            )
            volumeFee <= 0.0 && locationFee > 0.0 -> context.getString(
                R.string.delivery_services_provider_fees_remak_location_fees_only,
                PriceFormatter.format(price = locationFee),
            )
            else -> ""
        }
    }

    val hasSpecialMention = (volumeFee > 0.0) || (locationFee > 0.0)
    val hasDescription = providerMetaData.description?.isNotEmpty() ?: false
}

class DeliveryServiceProviderHeaderViewModel(
    override val layout: Int = R.layout.delivery_service_provider_header_view,
    override val variable: Int = BR.model,
) : AutobindedViewModel

class DeliverServiceProviderFooterViewModel(deliveryMethod: DeliveryMethod?) : AutobindedViewModel {
    override val layout: Int = R.layout.delivery_service_provider_fees_info_layout
    override val variable: Int = BR.model

    private val shippingExtraCostViewModel = deliveryMethod?.let { ShippingExtraCostViewModel(it) }
    fun getText(context: Context): String {
        return shippingExtraCostViewModel?.getLabel(context.resources) ?: ""
    }
}
