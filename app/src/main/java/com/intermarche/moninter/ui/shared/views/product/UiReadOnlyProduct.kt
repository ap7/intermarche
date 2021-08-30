package com.intermarche.moninter.ui.shared.views.product

import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import java.util.Currency
import java.util.Locale

data class UiReadOnlyProduct(val imageUrl: String?,
                             val description: CharSequence,
                             val totalPriceLabel: CharSequence,
                             val totalInitialPriceLabel: CharSequence?,
                             val quantityLabel: String,
                             val product: Product?,
                             val locale: Locale,
                             val currency: Currency,
                             val resources: AndroidResources,
                             val quantityIncrementCount: Int? = null,
                             var status: String?) : MixedDelegate.Item {
    override val viewType = R.id.type_read_only_product_item

    val conditioning = product?.conditioning

    val productPrice: String? = product?.toPricePerUnitLabel(locale)

    val volume = product?.toVolumeLabel(locale)

    val benefit: UiBenefit? = product?.benefit?.toUiBenefit(resources, locale, currency)
}
