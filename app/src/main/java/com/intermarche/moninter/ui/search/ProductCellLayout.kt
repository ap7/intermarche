package com.intermarche.moninter.ui.search

import android.content.Context
import android.graphics.Typeface
import android.support.constraint.ConstraintLayout
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import android.util.AttributeSet
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.intermarche.moninter.R
import com.intermarche.moninter.data.Product
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.bindView
import org.parceler.Parcel
import org.parceler.ParcelConstructor
import java.util.Currency
import java.util.Locale
import kotlin.properties.Delegates

class ProductCellLayout(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val descriptionTextView by bindView<TextView>(R.id.search_result_cell_description)
    private val conditioningTextView by bindView<TextView>(R.id.search_result_cell_conditioning)
    private val priceTextView by bindView<TextView>(R.id.search_result_cell_price)
    private val volumePriceTextView by bindView<TextView>(R.id.search_result_cell_volume_price)
    private val imageView by bindView<ImageView>(R.id.search_result_cell_image)
    private val shoppingCartView by bindView<ImageButton>(R.id.search_result_cell_cart_button)
    private val addToShoppingCartView by bindView<ImageButton>(R.id.search_result_cell_inc_button)
    private val removeFromShoppingCartView by bindView<ImageButton>(R.id.search_result_cell_dec_button)
    private val quantityTextView by bindView<TextView>(R.id.search_result_cell_quantity)

    private var listener: ShoppingCartClickListener? = null

    var quantity: Int by Delegates.observable(0) { _, old, new ->
        quantityTextView.text = "$new"
        when {
            new > old && old == 0 -> {
                shoppingCartView.visibility = GONE
                addToShoppingCartView.visibility = VISIBLE
                removeFromShoppingCartView.visibility = VISIBLE
                quantityTextView.visibility = VISIBLE
            }
            new == 0 && old > new -> {
                shoppingCartView.visibility = VISIBLE
                addToShoppingCartView.visibility = GONE
                removeFromShoppingCartView.visibility = GONE
                quantityTextView.visibility = GONE
            }
        }
    }

    fun bind(model: Model) {
        val product = model.product
        descriptionTextView.text = SpannableStringBuilder(if (product.brand != null) "${product.brand} ${product.label}" else product.label).apply {
            setSpan(StyleSpan(Typeface.BOLD), 0, product.brand?.length ?: product.label.length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
        }
        conditioningTextView.text = product.conditioning
        priceTextView.text = PriceFormatter.format(Locale.getDefault(), model.currency, product.price)
        volumePriceTextView.text = "${PriceFormatter.format(Locale.getDefault(), model.currency, product.measureUnit.price)}/${product.measureUnit.label}"
        quantity = model.quantity
        Glide.with(this).load(product.imageUrl).into(imageView)

        shoppingCartView.setOnClickListener { listener?.onAddToShoppingCartClick(this, model) }
        addToShoppingCartView.setOnClickListener { listener?.onAddToShoppingCartClick(this, model) }
        removeFromShoppingCartView.setOnClickListener { listener?.onRemoveFromShoppingCartClick(this, model) }
    }

    fun setOnShoppingCartClickListener(l: ShoppingCartClickListener) {
        listener = l
    }

    interface ShoppingCartClickListener {
        fun onAddToShoppingCartClick(view: ProductCellLayout, model: ProductCellLayout.Model)
        fun onRemoveFromShoppingCartClick(view: ProductCellLayout, model: ProductCellLayout.Model)
    }


    @Parcel(Parcel.Serialization.BEAN)
    data class Model @ParcelConstructor constructor(val product: Product,
                                                    val quantity: Int,
                                                    val currency: Currency)
}