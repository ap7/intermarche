package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.util.AttributeSet
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Space
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import com.criteo.storetailsdk.view.models.StoButterfly
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.domain.product.details.isAvoidableScore
import com.intermarche.moninter.ui.criteo.StoButtonContentModel
import com.intermarche.moninter.ui.product.*
import com.intermarche.moninter.ui.product.details.productInfoUnavailableType
import com.intermarche.moninter.ui.shared.viewmodel.ImportantPictoViewModel
import com.intermarche.moninter.ui.shared.views.ImageOption
import com.intermarche.moninter.ui.shared.views.benefit.BenefitView
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.*
import com.intermarche.moninter.utils.android.toCategoryFormat
import com.intermarche.moninter.utils.android.toHtmlSpanned
import kotlinx.android.synthetic.main.product_list_item.view.*
import kotlin.properties.Delegates


class ProductCellLayout(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs), LifecycleObserver {

    companion object {
        var clickEnabled = true
    }

    init {
        if (context is AppCompatActivity) {
            context.lifecycle.addObserver(this)
        }
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    fun onResume() {
        clickEnabled = true
    }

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
    val cartButtons by bindView<FrameLayout>(R.id.cart_buttons_container)
    val volumeTextView by bindView<TextView>(R.id.search_result_cell_volume)
    val productOriginTextView by bindView<TextView>(R.id.search_result_product_origin)
    val pictogramView by bindView<ImageView>(R.id.cart_item_product_quality_picto)
    val unavailableProductTextView by bindView<TextView>(R.id.search_result_cell_unavailable_product)
    val unavailableProductContainer by bindView<ConstraintLayout>(R.id.search_result_cell_unavailable_product_container)
    val benefitView by bindView<BenefitView>(R.id.search_result_cell_benefit)
    val importantPictoContainer by bindView<LinearLayout>(R.id.search_result_cell_important_picto)
    val importantPictoForAnimations by bindView<ImageView>(R.id.product_important_picto_icon_animations)
    val importantPictoIcon by bindView<ImageView>(R.id.product_important_picto_icon)
    val importantPictoPointNbr by bindView<TextView>(R.id.product_important_picto_point)
    val importantPictoLabel by bindView<TextView>(R.id.product_important_picto_label)
    val marketPlaceSellerView by bindView<TextView>(R.id.market_place_seller)
    val marketPlaceDeliveryView by bindView<TextView>(R.id.market_place_delivery)
    val addToShoppingListButton by bindView<ImageView>(R.id.add_product_to_list_button)
    val imageAvoid by bindView<ImageView>(R.id.image_avoid)
    val flashSaleContainer by bindView<ConstraintLayout>(R.id.flash_sale_container)
    val spaceImage by bindView<Space>(R.id.margin_image)
    private val scoreText by bindView<TextView>(R.id.score_text)
    private val scoreContainer by bindView<View>(R.id.score_container)
    private val scoreBorder by bindView<View>(R.id.score_border)
    private val innitBorder by bindView<ImageView>(R.id.innit_border_color)
    private val categoryTextView by bindView<TextView>(R.id.search_result_product_category)

    private var listener: ProductClickListener? = null
    var hasImportantPicto: Boolean = false

    var quantity: Int by Delegates.observable(0) { _, old, new ->
        (tag as CellProductModel).apply {
            quantityTextView.wording = quantityLabel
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

    fun bind(model: CellProductModel, isProductReplace: Boolean, isUserConnected: Boolean, onInnitDisplayedListener: ((view: View) -> Unit)? = null) {
        val isProductAvailable = model.product.isAvailable

        model.product.getScoreInnit()?.let { productScoreInit ->
            scoreText.text = productScoreInit.formattedScore()
            setScoreSolidColor(image_circle, productScoreInnit = productScoreInit)
            setScoreBorderColor(innitBorder, productScoreInnit = productScoreInit)
            if (productScoreInit.isAvoidableScore()) {
                imageAvoid.show()
            } else {
                imageAvoid.go()
            }
            scoreContainer.show()
            scoreBorder.show()
            innitBorder.show()

            // We delay the listener call to allow the view some time to be displayed on screen
            Handler().postDelayed({ onInnitDisplayedListener?.invoke(scoreText)}, 500)

        } ?: kotlin.run {
            scoreContainer.go()
            scoreBorder.go()
            innitBorder.go()
        }
        categoryTextView.apply {
            if (model.product.category?.isNotBlank() == true){
                spaceImage.go()
                show()
            } else{
                spaceImage.show()
                go()
            }
            text = model.product.category?.toCategoryFormat(context)?:""
        }

        shoppingCartView.setImageResource(if (isProductReplace) R.drawable.ic_substitution else R.drawable.ic_cart_add)
        model.apply {
            if (FeatureFlippingConfig.isMarketplaceEnabled()) {
                marketPlaceSeller?.let {
                    marketPlaceSellerView.wording = resources?.getString(R.string.solde_by, marketPlaceSeller)?.toHtmlSpanned();
                    marketPlaceSellerView.show()
                } ?: run {
                    marketPlaceSellerView.go()

                }
                marketPlaceDelivery?.let {
                    marketPlaceDeliveryView.wording = it
                    marketPlaceDeliveryView.show()
                } ?: run {
                    marketPlaceDeliveryView.go()
                }
            } else {
                marketPlaceSellerView.go()
                marketPlaceDeliveryView.go()
            }
            tag = this
            this@ProductCellLayout.quantity = quantity
            descriptionTextView.wording = description
            conditioningTextView.wording = product.conditioning
            priceTextView.wording = price
            if (pricePerUnit != null && isProductAvailable) {
                volumePriceTextView.wording = pricePerUnit
            } else {
                volumePriceTextView.hide()
            }
            product.toVolumeLabel()?.let {
                volumeTextView.apply {
                    wording = it
                    show()
                }
            } ?: volumeTextView.go()
            productOriginTextView.apply { productOrigin.let {
                    if (it.isBlank()){
                        go()
                    }else{
                        wording = it
                        show()
                    }
                }
            }
            pictogramView.apply {
                model.product.pictograms.firstOrNull { it.idCategory == Product.Pictogram.CategoryType.QUALITY.id }?.let {
                    loadUrl(it.imageUrl)
                    show()
                } ?: go()
            }
            hasImportantPicto = setImportantPicto(model)

            originPriceTextView.apply {
                if (isProductAvailable){
                    priceOrigin?.let {
                        wording = it
                        show()
                    } ?: go()}
                else{
                    go()
                }
            }

            priceTextView.setTextColor(context.getColorCompat(if (benefit == null) R.color.text_black else R.color.intermarche_basket_red))

            shoppingCartView.setOnClickListener { listener?.onShoppingCartClick(this@ProductCellLayout, model) }
            quantityTextView.setOnClickListener { listener?.onShoppingCartQuantityClick(this@ProductCellLayout, model) }

            this@ProductCellLayout.quantity = quantity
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
                    go()
                } else {
                    bindBenefit(benefit)
                    show()
                }
            }

            addToShoppingListButton.apply {
                visibility = if (!model.product.isMarketPlace && isUserConnected && !isProductReplace) {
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
    private fun setImportantPicto(model: CellProductModel): Boolean {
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
                wording = it.points
                if (it.points == null) go() else show()
            }
            importantPictoLabel.apply {
                wording = it.label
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


    private fun transitionName(model: CellProductModel, resId: Int) = "${this.resources.getString(resId)}_${model.product.idProduit}"


    private fun setProductAvailable(model: CellProductModel, isAvailable: Boolean) {
        if (isAvailable) {
            unavailableProductContainer.go()
            priceTextView.show()
            this@ProductCellLayout.isEnabled = true
            descriptionTextView.setTextColor(context.getColorCompat(R.color.text_black))
            conditioningTextView.setTextColor(context.getColorCompat(R.color.text_black))
            volumeTextView.setTextColor(Color.BLACK)
            val drawable = volumeTextView.background as GradientDrawable
            drawable.setStroke(1, Color.BLACK)
            shoppingCartView.isEnabled = true
            quantityTextView.isEnabled = true
            cartButtons.show()
            setOnClickListener {
                listener?.let {
                    if (clickEnabled) {
                        it.onShowDetails(model.product)
                        clickEnabled = false
                    }
                }
            }
        } else {
            volumePriceTextView.go()
            originPriceTextView.go()
            unavailableProductContainer.show()
            unavailableProductContainer.visibility = VISIBLE
            unavailableProductTextView.wording = if (FeatureFlippingConfig.isScanExtendedEnabled()||FeatureFlippingConfig.isScanExtendedV2Enabled()) {
                model.product.productInfoUnavailableType?.let {
                    unavailableProductTextView.setDrawableLeft(it.picto)
                    context.getString(R.string.search_product_unavailable)
                }?:""
            } else {
                model.product.productInfoUnavailableType?.let {
                    unavailableProductContainer.alpha=it.alpha
                    unavailableProductTextView.setDrawableRight(it.picto)
                    context.getString(it.specialLabel)
                }?:""
            }
            this@ProductCellLayout.isEnabled = false
            descriptionTextView.setTextColor(context.getColorCompat(R.color.text_light))
            conditioningTextView.setTextColor(context.getColorCompat(R.color.text_light))
            volumeTextView.setTextColor(context.getColorCompat(R.color.text_light))
            val drawable = volumeTextView.background as GradientDrawable
            drawable.setStroke(1, context.getColorCompat(R.color.text_light))
            shoppingCartView.isEnabled = false
            quantityTextView.isEnabled = false
            cartButtons.go()
            this.setOnClickListener(null)
            priceTextView.go()

        }
    }


    fun setOnProductClickListener(l: ProductClickListener) {
        listener = l
    }

    interface ProductClickListener {
        fun onShoppingCartClick(view: ProductCellLayout, model: CellProductModel)
        fun onShoppingCartQuantityClick(view: ProductCellLayout, model: CellProductModel)
        fun onShowDetails(product: Product)
        fun onAddToShoppingListClick(product: Product)
    }


}

sealed class ItemListModels
data class ButterFlyModel(val stoButterfly: StoButterfly, val buttonsButterfly: List<StoButtonContentModel>) : ItemListModels()

data class CellProductModel(val product: Product,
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
                            val productOrigin: String,
                            val marketPlaceSeller: String?,
                            val offerId: String? = null,
                            val marketPlaceDelivery: String?) : ItemListModels() {

    override fun equals(other: Any?): Boolean {
        if (other == null || other !is CellProductModel) return false
        return other.product == product && other.quantity == quantity
    }

    override fun hashCode(): Int {
        return product.hashCode() + quantity.hashCode()
    }

}
