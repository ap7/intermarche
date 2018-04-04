package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.support.constraint.ConstraintLayout
import android.support.constraint.ConstraintSet
import android.support.constraint.Guideline
import android.support.transition.TransitionManager
import android.util.AttributeSet
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Space
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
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

    private val descriptionTextView by bindView<TextView>(R.id.search_result_cell_description)
    private val conditioningTextView by bindView<TextView>(R.id.search_result_cell_conditioning)
    private val priceTextView by bindView<TextView>(R.id.search_result_cell_price)
    private val originPriceTextView by bindView<TextView>(R.id.search_result_cell_origin_price)
    private val volumePriceTextView by bindView<TextView>(R.id.search_result_cell_volume_price)
    private val imageView by bindView<ImageView>(R.id.search_result_cell_image)
    private val shoppingCartView by bindView<ImageButton>(R.id.search_result_cell_cart_button)
    private val upDownShoppingCartView by bindView<ImageView>(R.id.search_result_cell_up_down_button)
    private val quantityTextView by bindView<TextView>(R.id.search_result_cell_quantity)
    private val volumeTextView by bindView<TextView>(R.id.search_result_cell_volume)
    private val unavailableProductTextView by bindView<TextView>(R.id.search_result_cell_unavailable_product)
    private val moreDetailsCtaTextView by bindView<TextView>(R.id.search_result_cell_more_details_cta)
    private val closeQuickView by bindView<ImageView>(R.id.search_result_cell_quickview_close)
    private val imageVerGuideline by bindView<Guideline>(R.id.search_result_cell_image_ver_guideline)
    private val imageHorGuideline by bindView<Guideline>(R.id.search_result_cell_image_hor_guideline)
    private val benefitViewVerticalPositionSpace by bindView<Space>(R.id.space_quickview_promo_label)
    private val benefitView by bindView<BenefitView>(R.id.search_result_cell_benefit)
    private val benefitDescriptionView by bindView<TextView>(R.id.search_result_cell_benefit_description)

    private var listener: ProductClickListener? = null

    var quantity: Int by Delegates.observable(0) { _, old, new ->
        (tag as Model).apply {
            quantityTextView.text = quantityLabel
        }
        when {
            new > old && old == 0 -> {
                shoppingCartView.go()
                upDownShoppingCartView.show()
                quantityTextView.show()
            }
            new == 0 && old > new -> {
                shoppingCartView.show()
                upDownShoppingCartView.go()
                quantityTextView.go()
            }
        }
    }

    var isExpanded: Boolean by Delegates.observable(false) { _, _, new ->
        when (new) {
            true -> {
//                expand(context)
                expand2(context)
            }
            false -> {
//                collapse(context)
                collapse2(context)
            }
        }
    }

    private fun expand(context: Context) {
        closeQuickView.show()
        expandDescription()
        expandImage(context)
        expandBenefit()
    }

    private fun expand2(context: Context) {
        closeQuickView.show()
        val constraintSet1 = ConstraintSet()
        constraintSet1.clone(this)

        val constraintSetExpanded = ConstraintSet()
        constraintSetExpanded.apply {
            clone(this)
            setGuidelineBegin(R.id.search_result_cell_image_ver_guideline, context.resources.getDimension(R.dimen.product_cell_image_expanded_width).toInt())
            setGuidelineBegin(R.id.search_result_cell_image_hor_guideline, context.resources.getDimension(R.dimen.product_cell_image_expanded_height).toInt())
//            clear(R.id.search_result_cell_description, ConstraintSet.END)
            connect(R.id.search_result_cell_description, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)
            connect(R.id.search_result_cell_benefit, ConstraintSet.TOP, R.id.search_result_cell_image, ConstraintSet.BOTTOM, resources.getDimensionPixelSize(R.dimen.value_16dp))
            connect(R.id.search_result_cell_description, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, resources.getDimensionPixelSize(R.dimen.value_8dp))

        }
        descriptionTextView.maxLines = 3
        benefitViewVerticalPositionSpace.show()
        benefitDescriptionView.apply {
            if (text.isNullOrEmpty()) {
                go()
            } else {
                show()
            }
        }

        TransitionManager.beginDelayedTransition(this)
        constraintSetExpanded.applyTo(this)
    }

    private fun expandImage(context: Context) {


        (imageVerGuideline.layoutParams as LayoutParams).apply {
            guideBegin = context.resources.getDimension(R.dimen.product_cell_image_expanded_width).toInt()
            imageVerGuideline.layoutParams = this
        }

        (imageHorGuideline.layoutParams as LayoutParams).apply {
            guideBegin = context.resources.getDimension(R.dimen.product_cell_image_expanded_height).toInt()
            imageHorGuideline.layoutParams = this
        }
        (imageView.layoutParams as ConstraintLayout.LayoutParams).apply {
            bottomToTop = R.id.search_result_cell_image_hor_guideline
            endToStart = R.id.search_result_cell_image_ver_guideline
            bottomToBottom = LayoutParams.UNSET
            imageView.layoutParams = this
        }
    }

    private fun expandDescription() {
        descriptionTextView.maxLines = 3
        (descriptionTextView.layoutParams as LayoutParams).apply {
            endToStart = LayoutParams.UNSET
            endToEnd = LayoutParams.PARENT_ID
            descriptionTextView.layoutParams = this

        }
    }

    private fun expandBenefit() {
        benefitViewVerticalPositionSpace.show()
        benefitView.layoutParams = (benefitView.layoutParams as LayoutParams).apply {
            topToBottom = R.id.search_result_cell_image
            bottomToBottom = LayoutParams.UNSET
            startToStart = LayoutParams.PARENT_ID
            topMargin = resources.getDimensionPixelSize(R.dimen.value_16dp)
            leftMargin = resources.getDimensionPixelSize(R.dimen.value_8dp)
        }
        benefitDescriptionView.apply {
            if (text.isNullOrEmpty()) {
                go()
            } else {
                show()
            }
        }
    }

    private fun collapse(context: Context) {
        closeQuickView.go()
        collapseDescription()
        collapseImage(context)
        collapseBenefit()
    }

    private fun collapse2(context: Context) {
        closeQuickView.go()

        val constraintSet1 = ConstraintSet()
        constraintSet1.clone(this)

        val constraintSetCollapsed = ConstraintSet()
        constraintSetCollapsed.apply {
            clone(this)

//            clear(R.id.search_result_cell_description, ConstraintSet.END)
           /* connect(R.id.search_result_cell_description, ConstraintSet.END, R.id.search_result_cell_description_guideline, ConstraintSet.START)
            descriptionTextView.maxLines = 2

            clear(R.id.search_result_cell_benefit, ConstraintSet.END)
            setMargin(R.id.search_result_cell_benefit, ConstraintSet.TOP, 0)
            connect(R.id.search_result_cell_benefit, ConstraintSet.BOTTOM, R.id.search_result_cell_image_hor_guideline, ConstraintSet.BOTTOM)
            connect(R.id.search_result_cell_benefit, ConstraintSet.START, R.id.search_result_cell_description, ConstraintSet.START, 0)
*/
        }


        constraintSetCollapsed.setGuidelineBegin(R.id.search_result_cell_image_ver_guideline, context.resources.getDimension(R.dimen.product_cell_image_normal_width).toInt())
        constraintSetCollapsed.setGuidelineBegin(R.id.search_result_cell_image_hor_guideline, context.resources.getDimension(R.dimen.product_cell_image_normal_height).toInt())
        benefitViewVerticalPositionSpace.go()
        benefitDescriptionView.go()

        TransitionManager.beginDelayedTransition(this)
        constraintSetCollapsed.applyTo(this)
    }

    private fun collapseDescription() {
        descriptionTextView.maxLines = 2
        (descriptionTextView.layoutParams as LayoutParams).apply {
            endToStart = R.id.search_result_cell_description_guideline
            endToEnd = LayoutParams.UNSET
            descriptionTextView.layoutParams = this
        }
    }

    private fun collapseImage(context: Context) {
        (imageVerGuideline.layoutParams as LayoutParams).apply {
            guideBegin = context.resources.getDimension(R.dimen.product_cell_image_normal_width).toInt()
            imageVerGuideline.layoutParams = this
        }

        (imageHorGuideline.layoutParams as LayoutParams).apply {
            guideBegin = context.resources.getDimension(R.dimen.product_cell_image_normal_height).toInt()
            imageHorGuideline.layoutParams = this
        }
        /*(imageView.layoutParams as ConstraintLayout.LayoutParams).apply {
            bottomToBottom = LayoutParams.PARENT_ID
            bottomToTop = LayoutParams.UNSET
            endToStart = R.id.search_result_cell_image_ver_guideline
            imageView.layoutParams = this
        }*/
    }

    private fun collapseBenefit() {
        benefitViewVerticalPositionSpace.go()
        benefitView.layoutParams = (benefitView.layoutParams as LayoutParams).apply {
            topToBottom = LayoutParams.UNSET
            bottomToBottom = R.id.search_result_cell_image_hor_guideline
            startToStart = R.id.search_result_cell_description
            topMargin = 0
            leftMargin = 0
        }
        benefitDescriptionView.go()
    }

    fun bind(model: Model, isExpanded: Boolean) {
        model.apply {
            tag = this
            descriptionTextView.text = description
            conditioningTextView.text = product.conditioning
            priceTextView.text = price
            volumePriceTextView.text = pricePerUnit
            product.toVolumeLabel()?.let {
                volumeTextView.apply {
                    text = it
                    show()
                }
            } ?: volumeTextView.hide()

            if (priceOrigin != null) {
                originPriceTextView.paintFlags = originPriceTextView.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                originPriceTextView.text = priceOrigin
                originPriceTextView.show()
            } else {
                originPriceTextView.go()
            }
            priceTextView.setTextColor(context.getColorCompat(if (benefit == null) R.color.text_black else R.color.intermarche_basket_red))
            this@ProductCellLayout.isExpanded = isExpanded
            this@ProductCellLayout.quantity = quantity
            val isProductAvailable = product.isAvailable
            setProductAvailable(this, isProductAvailable)
            imageView.apply { product.imageUrl.let { if (isProductAvailable) loadUrl(it) else loadUrl(it, ImageOption.disabled()) } }
            closeQuickView.setOnClickListener {
                listener?.onQuickViewClose(this)
            }

            setOnClickListener {
                if (!this@ProductCellLayout.isExpanded) {
                    listener?.onQuickViewOpen(this)
                } else {
                    //TODO Open product details
                }
            }
            benefitView.apply {
                if (benefit == null) {
                    hide()
                } else {
                    bindBenefit(benefit)
                    show()
                }
            }
            benefitDescriptionView.apply {
                text = benefitDescription
                if (benefitDescription == null || !isExpanded) {
                    go()
                } else {
                    show()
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

    fun setOnProductClickListener(l: ProductClickListener) {
        listener = l
    }

    interface ProductClickListener {
        fun onQuickViewOpen(model: Model)
        fun onQuickViewClose(model: Model)
        fun onShoppingCartClick(view: ProductCellLayout, model: Model)
        fun onShoppingCartQuantityClick(view: ProductCellLayout, model: Model)
    }

    data class Model(val product: Product,
                     val quantity: Int,
                     val quantityLabel: String,
                     val description: CharSequence,
                     val price: CharSequence,
                     val priceOrigin: CharSequence?,
                     val pricePerUnit: CharSequence,
                     val benefit: UiBenefit?,
                     val benefitDescription: String?) {

        override fun equals(other: Any?): Boolean {
            if (other == null || other !is Model) return false
            return other.product == product && other.quantity == quantity
        }

        override fun hashCode(): Int {
            return product.hashCode() + quantity.hashCode()
        }

    }
}