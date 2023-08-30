package com.intermarche.moninter.ui.checkout.recap

import androidx.databinding.ObservableArrayList
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.resources
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.ui.checkout.packages.SellerRecapDeliveryItemViewHolder
import com.intermarche.moninter.ui.checkout.packages.ShippingPackageItemViewModel
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class RecapDeliveryViewModel(
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    totalCommandUseCase: TotalCommandUseCase,
    backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val tagManager: TagManager,
) : RecapBaseViewModel(totalCommandUseCase, backgroundDispatcher) {

    val deliveryRecap = ObservableArrayList<AutobindedViewModel>()

    init {
        initPackages()
    }

    private fun initPackages() {
        val itmMethod = chooseDeliveryUseCase.getSelectedMethod()

        val mkpPackages = chooseDeliveryUseCase.getPickedPackages()

        if (itmMethod != null) {
            val deliveryServiceProvider = chooseDeliveryUseCase
                .getDeliveryServiceProviderMetadatas()
            deliveryRecap.add(
                RecapDeliveryItemItm(
                    chooseDeliveryUseCase.getSelectedSlot(),
                    itmMethod.accessMode,
                    deliveryServiceProvider,
                    ShippingExtraCostViewModel(itmMethod),
                    tagManager = tagManager,
                ),
            )
            tagManager.tagContext.updateUserDeliveryPartnerProperties(
                deliveryServiceProvider?.label,
            )
        }

        mkpPackages.forEach {
            deliveryRecap.add(SellerRecapDeliveryItemViewHolder(it.key.name ?: ""))
            it.value.forEachIndexed { index, packages ->
                deliveryRecap.add(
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

    override fun saveRecap() {}
}

class RecapDeliveryViewModelFactory(
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val totalCommandUseCase: TotalCommandUseCase,
    private val tagManager: TagManager,
) {
    fun supply(): RecapDeliveryViewModel {
        return RecapDeliveryViewModel(
            chooseDeliveryUseCase,
            totalCommandUseCase,
            tagManager = tagManager,
        )
    }
}
