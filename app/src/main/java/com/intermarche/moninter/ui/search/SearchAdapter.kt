package com.intermarche.moninter.ui.search

import android.content.Context
import android.support.v7.util.DiffUtil
import android.support.v7.util.DiffUtil.DiffResult
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.RecyclerView.ViewHolder
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.search.ProductCellLayout.Model
import com.intermarche.moninter.ui.search.ProductCellLayout.ProductClickListener
import com.intermarche.moninter.ui.search.SearchAdapter.ProductCellViewHolder
import com.intermarche.moninter.utils.inflate

class SearchAdapter(private val context: Context) : RecyclerView.Adapter<ProductCellViewHolder>() {

    private var itemClickListener: OnItemClickListener? = null

    private enum class ViewType {
        EXPANDED, COLLAPSED
    }

    private var models: List<ProductCellLayout.Model> = listOf()
    private val viewsExpanded = mutableSetOf<String>()

    override fun onBindViewHolder(holder: ProductCellViewHolder, position: Int) {
        holder.view.apply {
            bind(getItem(position), holder.isExpanded)
            setOnProductClickListener(object : ProductClickListener {
                override fun onQuickViewClose(model: Model) {
                    viewsExpanded.remove(model.product.ean13)
                    notifyItemChanged(holder.adapterPosition)
                    itemClickListener?.onQuickViewClose(holder.adapterPosition)
                }

                override fun onQuickViewOpen(model: Model) {
                    viewsExpanded.add(model.product.ean13)
                    notifyItemChanged(holder.adapterPosition)
                    itemClickListener?.onQuickViewOpen(holder.adapterPosition)
                }

                override fun onShoppingCartQuantityClick(view: ProductCellLayout, model: ProductCellLayout.Model) {
                    itemClickListener?.onShoppingCartQuantityClick(view, holder.adapterPosition, model)
                }

                override fun onShoppingCartClick(view: ProductCellLayout, model: ProductCellLayout.Model) {
                    itemClickListener?.onShoppingCartClick(view, holder.adapterPosition, model)
                }
            })
        }
    }

    fun getItems() = models.toList()

    override fun getItemCount(): Int = models.size

    override fun onCreateViewHolder(parent: ViewGroup?, viewType: Int): ProductCellViewHolder {
        return ProductCellViewHolder(context.inflate(R.layout.search_result_cell_content, parent) as ProductCellLayout,
                                     viewType == ViewType.EXPANDED.ordinal)
    }

    override fun getItemViewType(position: Int): Int {
        return if (viewsExpanded.contains(getItem(position).product.ean13))
            ViewType.EXPANDED.ordinal
        else
            ViewType.COLLAPSED.ordinal
    }

    private fun getItem(position: Int): ProductCellLayout.Model = models[position]

    fun updateData(models: List<Model>, diff: DiffResult? = null) {
        this.models = models.toList()
        diff?.apply { dispatchUpdatesTo(this@SearchAdapter) } ?: notifyDataSetChanged()
    }

    fun clear() {
        updateData(listOf())
    }

    fun setOnItemClickListener(l: OnItemClickListener) {
        itemClickListener = l
    }

    interface OnItemClickListener {
        fun onShoppingCartClick(view: ProductCellLayout, position: Int, model: ProductCellLayout.Model)
        fun onShoppingCartQuantityClick(view: ProductCellLayout, position: Int, model: ProductCellLayout.Model)
        fun onQuickViewOpen(position: Int)
        fun onQuickViewClose(position: Int)
    }

    class ProductCellViewHolder(val view: ProductCellLayout, var isExpanded: Boolean) : ViewHolder(view)

    class DiffUtilCallback(private val oldItems: List<ProductCellLayout.Model>,
                           private val newItems: List<ProductCellLayout.Model>) : DiffUtil.Callback() {

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldItems[oldItemPosition].product.ean13 == newItems[newItemPosition].product.ean13
        }

        override fun getOldListSize() = oldItems.size

        override fun getNewListSize() = newItems.size

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldItems[oldItemPosition].quantity == newItems[newItemPosition].quantity
        }

        override fun getChangePayload(oldItemPosition: Int, newItemPosition: Int): Any? {
            return newItems[newItemPosition]
        }
    }

}
