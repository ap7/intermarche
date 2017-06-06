package com.intermarche.moninter.ui.search

import android.content.Context
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.RecyclerView.ViewHolder
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.search.ProductCellLayout.ShoppingCartClickListener
import com.intermarche.moninter.ui.search.SearchAdapter.ProductCellViewHolder
import com.intermarche.moninter.utils.inflate

class SearchAdapter(private val context: Context) : RecyclerView.Adapter<ProductCellViewHolder>() {

    var shoppingCartItemClickListener: ShoppingCartClickListener? = null

    private val models = arrayListOf<ProductCellLayout.Model>()

    override fun onBindViewHolder(holder: ProductCellViewHolder, position: Int) {
        holder.apply {
            bindProduct(getItem(position))
            shoppingCartItemClickListener?.let { setOnShoppingCartClickListener(it) }
        }
    }

    override fun getItemCount(): Int = models.size

    override fun onCreateViewHolder(parent: ViewGroup?, viewType: Int): ProductCellViewHolder {
        return ProductCellViewHolder(context.inflate(R.layout.search_result_cell_content, parent) as ProductCellLayout)
    }

    fun getItem(position: Int): ProductCellLayout.Model = models[position]

    fun setData(models: List<ProductCellLayout.Model>) {
        this.models.apply {
            clear()
            addAll(models)
        }
        notifyDataSetChanged()
    }

    class ProductCellViewHolder(private val view: ProductCellLayout) : ViewHolder(view) {
        fun bindProduct(model: ProductCellLayout.Model) {
            view.bind(model)
        }

        fun setOnShoppingCartClickListener(listener: ShoppingCartClickListener) {
            view.setOnShoppingCartClickListener(listener)
        }
    }
}