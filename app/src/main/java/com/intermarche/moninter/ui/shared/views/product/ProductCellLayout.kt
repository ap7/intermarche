package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.support.constraint.ConstraintLayout
import android.support.constraint.ConstraintSet
import android.support.constraint.Group
import android.support.transition.TransitionManager
import android.util.AttributeSet
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.dimen
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.ui.shared.viewmodel.CollectorViewModel
import com.intermarche.moninter.ui.shared.views.ImageOption
import com.intermarche.moninter.ui.shared.views.benefit.BenefitView
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.loadUrl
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
    val unavailableProductTextView by bindView<TextView>(R.id.search_result_cell_unavailable_product)
    val closeQuickView by bindView<ImageView>(R.id.search_result_cell_quickview_close)
    val benefitView by bindView<BenefitView>(R.id.search_result_cell_benefit)
    val benefitDescriptionView by bindView<TextView>(R.id.search_result_cell_benefit_description)
    val pictogramsGroupView by bindView<Group>(R.id.search_result_cell_picto_group)
    val pictogramImage1View by bindView<ImageView>(R.id.search_result_cell_picto1)
    val pictogramImage2View by bindView<ImageView>(R.id.search_result_cell_picto2)
    val pictogramImage3View by bindView<ImageView>(R.id.search_result_cell_picto3)
    val collectorContainer by bindView<LinearLayout>(R.id.search_result_cell_collector)
    val collectorIcon by bindView<ImageView>(R.id.product_collector_icon)
    val collectorPointNbr by bindView<TextView>(R.id.product_collector_point)
    val collectorLabel by bindView<TextView>(R.id.product_collector_label)


    private var listener: ProductClickListener? = null

    var quantity: Int by Delegates.observable(0) { _, old, new ->
        (tag as Model).apply {
            quantityTextView.text = quantityLabel
        }
        when {
            new > old && old == 0 -> {
                shoppingCartView.go()
                quantityTextView.show()
            }
            new == 0 && old > new -> {
                shoppingCartView.show()
                quantityTextView.go()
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
            } ?: volumeTextView.hide()
            volumeTextView.transitionName = transitionName(model, R.string.shared_elt_volume)

            originPriceTextView.apply {
                priceOrigin?.let {
                    text = it
                    show()
                } ?: go()
            }
            originPriceTextView.transitionName = transitionName(model, R.string.shared_elt_origin_price)

            priceTextView.setTextColor(context.getColorCompat(if (benefit == null) R.color.text_black else R.color.intermarche_basket_red))
            this@ProductCellLayout.isExpanded = isExpanded
            this@ProductCellLayout.quantity = quantity
            val isProductAvailable = product.isAvailable
            setProductAvailable(this, isProductAvailable)
            imageView.apply {
                product.imageUrl.let {
                    if (isProductAvailable)
                        loadUrl(it, ImageOption.placeholder(R.drawable.bg_product_placeholder), ImageOption.error(R.drawable.ic_product_no_visual))
                    else
                        loadUrl(it, ImageOption.disabled(), ImageOption.placeholder(R.drawable.bg_product_placeholder), ImageOption.error(R.drawable.ic_product_no_visual))
                }
                transitionName = transitionName(model, R.string.shared_elt_product_image)
            }
            closeQuickView.setOnClickListener {
                listener?.onQuickViewClose(this)
            }

            setOnClickListener {
                if (!this@ProductCellLayout.isExpanded) {
                    listener?.onQuickViewOpen(this)
                } else {
                    listener?.onShowDetails(this.product)
                }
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
            setCollector(model)
        }
    }

    private fun setCollector(model: ProductCellLayout.Model) {
        model.apply {
            collectorViewModel?.let {
                if (it.isCollector) {
                    collectorContainer.apply {
                        transitionName = transitionName(model, R.string.shared_elt_collector)
                        show()
                    }
                    collectorPointNbr.text = "${resources.getString(R.string.search_product_collector_count, it.pointNumber[0])}"
                    collectorLabel.text = it.label
                    collectorIcon.apply {
                        collectorViewModel.imageUrl.let { url -> loadUrl(url) }
                    }
                } else collectorContainer.apply { go() }

            } ?: collectorContainer.apply { go() }

        }

    }

    private fun transitionName(model: Model, resId: Int) = "${this.resources.getString(resId)}_${model.product.ean13}"

    private fun collapse() {
        closeQuickView.go()
        benefitDescriptionView.go()
        descriptionTextView.maxLines = 2
        pictogramsGroupView.go()
        TransitionManager.beginDelayedTransition(this)
        updateConstraintSet(isExpanded = false).applyTo(this)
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
        updateConstraintSet(isExpanded = true).applyTo(this)
    }

    private fun updateConstraintSet(isExpanded: Boolean): ConstraintSet {
        return when (isExpanded) {
            true -> ConstraintSet().apply {
                clone(this@ProductCellLayout)
                setGuidelineBegin(R.id.search_result_cell_image_ver_guideline, resources.getDimensionPixelSize(dimen.product_cell_image_expanded_width))
                setGuidelineBegin(R.id.search_result_cell_image_hor_guideline, resources.getDimensionPixelSize(dimen.product_cell_image_expanded_height))

                connect(R.id.search_result_cell_description, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)

                clear(R.id.search_result_cell_benefit, ConstraintSet.BOTTOM)
                connect(R.id.search_result_cell_benefit, ConstraintSet.TOP, R.id.search_result_cell_image, ConstraintSet.BOTTOM, resources.getDimensionPixelSize(dimen.value_16dp))
                connect(R.id.search_result_cell_benefit, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, resources.getDimensionPixelSize(dimen.value_8dp))
            }
            false -> ConstraintSet().apply {
                clone(this@ProductCellLayout)

                setGuidelineBegin(R.id.search_result_cell_image_ver_guideline, resources.getDimensionPixelSize(R.dimen.product_cell_image_normal_width))
                setGuidelineBegin(R.id.search_result_cell_image_hor_guideline, resources.getDimensionPixelSize(R.dimen.product_cell_image_normal_height))

                clear(R.id.search_result_cell_description, ConstraintSet.END)
                connect(R.id.search_result_cell_description, ConstraintSet.END, R.id.search_result_cell_description_guideline, ConstraintSet.START)

                clear(R.id.search_result_cell_benefit, ConstraintSet.END)
                setMargin(R.id.search_result_cell_benefit, ConstraintSet.TOP, 0)
                connect(R.id.search_result_cell_benefit, ConstraintSet.BOTTOM, R.id.search_result_cell_image_hor_guideline, ConstraintSet.BOTTOM)
                connect(R.id.search_result_cell_benefit, ConstraintSet.START, R.id.search_result_cell_conditioning, ConstraintSet.START, 0)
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
            shoppingCartView.setOnClickListener { listener?.onShoppingCartClick(this, model) }
            quantityTextView.setOnClickListener { listener?.onShoppingCartQuantityClick(this, model) }
        } else {
            unavailableProductTextView.visibility = VISIBLE
            this@ProductCellLayout.isEnabled = false
            descriptionTextView.setTextColor(context.getColorCompat(R.color.text_light))
            conditioningTextView.setTextColor(context.getColorCompat(R.color.text_light))
            volumeTextView.setTextColor(context.getColorCompat(R.color.text_light))
            val drawable = volumeTextView.background as GradientDrawable
            drawable.setStroke(1, context.getColorCompat(R.color.text_light))
            shoppingCartView.setOnClickListener(null)
            quantityTextView.setOnClickListener(null)
            unavailableProductTextView.text = context.getString(R.string.search_product_unavailable)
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
        imageView.contentDescription = pictogram.tooltip
        pictogram.imageUrl.let { imageView.loadUrl(it) }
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
                     val collectorViewModel: CollectorViewModel?,
                     val pictogramsToQuickView: List<Product.Pictogram>) {

        override fun equals(other: Any?): Boolean {
            if (other == null || other !is Model) return false
            return other.product == product && other.quantity == quantity
        }

        override fun hashCode(): Int {
            return product.hashCode() + quantity.hashCode()
        }

    }
}

