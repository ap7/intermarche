package com.intermarche.moninter.ui.search

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.support.constraint.ConstraintLayout
import android.support.constraint.Guideline
import android.util.AttributeSet
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Space
import android.widget.TextView
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.intermarche.moninter.R
import com.intermarche.moninter.data.Product
import com.intermarche.moninter.data.Product.ProductType
import com.intermarche.moninter.glide.GrayscaleTransformation
import com.intermarche.moninter.utils.CharSequenceParcelConverter
import com.intermarche.moninter.utils.FontProvider
import com.intermarche.moninter.utils.FontProvider.FontType
import com.intermarche.moninter.utils.QuantityFormatter
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import org.parceler.Parcel
import org.parceler.ParcelConstructor
import org.parceler.ParcelPropertyConverter
import java.util.Locale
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
    private val quickViewPromoLabel by bindView<Space>(R.id.space_quickview_promo_label)

    private var listener: ProductClickListener? = null

    var quantity: Int by Delegates.observable(0) { _, old, new ->
        (tag as Model).apply {
            when (product.type) {
                ProductType.PUP ->
                    quantityTextView.text = QuantityFormatter.formatQuantity(Locale.getDefault(),
                                                                             new,
                                                                             product.minQuantity,
                                                                             product.measureUnitCalculated.ratio,
                                                                             product.measureUnit.code)

                ProductType.PU -> quantityTextView.text = "$new"
            }
        }
        when {
            new > old && old == 0 -> {
                shoppingCartView.visibility = GONE
                upDownShoppingCartView.visibility = VISIBLE
                quantityTextView.visibility = VISIBLE
            }
            new == 0 && old > new -> {
                shoppingCartView.visibility = VISIBLE
                upDownShoppingCartView.visibility = GONE
                quantityTextView.visibility = GONE
            }
        }
    }

    private var isExpanded: Boolean by Delegates.observable(false) { _, _, new ->
        when (new) {
            true -> {
                quickViewPromoLabel.visibility = View.VISIBLE
                closeQuickView.visibility = View.VISIBLE
                moreDetailsCtaTextView.visibility = View.VISIBLE
                descriptionTextView.maxLines = 3
                (descriptionTextView.layoutParams as ConstraintLayout.LayoutParams).apply {
                    endToStart = ConstraintLayout.LayoutParams.UNSET
                    endToEnd = ConstraintLayout.LayoutParams.PARENT_ID

                }
                (imageVerGuideline.layoutParams as ConstraintLayout.LayoutParams).apply {
                    guideBegin = context.resources.getDimension(R.dimen.product_cell_image_expanded_width).toInt()
                    imageVerGuideline.layoutParams = this
                }

                (imageHorGuideline.layoutParams as ConstraintLayout.LayoutParams).apply {
                    guideBegin = context.resources.getDimension(R.dimen.product_cell_image_expanded_height).toInt()
                    imageHorGuideline.layoutParams = this
                }
            }
            false -> {
                quickViewPromoLabel.visibility = View.GONE
                closeQuickView.visibility = View.GONE
                moreDetailsCtaTextView.visibility = View.GONE
                descriptionTextView.maxLines = 2
                (descriptionTextView.layoutParams as ConstraintLayout.LayoutParams).apply {
                    endToStart = R.id.search_result_cell_description_guideline
                    endToEnd = ConstraintLayout.LayoutParams.UNSET

                }
                (imageVerGuideline.layoutParams as ConstraintLayout.LayoutParams).apply {
                    guideBegin = context.resources.getDimension(R.dimen.product_cell_image_normal_width).toInt()
                    imageVerGuideline.layoutParams = this
                }

                (imageHorGuideline.layoutParams as ConstraintLayout.LayoutParams).apply {
                    guideBegin = context.resources.getDimension(R.dimen.product_cell_image_normal_height).toInt()
                    imageHorGuideline.layoutParams = this
                }

            }
        }
    }

    fun init() {
        priceTextView.typeface = FontProvider.getFont(context, FontType.INTER, Typeface.BOLD)
        volumePriceTextView.typeface = FontProvider.getFont(context, FontType.INTER, Typeface.NORMAL)
        descriptionTextView.typeface = FontProvider.getFont(context, FontType.OPENSANS, Typeface.NORMAL)
        conditioningTextView.typeface = FontProvider.getFont(context, FontType.OPENSANS, Typeface.NORMAL)
        volumeTextView.typeface = FontProvider.getFont(context, FontType.INTER, Typeface.NORMAL)
        quantityTextView.typeface = FontProvider.getFont(context, FontType.OPENSANS, Typeface.BOLD)
        originPriceTextView.typeface = FontProvider.getFont(context, FontType.INTER, Typeface.BOLD)
        originPriceTextView.paintFlags = originPriceTextView.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
    }

    fun bind(model: Model, isExpanded: Boolean) {
        init()
        model.apply {
            tag = this
            descriptionTextView.text = description
            conditioningTextView.text = product.conditioning
            priceTextView.text = price
            volumePriceTextView.text = unitMeasurePrice
            if (product.volume != null) {
                volumeTextView.text = context.getString(R.string.search_product_volume, product.volume, product.measureUnit.code)
            } else
                volumeTextView.visibility = GONE
            if (priceOrigin != null) {
                originPriceTextView.text = priceOrigin
                priceTextView.setTextColor(context.getColorCompat(R.color.intermarche_basket_red))
            } else {
                priceTextView.setTextColor(context.getColorCompat(R.color.text_black))
                originPriceTextView.visibility = GONE
            }
            this@ProductCellLayout.isExpanded = isExpanded
            this@ProductCellLayout.quantity = quantity
            val isProductAvailable = product.stock > 0
            setProductAvailable(this, isProductAvailable)
            Glide.with(this@ProductCellLayout).load(product.imageUrl).apply {
                if (!isProductAvailable)
                    apply(RequestOptions().transform(GrayscaleTransformation(this@ProductCellLayout.context)))
            }.into(imageView)

            closeQuickView.setOnClickListener {
                listener?.onQuickViewCloseClick(this)
            }

            setOnClickListener {
                if (!this@ProductCellLayout.isExpanded) {
                    listener?.onProductFirstClick(this)
                } else {
                    //TODO Open product details
                }
            }

        }

    }

    private fun setProductAvailable(model: Model, isAvailable: Boolean) {
        if (isAvailable) {
            unavailableProductTextView.visibility = View.GONE
            this@ProductCellLayout.isEnabled = true
            descriptionTextView.setTextColor(context.getColorCompat(R.color.text_black))
            conditioningTextView.setTextColor(context.getColorCompat(R.color.intermarche_basket_grey))
            volumeTextView.setTextColor(Color.BLACK)
            val drawable = volumeTextView.background as GradientDrawable
            drawable.setStroke(1, Color.BLACK)
            shoppingCartView.setOnClickListener { listener?.onShoppingCartClick(this, model) }
            quantityTextView.setOnClickListener { listener?.onShoppingCartQuantityClick(this, model) }
        } else {
            unavailableProductTextView.visibility = VISIBLE
            this@ProductCellLayout.isEnabled = false
            descriptionTextView.setTextColor(context.getColorCompat(R.color.disabled_grey))
            conditioningTextView.setTextColor(context.getColorCompat(R.color.disabled_grey))
            volumeTextView.setTextColor(context.getColorCompat(R.color.disabled_grey))
            val drawable = volumeTextView.background as GradientDrawable
            drawable.setStroke(1, context.getColorCompat(R.color.disabled_grey))
            shoppingCartView.setOnClickListener(null)
            quantityTextView.setOnClickListener(null)
            unavailableProductTextView.text = if (model.product.countdownDiscount != null)
                context.getString(R.string.search_product_unavailable_flash)
            else
                context.getString(R.string.search_product_unavailable)
        }
    }

    fun setOnShoppingCartClickListener(l: ProductClickListener) {
        listener = l
    }

    interface ProductClickListener {
        fun onProductFirstClick(model: Model)
        fun onQuickViewCloseClick(model: Model)
        fun onShoppingCartClick(view: ProductCellLayout, model: ProductCellLayout.Model)
        fun onShoppingCartQuantityClick(view: ProductCellLayout, model: ProductCellLayout.Model)
    }


    @Parcel(Parcel.Serialization.BEAN)
    data class Model @ParcelConstructor constructor(val product: Product,
                                                    val quantity: Int,
                                                    @ParcelPropertyConverter(CharSequenceParcelConverter::class)
                                                    val description: CharSequence,
                                                    @ParcelPropertyConverter(CharSequenceParcelConverter::class)
                                                    val price: CharSequence,
                                                    @ParcelPropertyConverter(CharSequenceParcelConverter::class)
                                                    val priceOrigin: CharSequence?,
                                                    @ParcelPropertyConverter(CharSequenceParcelConverter::class)
                                                    val unitMeasurePrice: CharSequence)
}