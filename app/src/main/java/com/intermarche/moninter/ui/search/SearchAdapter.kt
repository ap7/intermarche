package com.intermarche.moninter.ui.search

import android.content.Context
import android.os.Parcelable
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.RecyclerView.ViewHolder
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.search.ProductCellLayout.ShoppingCartClickListener
import com.intermarche.moninter.ui.search.SearchAdapter.ProductCellViewHolder
import com.intermarche.moninter.utils.inflate
import org.parceler.Parcels

class SearchAdapter(private val context: Context) : RecyclerView.Adapter<ProductCellViewHolder>() {

    private var shoppingCartItemClickListener: OnItemClickListener? = null

    private val models = arrayListOf<ProductCellLayout.Model>()

    override fun onBindViewHolder(holder: ProductCellViewHolder, position: Int) {
        holder.view.apply {
            bind(getItem(position))
            setOnShoppingCartClickListener(object : ShoppingCartClickListener {
                override fun onShoppingCartQuantityClick(view: ProductCellLayout, model: ProductCellLayout.Model) {
                    shoppingCartItemClickListener?.onShoppingCartQuantityClick(view, position, model)
                }

                override fun onShoppingCartClick(view: ProductCellLayout, model: ProductCellLayout.Model) {
                    shoppingCartItemClickListener?.onShoppingCartClick(view, position, model)
                }

                override fun onRemoveFromShoppingCartClick(view: ProductCellLayout, model: ProductCellLayout.Model) {
                    shoppingCartItemClickListener?.onRemoveFromShoppingCartClick(view, position, model)
                }

            })
        }
    }

    override fun getItemCount(): Int = models.size

    override fun onCreateViewHolder(parent: ViewGroup?, viewType: Int): ProductCellViewHolder {
        return ProductCellViewHolder(context.inflate(R.layout.search_result_cell_content, parent) as ProductCellLayout)
    }

    fun setItemAt(position: Int, item: ProductCellLayout.Model) {
        models[position] = item
    }

    fun getItem(position: Int): ProductCellLayout.Model = models[position]

    fun setData(models: List<ProductCellLayout.Model>) {
        this.models.apply {
            clear()
            addAll(models)
        }
        notifyDataSetChanged()
    }

    fun onSaveInstanceState(): Parcelable = Parcels.wrap(models)
    fun onRestoreInstanceState(state: Parcelable) = setData(Parcels.unwrap(state))

    fun setOnItemClickListener(l: OnItemClickListener) {
        shoppingCartItemClickListener = l
    }

    interface OnItemClickListener {
        fun onShoppingCartClick(view: ProductCellLayout, position: Int, model: ProductCellLayout.Model)
        fun onShoppingCartQuantityClick(view: ProductCellLayout, position: Int, model: ProductCellLayout.Model)
        fun onRemoveFromShoppingCartClick(view: ProductCellLayout, position: Int, model: ProductCellLayout.Model)
    }

    class ProductCellViewHolder(val view: ProductCellLayout) : ViewHolder(view)
}