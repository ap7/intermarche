package com.intermarche.moninter.ui.shared.views.product

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.getUnitsPerWeight
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getQuantity
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.shared.views.benefit.BenefitView
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.android.toCategoryFormat
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show

class ReadOnlyProductView(override val view: View, val hideBenefit: Boolean = false) : ViewHolderDelegate<UiReadOnlyProduct> {
    private val descriptionView = view.findViewById<TextView>(R.id.order_product_description)
    private val conditioningView = view.findViewById<TextView>(R.id.order_product_conditioning)
    private val benefitView = view.findViewById<BenefitView>(R.id.order_product_benefit)
    private val imageView = view.findViewById<ImageView>(R.id.order_product_image)
    private val productOriginView = view.findViewById<TextView>(R.id.search_result_product_origin)
    private val productCategoryView = view.findViewById<TextView>(R.id.search_result_product_category)
    private val volumeView = view.findViewById<TextView>(R.id.order_product_volume)
    private val productPriceView = view.findViewById<TextView>(R.id.order_product_product_price)
    private val totalPriceView = view.findViewById<TextView>(R.id.order_product_total_price)
    private val totalInitialPriceView = view.findViewById<TextView>(R.id.order_product_total_initial_price)
    private val quantityView = view.findViewById<TextView>(R.id.order_product_quantity)
    private val pictogramView = view.findViewById<ImageView>(R.id.cart_item_product_quality_picto)
    private val unitsPerWeightView = view.findViewById<TextView>(R.id.cart_item_units_per_weight)

    override fun bindItem(item: UiReadOnlyProduct) {
        item.apply {
            descriptionView.wording = description
            conditioningView.wording = conditioning
            quantityView.wording = quantityLabel
            imageView.apply { loadUrl(imageUrl) }
            productPriceView.wording = productPrice
            totalPriceView.wording = totalPriceLabel
            totalInitialPriceView.wording = totalInitialPriceLabel

            volumeView.apply {
                wording = volume
                if (volume == null) go() else show()
            }

            benefitView.apply {
                if (hideBenefit || benefit == null) {
                    hide()
                } else {
                    bindBenefit(benefit)
                    show()
                }
            }

            pictogramView.apply {
                product?.pictograms?.firstOrNull { it.idCategory == Product.Pictogram.CategoryType.QUALITY.id }?.let {
                    loadUrl(it.imageUrl)
                    show()
                } ?: go()
            }

            productOriginView.apply {
                product?.productOrigin?.formatOrigin()?.let {
                    if (it.isNotBlank()) {
                        wording = it
                        show()
                    } else {
                        go()
                    }
                } ?: go()
            }

            productCategoryView.apply {
                product?.category?.toCategoryFormat(context)?.let {
                    if (it.isNotBlank()) {
                        wording = it
                        show()
                    } else {
                        go()
                    }
                } ?: go()
            }

            unitsPerWeightView.apply {
                val product = item.product
                item.quantityIncrementCount?.let { quantity ->
                    val unitsPerWeight = product?.getUnitsPerWeight(product.getQuantity(quantity))
                    unitsPerWeight?.let {
                        wording = it
                        show()
                    } ?: go()
                } ?: go()

            }
        }
    }
}
