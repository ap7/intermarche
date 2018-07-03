package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import android.support.v7.util.DiffUtil
import android.support.v7.util.DiffUtil.DiffResult
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.RecyclerView.ViewHolder
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.utils.inflate

class ProductListAdapter(private val context: Context,
                         private val onItemClickListener: OnItemClickListener,
                         private val isReplacementMode: Boolean) : RecyclerView.Adapter<ProductListAdapter.ProductCellViewHolder>() {

    private var itemClickListener: OnItemClickListener = onItemClickListener

    private enum class ViewType {
        EXPANDED, COLLAPSED
    }

    private var models: List<ProductCellLayout.Model> = listOf()
    private val viewsExpanded = mutableSetOf<String>()

    override fun onBindViewHolder(holder: ProductCellViewHolder, position: Int) {
        holder.view.apply {
            bind(getItem(position), holder.isExpanded)
            setOnProductClickListener(object : ProductCellLayout.ProductClickListener {
                override fun onQuickViewClose(model: ProductCellLayout.Model) {
                    viewsExpanded.remove(model.product.ean13)
                    notifyItemChanged(holder.adapterPosition)
                    itemClickListener.onQuickViewClose(holder.adapterPosition)
                }

                override fun onQuickViewOpen(model: ProductCellLayout.Model) {
                    viewsExpanded.add(model.product.ean13)
                    notifyItemChanged(holder.adapterPosition)
                    itemClickListener.onQuickViewOpen(holder.adapterPosition, model.product)
                }

                override fun onShoppingCartQuantityClick(view: ProductCellLayout, model: ProductCellLayout.Model) {
                    itemClickListener.onShoppingCartQuantityClick(model)
                }

                override fun onShoppingCartClick(view: ProductCellLayout, model: ProductCellLayout.Model) {
                    itemClickListener.onShoppingCartClick(model)
                }

                override fun onShowDetails(product: Product) {
                    itemClickListener.onShowDetails(product, holder.view)
                }
            })
        }
    }

    fun getItems() = models.toList()

    override fun getItemCount(): Int = models.size

    override fun onCreateViewHolder(parent: ViewGroup?, viewType: Int): ProductCellViewHolder {
        return ProductCellViewHolder(context.inflate(if (isReplacementMode) R.layout.product_list_item else R.layout.product_list_item, parent) as ProductCellLayout,
                                     viewType == ViewType.EXPANDED.ordinal)
    }

    override fun getItemViewType(position: Int): Int {
        return if (viewsExpanded.contains(getItem(position).product.ean13))
            ViewType.EXPANDED.ordinal
        else
            ViewType.COLLAPSED.ordinal
    }

    private fun getItem(position: Int): ProductCellLayout.Model = models[position]

    fun updateData(models: List<ProductCellLayout.Model>, diff: DiffResult? = null) {
        this.models = models.toList()
        diff?.apply { dispatchUpdatesTo(this@ProductListAdapter) } ?: notifyDataSetChanged()
    }

    fun clear() {
        updateData(listOf())
    }


    /* ******************** */
    /*  OnItemClickListener */
    /* ******************** */

    interface OnItemClickListener {
        fun onShoppingCartClick(model: ProductCellLayout.Model)
        fun onShoppingCartQuantityClick(model: ProductCellLayout.Model)
        fun onQuickViewOpen(position: Int, product: Product)
        fun onQuickViewClose(position: Int)
        fun onShowDetails(product: Product, view: ProductCellLayout)
    }


    /* ***************** */
    /*     ViewHolder    */
    /* ***************** */

    class ProductCellViewHolder(val view: ProductCellLayout, var isExpanded: Boolean) : ViewHolder(view)


    /* ***************** */
    /*      DiffUtil      */
    /* ***************** */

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
