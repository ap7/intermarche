package com.intermarche.moninter.ui.search

import android.content.Context
import android.support.constraint.ConstraintLayout
import android.util.AttributeSet
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.bindView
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

    private var productQuantity: Int by Delegates.observable(0) { _, old, new ->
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

    fun bind(result: SearchViewModel.Result) {
        descriptionTextView.text = result.description
        conditioningTextView.text = result.conditioning
        priceTextView.text = result.formattedPrice
        volumePriceTextView.text = result.formattedWeightVolumePrice
        Glide.with(this).load(result.imageUrl).into(imageView)

        shoppingCartView.setOnClickListener { productQuantity++ }
        addToShoppingCartView.setOnClickListener { productQuantity++ }
        removeFromShoppingCartView.setOnClickListener { productQuantity-- }
    }
}