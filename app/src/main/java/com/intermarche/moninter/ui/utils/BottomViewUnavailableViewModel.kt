package com.intermarche.moninter.ui.utils

import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.data.local.SharedPreferencesUnavailableRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.product.ProductInfoUnavailableType

class BottomViewUnavailableModel(val unavailable: Boolean, val unavailableType: ProductInfoUnavailableType?, val repository: SharedPreferencesUnavailableRepository) : ViewModel() {

    // We allow this screen for first, third and fifth screen view
    private val eligibleScreenViews = arrayListOf(0, 2, 4)

    val initialViewVisibility = unavailable && canShowUnavailableView()
    // Used for all the fadein fadeout transitions
    val animatedViewVisibility = ObservableBoolean(initialViewVisibility)

    val notSoldInPdv = unavailableType == ProductInfoUnavailableType.PRODUCT_NOT_SOLD_IN_PDV

    val ctaClicked = MutableLiveData<Boolean>()
    private val viewClicked = MutableLiveData<Boolean>()

    init {
        if (unavailable) {
            repository.increaseSeenNumber()
        }
    }

    fun onCTAClicked() {
        animatedViewVisibility.set(false)
        repository.seenForm()
        ctaClicked.value = true
    }

    fun onViewClicked() {
        animatedViewVisibility.set(false)
        viewClicked.value = true
    }

    private fun canShowUnavailableView(): Boolean {
        return FeatureFlippingConfig.isScanExtendedUnavailableCtaEnabled() && !repository.hasSeenForm() && eligibleScreenViews.contains(repository.getUnavailableSeen())
    }
}
