package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.CountDownTimer
import android.util.AttributeSet
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.TYPE_FLASH_SALE.CHAQUE_JOUR
import com.intermarche.moninter.domain.product.details.TYPE_FLASH_SALE.PLUSIEURS_HEURES
import com.intermarche.moninter.domain.product.details.TYPE_FLASH_SALE.PLUSIEURS_JOURS
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.MARKET_PLACE
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping.isFavouriteProductsListSecondPartEnabled
import com.intermarche.moninter.ui.shared.viewmodel.ImportantPictoViewModel
import com.intermarche.moninter.ui.shared.views.ImageOption
import com.intermarche.moninter.ui.shared.views.benefit.BenefitView
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.android.toOriginFormat
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import java.util.Calendar
import kotlin.properties.Delegates
import kotlinx.android.synthetic.main.binded_product_list_item.view.*
import timber.log.Timber
import java.util.concurrent.TimeUnit


class ProductCellLayout(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    /* *********************************************
         * Views are public for sharedElements needs
         * *********************************************/
    val descriptionTextView by bindView<TextView>(R.id.search_result_cell_description)
    val conditioningTextView by bindView<TextView>(R.id.search_result_cell_conditioning)
    val priceTextView by bindView<TextView>(R.id.search_result_cell_price)
    val originPriceTextView by bindView<TextView>(R.id.search_result_cell_origin_price)
    val volumePriceTextView by bindView<TextView>(R.id.search_result_cell_volume_price)
    val imageView by bindView<ImageView>(R.id.search_result_cell_image)
    val shoppingCartView by bindView<ImageButton>(R.id.search_result_cell_cart_button)
    val quantityTextView by bindView<Button>(R.id.search_result_cell_quantity)
    val volumeTextView by bindView<TextView>(R.id.search_result_cell_volume)
    val productOriginTextView by bindView<TextView>(R.id.search_result_product_origin)
    val pictogramView by bindView<ImageView>(R.id.cart_item_product_quality_picto)
    val unavailableProductTextView by bindView<TextView>(R.id.search_result_cell_unavailable_product)
    val benefitView by bindView<BenefitView>(R.id.search_result_cell_benefit)
    val importantPictoContainer by bindView<LinearLayout>(R.id.search_result_cell_important_picto)
    val importantPictoForAnimations by bindView<ImageView>(R.id.product_important_picto_icon_animations)
    val importantPictoIcon by bindView<ImageView>(R.id.product_important_picto_icon)
    val importantPictoPointNbr by bindView<TextView>(R.id.product_important_picto_point)
    val importantPictoLabel by bindView<TextView>(R.id.product_important_picto_label)
    val marketPlaceSellerView by bindView<TextView>(R.id.market_place_seller)
    val marketPlaceDeliveryView by bindView<TextView>(R.id.market_place_delivery)
    val addToShoppingListButton by bindView<ImageView>(R.id.add_product_to_list_button)
    val flashSaleContainer by bindView<ConstraintLayout>(R.id.flash_sale_container)

    private var listener: ProductClickListener? = null
    var hasImportantPicto: Boolean = false

    var quantity: Int by Delegates.observable(0) { _, old, new ->
        (tag as Model).apply {
            quantityTextView.text = quantityLabel
        }
        when {
            new > old && old == 0 -> {
                shoppingCartView.hide()
                quantityTextView.show()
            }
            new == 0 && old > new -> {
                shoppingCartView.show()
                quantityTextView.hide()
            }
        }
    }


    fun bind(model: Model, isExpanded: Boolean, isProductReplace: Boolean, isUserConnected: Boolean) {

        shoppingCartView.setImageResource(if (isProductReplace) R.drawable.ic_substitution else R.drawable.ic_cart_add)
        model.apply {
            if (LocalFeatureFlipping.isFeatureActivated(MARKET_PLACE)) {
                marketPlaceSeller?.let {
                    marketPlaceSellerView.text = resources?.getString(R.string.solde_by, marketPlaceSeller)?.toHtmlSpanned();
                    marketPlaceSellerView.show()
                } ?: run {
                    marketPlaceSellerView.hide()

                }
                marketPlaceDelivery?.let {
                    marketPlaceDeliveryView.text = it
                    marketPlaceDeliveryView.show()
                } ?: run {
                    marketPlaceDeliveryView.hide()
                }
            } else {
                marketPlaceSellerView.hide()
                marketPlaceDeliveryView.hide()
            }
            tag = this
            this@ProductCellLayout.quantity = quantity
            descriptionTextView.text = description
            conditioningTextView.text = product.conditioning
            priceTextView.text = price
            if (pricePerUnit != null) {
                volumePriceTextView.text = pricePerUnit
            } else {
                volumePriceTextView.go()
            }
            product.toVolumeLabel()?.let {
                volumeTextView.apply {
                    text = it
                    show()
                }
            } ?: volumeTextView.go()
            productOriginTextView.apply {
                productOrigin?.let {
                    text = it.toOriginFormat(this.context)
                    show()
                } ?: go()
            }
            pictogramView.apply {
                model.product.pictograms.firstOrNull { it.idCategory == Product.Pictogram.CategoryType.QUALITY.id }?.let {
                    loadUrl(it.imageUrl)
                    show()
                } ?: go()
            }
            hasImportantPicto = setImportantPicto(model)

            originPriceTextView.apply {
                priceOrigin?.let {
                    text = it
                    show()
                } ?: go()
            }

            priceTextView.setTextColor(context.getColorCompat(if (benefit == null) R.color.text_black else R.color.intermarche_basket_red))

            shoppingCartView.setOnClickListener { listener?.onShoppingCartClick(this@ProductCellLayout, model) }
            quantityTextView.setOnClickListener { listener?.onShoppingCartQuantityClick(this@ProductCellLayout, model) }

            this@ProductCellLayout.quantity = quantity
            val isProductAvailable = product.isAvailable
            setProductAvailable(this, isProductAvailable)
            imageView.apply {
                product.imageUrl.let {
                    if (isProductAvailable)
                        loadUrl(it, ImageOption.placeholder(R.drawable.bg_product_placeholder), ImageOption.error(R.drawable.ic_product_error))
                    else
                        loadUrl(it, ImageOption.disabled(), ImageOption.placeholder(R.drawable.bg_product_placeholder), ImageOption.error(R.drawable.ic_product_error))
                }
                transitionName = transitionName(model, R.string.shared_elt_product_image)
            }

            benefitView.apply {
                if (benefit == null) {
                    hide()
                } else {
                    bindBenefit(benefit)
                    show()
                }
            }

            addToShoppingListButton.apply {
                visibility = if (!model.product.isMarketPlace && isUserConnected && !isProductReplace && isFavouriteProductsListSecondPartEnabled()) {
                    View.VISIBLE
                } else View.GONE
            }.setOnClickListener {
                listener?.onAddToShoppingListClick(product)
            }

        }
    }

    /**
     * Setup collector view
     *
     * @return hasImportantPicto : Whether product has a collector or not
     */
    private fun setImportantPicto(model: ProductCellLayout.Model): Boolean {
        if (model.importantPictoViewModel == null) {
            importantPictoContainer.go()
            return false
        }

        model.importantPictoViewModel.let {
            importantPictoContainer.apply {
                contentDescription = it.contentDescription
                it.background.also { bg ->
                    if (bg == null) {
                        background = null
                    } else {
                        setBackgroundResource(bg)
                    }
                }
                show()
            }
            importantPictoPointNbr.apply {
                text = it.points
                if (it.points == null) go() else show()
            }
            importantPictoLabel.apply {
                text = it.label
                if (it.label == null) go() else show()
            }
            importantPictoForAnimations.apply {
                if (it.points == null) {
                    loadUrl(it.imageUrl)
                    show()
                } else {
                    go()
                }
            }


            importantPictoIcon.apply {
                if (it.points != null) {
                    loadUrl(it.imageUrl)
                    show()
                } else {
                    go()
                }
            }
            return true

        }
    }

    private fun transitionName(model: Model, resId: Int) = "${this.resources.getString(resId)}_${model.product.idProduit}"


    private fun setProductAvailable(model: Model, isAvailable: Boolean) {
        if (isAvailable) {
            unavailableProductTextView.visibility = View.GONE
            priceTextView.visibility = View.VISIBLE
            this@ProductCellLayout.isEnabled = true
            descriptionTextView.setTextColor(context.getColorCompat(R.color.text_black))
            conditioningTextView.setTextColor(context.getColorCompat(R.color.text_light))
            volumeTextView.setTextColor(Color.BLACK)
            val drawable = volumeTextView.background as GradientDrawable
            drawable.setStroke(1, Color.BLACK)
            shoppingCartView.isEnabled = true
            quantityTextView.isEnabled = true
            setOnClickListener {
                listener?.onShowDetails(model.product)
            }
        } else {
            unavailableProductTextView.visibility = VISIBLE
            unavailableProductTextView.text = context.getString(R.string.search_product_unavailable)
            priceTextView.visibility = View.GONE
            this@ProductCellLayout.isEnabled = false
            descriptionTextView.setTextColor(context.getColorCompat(R.color.text_light))
            conditioningTextView.setTextColor(context.getColorCompat(R.color.text_light))
            volumeTextView.setTextColor(context.getColorCompat(R.color.text_light))
            val drawable = volumeTextView.background as GradientDrawable
            drawable.setStroke(1, context.getColorCompat(R.color.text_light))
            shoppingCartView.isEnabled = false
            quantityTextView.isEnabled = false
            this.setOnClickListener(null)
            priceTextView.go()
        }
    }


    private fun setPictoView(imageView: ImageView, pictogram: Product.Pictogram) {
        imageView.apply {
            contentDescription = pictogram.tooltip
            loadUrl(pictogram.imageUrl)
        }
    }

    fun setOnProductClickListener(l: ProductClickListener) {
        listener = l
    }

    interface ProductClickListener {
        fun onQuickViewOpen(model: Model)
        fun onQuickViewClose(model: Model)
        fun onShoppingCartClick(view: ProductCellLayout, model: Model)
        fun onShoppingCartQuantityClick(view: ProductCellLayout, model: Model)
        fun onShowDetails(product: Product)
        fun onAddToShoppingListClick(product: Product)
    }

    data class Model(val product: Product,
                     val quantity: Int,
                     val quantityLabel: String,
                     val description: CharSequence,
                     val price: CharSequence,
                     val priceOrigin: CharSequence?,
                     val pricePerUnit: CharSequence?,
                     val benefit: UiBenefit?,
                     val benefitDescription: String?,
                     val importantPictoViewModel: ImportantPictoViewModel?,
                     val pictogramsToQuickView: List<Product.Pictogram>,
                     val productOrigin: String?,
                     val marketPlaceSeller: String?,
                     val offerId: String? = null,
                     val marketPlaceDelivery: String?) {

        override fun equals(other: Any?): Boolean {
            if (other == null || other !is Model) return false
            return other.product == product && other.quantity == quantity
        }

        override fun hashCode(): Int {
            return product.hashCode() + quantity.hashCode()
        }

    }


}

