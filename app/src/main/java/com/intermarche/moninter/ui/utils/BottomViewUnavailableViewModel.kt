package com.intermarche.moninter.ui.utils

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.data.local.SharedPreferencesUnavailableRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.product.ProductInfoUnavailableType
import com.intermarche.moninter.ui.utils.databinding.BOTTOM_ANIMATION_APPEAR
import com.intermarche.moninter.ui.utils.databinding.BOTTOM_ANIMATION_DISAPPEAR

class BottomViewUnavailableModel(val unavailable: Boolean, val unavailableType: ProductInfoUnavailableType?, val repository: SharedPreferencesUnavailableRepository) : ViewModel() {

    // We allow this screen for first, third and fifth screen view
    private val eligibleScreenViews = arrayListOf(1, 3, 5)

    var initialViewVisibility = ObservableBoolean(false)
    // Used for all the fadein fadeout transitions
    val animatedViewVisibility = ObservableInt(-1)

    val notSoldInPdv = unavailableType == ProductInfoUnavailableType.PRODUCT_NOT_SOLD_IN_PDV

    val ctaClicked = MutableLiveData<Boolean>()
    private val viewClicked = MutableLiveData<Boolean>()

    init {
        if (unavailable) {
            repository.increaseSeenNumber()
        }
    }

    fun displayIfNeeded() {
        initialViewVisibility.set(unavailable && canShowUnavailableView())
    }

    fun showView() {
        initialViewVisibility.set(true)
        animatedViewVisibility.set(BOTTOM_ANIMATION_APPEAR)
    }

    fun hideView() {
        animatedViewVisibility.set(BOTTOM_ANIMATION_DISAPPEAR)
    }

    fun onCTAClicked() {
        animatedViewVisibility.set(BOTTOM_ANIMATION_DISAPPEAR)
        repository.seenForm()
        ctaClicked.value = true
    }

    fun onViewClicked() {
        animatedViewVisibility.set(BOTTOM_ANIMATION_DISAPPEAR)
        viewClicked.value = true
    }

    private fun canShowUnavailableView(): Boolean {
        return FeatureFlippingConfig.isScanExtendedUnavailableCtaEnabled() && !repository.hasSeenForm() && eligibleScreenViews.contains(repository.getUnavailableSeen())
    }
}
