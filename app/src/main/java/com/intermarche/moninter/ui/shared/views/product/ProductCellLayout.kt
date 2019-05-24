package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.constraintlayout.widget.Group
import androidx.transition.TransitionManager
import com.intermarche.moninter.R
import com.intermarche.moninter.R.dimen
import com.intermarche.moninter.R.string
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.ui.shared.viewmodel.ImportantPictoViewModel
import com.intermarche.moninter.ui.shared.views.ImageOption
import com.intermarche.moninter.ui.shared.views.benefit.BenefitView
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.utils.android.toOriginFormat
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import kotlin.properties.Delegates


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
    val closeQuickView by bindView<ImageView>(R.id.search_result_cell_quickview_close)
    val benefitView by bindView<BenefitView>(R.id.search_result_cell_benefit)
    val benefitDescriptionView by bindView<TextView>(R.id.search_result_cell_benefit_description)
    val pictogramsGroupView by bindView<Group>(R.id.search_result_cell_picto_group)
    val pictogramImage1View by bindView<ImageView>(R.id.search_result_cell_picto1)
    val pictogramImage2View by bindView<ImageView>(R.id.search_result_cell_picto2)
    val pictogramImage3View by bindView<ImageView>(R.id.search_result_cell_picto3)
    val importantPictoContainer by bindView<LinearLayout>(R.id.search_result_cell_important_picto)
    val importantPictoForAnimations by bindView<ImageView>(R.id.product_important_picto_icon_animations)
    val importantPictoIcon by bindView<ImageView>(R.id.product_important_picto_icon)
    val importantPictoPointNbr by bindView<TextView>(R.id.product_important_picto_point)
    val importantPictoLabel by bindView<TextView>(R.id.product_important_picto_label)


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

    var isExpanded: Boolean by Delegates.observable(false) { _, _, new ->
        when (new) {
            true -> {
                expand()
            }
            false -> {
                collapse()
            }
        }
    }

    fun bind(model: Model, isExpanded: Boolean) {
        model.apply {
            tag = this
            this@ProductCellLayout.quantity = quantity
            descriptionTextView.text = description
            descriptionTextView.transitionName = transitionName(model, R.string.shared_elt_description)
            conditioningTextView.text = product.conditioning
            priceTextView.text = price
            priceTextView.transitionName = transitionName(model, R.string.shared_elt_price)
            volumePriceTextView.text = pricePerUnit
            volumePriceTextView.transitionName = transitionName(model, R.string.shared_elt_volume_price)
            product.toVolumeLabel()?.let {
                volumeTextView.apply {
                    text = it
                    show()
                }
            } ?: volumeTextView.go()
            volumeTextView.transitionName = transitionName(model, R.string.shared_elt_volume)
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
            originPriceTextView.transitionName = transitionName(model, R.string.shared_elt_origin_price)

            priceTextView.setTextColor(context.getColorCompat(if (benefit == null) R.color.text_black else R.color.intermarche_basket_red))

            shoppingCartView.setOnClickListener { listener?.onShoppingCartClick(this@ProductCellLayout, model) }
            quantityTextView.setOnClickListener { listener?.onShoppingCartQuantityClick(this@ProductCellLayout, model) }

            this@ProductCellLayout.isExpanded = isExpanded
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
            closeQuickView.setOnClickListener {
                listener?.onQuickViewClose(this)
            }

            benefitView.apply {
                if (benefit == null) {
                    hide()
                } else {
                    bindBenefit(benefit)
                    show()
                }
                transitionName = transitionName(model, R.string.shared_elt_benefit)
            }
            benefitDescriptionView.apply {
                text = benefitDescription
                if (benefitDescription == null || !isExpanded) {
                    go()
                } else {
                    show()
                }
            }
            setPictogramsView(model)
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
                transitionName = transitionName(model, string.shared_elt_important_picto)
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

    private fun transitionName(model: Model, resId: Int) = "${this.resources.getString(resId)}_${model.product.ean13}"

    private fun collapse() {
        closeQuickView.go()
        benefitDescriptionView.go()
        descriptionTextView.maxLines = 2
        pictogramsGroupView.go()
        TransitionManager.beginDelayedTransition(this)
        updateConstraintSet(isExpanded = false, hasImportantPicto = hasImportantPicto).applyTo(this)
    }

    private fun expand() {
        closeQuickView.show()
        descriptionTextView.maxLines = 3
        benefitDescriptionView.apply {
            if (text.isNullOrEmpty()) {
                go()
            } else {
                show()
            }
        }
        pictogramsGroupView.apply {
            show()
        }
        TransitionManager.beginDelayedTransition(this)
        updateConstraintSet(isExpanded = true, hasImportantPicto = hasImportantPicto).applyTo(this)
    }

    private fun updateConstraintSet(isExpanded: Boolean, hasImportantPicto: Boolean): ConstraintSet {
        return when (isExpanded) {
            true -> ConstraintSet().apply {
                clone(this@ProductCellLayout)
                setGuidelineBegin(R.id.search_result_cell_image_ver_guideline, resources.getDimensionPixelSize(dimen.product_cell_image_expanded_width))
                setGuidelineBegin(R.id.search_result_cell_image_hor_guideline, resources.getDimensionPixelSize(dimen.product_cell_image_expanded_height))

                clear(R.id.search_result_cell_benefit, ConstraintSet.BOTTOM)
                connect(R.id.search_result_cell_benefit, ConstraintSet.TOP, R.id.search_result_cell_image,
                        ConstraintSet.BOTTOM, resources.getDimensionPixelSize(dimen.value_16dp))
                connect(R.id.search_result_cell_benefit, ConstraintSet.START, ConstraintSet.PARENT_ID,
                        ConstraintSet.START, resources.getDimensionPixelSize(dimen.value_8dp))
            }
            false -> ConstraintSet().apply {
                clone(this@ProductCellLayout)

                setGuidelineBegin(R.id.search_result_cell_image_ver_guideline, resources.getDimensionPixelSize(R.dimen.product_cell_image_normal_width))
                setGuidelineBegin(R.id.search_result_cell_image_hor_guideline, resources.getDimensionPixelSize(R.dimen.product_cell_image_normal_height))

                clear(R.id.search_result_cell_benefit, ConstraintSet.TOP)
                connect(R.id.search_result_cell_benefit, ConstraintSet.START, R.id.search_result_cell_conditioning, ConstraintSet.START, 0)

                if (hasImportantPicto) {
                    clear(R.id.search_result_cell_benefit, ConstraintSet.BOTTOM)
                    connect(R.id.search_result_cell_benefit, ConstraintSet.TOP, R.id.search_result_cell_important_picto,
                            ConstraintSet.BOTTOM, resources.getDimensionPixelSize(dimen.value_8dp))
                    setMargin(R.id.search_result_cell_benefit, ConstraintSet.TOP, resources.getDimensionPixelSize(dimen.value_8dp))
                } else {
                    setMargin(R.id.search_result_cell_benefit, ConstraintSet.TOP, 0)
                    connect(R.id.search_result_cell_benefit, ConstraintSet.BOTTOM, R.id.search_result_cell_image_hor_guideline, ConstraintSet.BOTTOM)

                }

            }
        }
    }

    private fun setProductAvailable(model: Model, isAvailable: Boolean) {
        if (isAvailable) {
            unavailableProductTextView.visibility = View.GONE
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
            this@ProductCellLayout.isEnabled = false
            descriptionTextView.setTextColor(context.getColorCompat(R.color.text_light))
            conditioningTextView.setTextColor(context.getColorCompat(R.color.text_light))
            volumeTextView.setTextColor(context.getColorCompat(R.color.text_light))
            val drawable = volumeTextView.background as GradientDrawable
            drawable.setStroke(1, context.getColorCompat(R.color.text_light))
            shoppingCartView.isEnabled = false
            quantityTextView.isEnabled = false
            this.setOnClickListener(null)
        }
    }

    private fun setPictogramsView(model: Model) {

        val pictogramsToShow = model.pictogramsToQuickView
        var i = 0
        if (pictogramsToShow.isNotEmpty()) {
            while (i <= pictogramsToShow.size - 1) {
                when (i) {
                    0 -> pictogramImage1View.apply {
                        setPictoView(this, pictogramsToShow[i])
                    }
                    1 -> pictogramImage2View.apply {
                        setPictoView(this, pictogramsToShow[i])
                    }
                    2 -> pictogramImage3View.apply {
                        setPictoView(this, pictogramsToShow[i])
                    }
                }
                i++
            }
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
    }

    data class Model(val product: Product,
                     val quantity: Int,
                     val quantityLabel: String,
                     val description: CharSequence,
                     val price: CharSequence,
                     val priceOrigin: CharSequence?,
                     val pricePerUnit: CharSequence,
                     val benefit: UiBenefit?,
                     val benefitDescription: String?,
                     val importantPictoViewModel: ImportantPictoViewModel?,
                     val pictogramsToQuickView: List<Product.Pictogram>,
                     val productOrigin: String?) {

        override fun equals(other: Any?): Boolean {
            if (other == null || other !is Model) return false
            return other.product == product && other.quantity == quantity
        }

        override fun hashCode(): Int {
            return product.hashCode() + quantity.hashCode()
        }

    }
}

