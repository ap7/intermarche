package com.intermarche.moninter.ui.product.productcell

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * This class is used to read feature flipping for new ProductCell design.
 * Will be removed in the future.
 */
object CellProductRenderChooser {
    var isProductCellRedesignEnabled = false
    var isPromotionProductBlocEnabled = false

    init {
        val lifecycle = ProcessLifecycleOwner.get().lifecycle
        lifecycle.coroutineScope.launch(Dispatchers.IO) {
            updateFeatureFlippingValue()
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                updateFeatureFlippingValue()
            }
        }
    }

    private fun updateFeatureFlippingValue() {
        isProductCellRedesignEnabled = FeatureFlippingConfig.isProductTileRedesignEnabled()
        isPromotionProductBlocEnabled = FeatureFlippingConfig.isConsumerPromotionProductEnabled()
    }
}
