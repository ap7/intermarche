package com.intermarche.moninter.ui.checkout.packages

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.resources
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.checkout.delivery.CheckoutFooterUiState
import com.intermarche.moninter.ui.checkout.recap.RecapDeliveryItemItm
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

class PackagesSellerMainViewModel(
    val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    val totalCommandUseCase: TotalCommandUseCase,
    private val tagManager: TagManager,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val _state = MutableStateFlow(
        CheckoutFooterUiState(
            actionLabelRes = R.string.common_continue,
            enabled = false,
            onClick = ::onNextClicked,
        ),
    )
    val state: StateFlow<CheckoutFooterUiState> = _state

    private val cartSellers = chooseDeliveryUseCase.mkpSellers

    private var currentIndex: Int = 0
    val isRecapExpanded: ObservableBoolean = ObservableBoolean(true)
    val isRecapVisible: ObservableBoolean = ObservableBoolean(false)
    val recapItems: ObservableArrayList<AutobindedViewModel> = ObservableArrayList()
    val nextRedirection: MutableLiveData<NextPackagesSellerRedirection> = MutableLiveData(
        if (!cartSellers.isEmpty()) {
            NextSellerRedirection(
                cartSellers.first(),
                isFirst = true,
            )
        } else {
            Finish
        },
    )

    fun updateRecapItems() {
        if (!FeatureFlippingConfig.isShowRecapPackagesEnabled()) {
            return
        }
        recapItems.clear()
        val itmMethod = chooseDeliveryUseCase.getSelectedMethod()
        if (itmMethod != null) {
            recapItems.add(
                RecapDeliveryItemItm(
                    chooseDeliveryUseCase.getSelectedSlot(),
                    itmMethod.accessMode,
                    chooseDeliveryUseCase.getDeliveryServiceProviderMetadatas(),
                    ShippingExtraCostViewModel(itmMethod),
                    tagManager = tagManager,
                ),
            )
        }

        cartSellers.forEach {
            val sellerPickedPackages = chooseDeliveryUseCase.getCartSellerPickedPackages(it)
            if (sellerPickedPackages.isNotEmpty()) {
                recapItems.add(SellerRecapDeliveryItemViewHolder(it.name ?: ""))
                sellerPickedPackages.filter { item -> item.pickedShippingType != null }
                    .forEachIndexed { index, packages ->
                        recapItems.add(
                            ShippingPackageItemViewModel(
                                packId = index + 1,
                                timeToShip = packages.leadTimeToShip,
                                shippingType = packages.pickedShippingType!!,
                                days = resources.getString(R.string.days),
                            ),
                        )
                    }
            }
        }
        isRecapVisible.set(recapItems.isNotEmpty())
    }

    init {
        updateRecapItems()
    }

    suspend fun doOnStart() = withContext(backgroundDispatcher) {
        totalCommandUseCase.totalCommand.collect { totalCommand ->
            _state.update { it.copyTotalCommand(totalCommand) }
        }
    }

    fun toggleRecapVisibility() {
        isRecapExpanded.set(!isRecapExpanded.get())
    }

    fun getCurrentCartIndex() = currentIndex + if (chooseDeliveryUseCase.hasItmDeliveries) 2 else 1

    private fun onNextClicked() {
        updateRecapItems()

        tagManager.sendCheckoutNext(PackagesSellerFragment::class.simpleName)

        nextRedirection.value = if (currentIndex < (cartSellers.size - 1)) {
            currentIndex++
            NextSellerRedirection(seller = cartSellers.elementAt(currentIndex), isFirst = false)
        } else if (!chooseDeliveryUseCase.hasItmDeliveries &&
            cartSellers.size == 1
        ) {
            RecapAddress
        } else {
            RecapDelivery
        }
    }

    fun onBack() {
        if (currentIndex >= 0) { // Defensive when back called multiple times.
            chooseDeliveryUseCase.clearCartSellerPickedPackage(cartSellers.elementAt(currentIndex))
            currentIndex--
            if (currentIndex < 0) {
                chooseDeliveryUseCase.dropCartSellerPickedPackages()
            } else {
                updateRecapItems()
                chooseDeliveryUseCase.clearCartSellerPickedPackage(cartSellers.elementAt(currentIndex))
            }
        }
    }

    fun setNextEnabled(isEnabled: Boolean) {
        _state.update { it.copy(enabled = isEnabled) }
    }
}

class PackagesSellerMainViewModelFactory(
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val totalCommandUseCase: TotalCommandUseCase,
    private val tagManager: TagManager,
) : Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return PackagesSellerMainViewModel(
            chooseDeliveryUseCase,
            totalCommandUseCase,
            tagManager,
        ) as T
    }
}
