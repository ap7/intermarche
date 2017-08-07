package com.intermarche.moninter.ui.search

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.support.constraint.ConstraintLayout
import android.util.AttributeSet
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.intermarche.moninter.R
import com.intermarche.moninter.data.Product
import com.intermarche.moninter.data.Product.ProductType.PU
import com.intermarche.moninter.data.Product.ProductType.PUP
import com.intermarche.moninter.utils.CharSequenceParcelConverter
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

    private var listener: ShoppingCartClickListener? = null

    var quantity: Int by Delegates.observable(0) { _, old, new ->
        (tag as Model).apply {
            when (product.type) {
                PUP ->
                    quantityTextView.text = QuantityFormatter.formatQuantity(Locale.getDefault(),
                                                                             new,
                                                                             product.minQuantity,
                                                                             product.measureUnitCalculated.ratio,
                                                                             product.measureUnit.code)

                PU -> quantityTextView.text = "$new"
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

    fun init() {
        val intermarcheBold = Typeface.createFromAsset(this.context.assets, "fonts/intermarche/intermarche_bold.otf")
        val intermarcheRegular = Typeface.createFromAsset(this.context.assets, "fonts/intermarche/intermarche_regular.otf")
        val openSansRegular = Typeface.createFromAsset(this.context.assets, "fonts/open_sans/opensans_regular.ttf")
        val openSansBold = Typeface.createFromAsset(this.context.assets, "fonts/open_sans/opensans_bold.ttf")
        priceTextView.typeface = intermarcheBold
        volumePriceTextView.typeface = intermarcheRegular
        descriptionTextView.typeface = openSansRegular
        conditioningTextView.typeface = openSansRegular
        volumeTextView.typeface = intermarcheRegular
        quantityTextView.typeface = openSansBold
        originPriceTextView.typeface = intermarcheBold
        originPriceTextView.paintFlags = originPriceTextView.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
    }


    fun bind(model: Model) {
        init()
        model.apply {
            tag = this
            descriptionTextView.text = description
            conditioningTextView.text = product.conditioning
            priceTextView.text = price
            volumePriceTextView.text = unitMeasurePrice
            if (product.volume != null) {
                volumeTextView.text = "${product.volume}${product.measureUnit.code}"
            } else
                volumeTextView.visibility = GONE
            if (priceOrigin != null) {
                originPriceTextView.text = priceOrigin
                priceTextView.setTextColor(context.getColorCompat(R.color.intermarche_basket_red))
            } else {
                priceTextView.setTextColor(context.getColorCompat(R.color.text_black))
                originPriceTextView.visibility = GONE
            }
            this@ProductCellLayout.quantity = quantity
            Glide.with(this@ProductCellLayout).load(product.imageUrl).into(imageView)
        }

        shoppingCartView.setOnClickListener { listener?.onShoppingCartClick(this, model) }
        quantityTextView.setOnClickListener { listener?.onShoppingCartQuantityClick(this, model) }
    }

    fun setOnShoppingCartClickListener(l: ShoppingCartClickListener) {
        listener = l
    }

    interface ShoppingCartClickListener {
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