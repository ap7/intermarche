package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.DiffUtil.DiffResult
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.intermarche.moninter.R
import com.intermarche.moninter.data.advertisement.AdClickAction
import com.intermarche.moninter.data.advertisement.Banner
import com.intermarche.moninter.data.advertisement.OnAdClickListener
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.utils.inflate

class ProductListAdapter(private val context: Context,
                         onItemClickListener: OnItemClickListener,
                         private val isProductReplace: Boolean,
                         private val isUserConnected: Boolean) : RecyclerView.Adapter<ViewHolder>() {

    private var itemClickListener: OnItemClickListener = onItemClickListener

    private enum class ViewType {
        EXPANDED, COLLAPSED, LUCKY_CART
    }

    private var models: List<ProductCellLayout.Model> = listOf()
    private val viewsExpanded = mutableSetOf<String>()

    var luckyCartBanner: Banner? = null
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    var luckyCartClick: OnAdClickListener? = null

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (holder is ProductCellViewHolder) {
            holder.view.apply {
                bind(getItem(position), holder.isExpanded, isProductReplace, isUserConnected = isUserConnected)
                setOnProductClickListener(object : ProductCellLayout.ProductClickListener {

                    override fun onQuickViewClose(model: ProductCellLayout.Model) {
                        viewsExpanded.remove(model.product.idProduit)
                        notifyItemChanged(holder.adapterPosition)
                        itemClickListener.onQuickViewClose(holder.adapterPosition)
                    }

                    override fun onQuickViewOpen(model: ProductCellLayout.Model) {
                        viewsExpanded.add(model.product.idProduit)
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
                        itemClickListener.onShowDetails(product, holder.view, position)
                    }

                    override fun onAddToShoppingListClick(product: Product) {
                        itemClickListener.onAddToShoppingListClick(product)
                    }
                })
            }
        } else {
            holder.setIsRecyclable(false)
        }
    }

    fun getItems() = models.toList()

    override fun getItemCount(): Int {
        if (luckyCartBanner != null) {
            return models.size + if (models.size > 1) 1 else 0 + models.size / 30
        }
        return models.size
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        if (viewType == ViewType.LUCKY_CART.ordinal) {
            luckyCartBanner?.let {
                return LuckyCartViewHolder(it.getView(context, luckyCartClick))
            }

        }

        return ProductCellViewHolder(context.inflate(R.layout.product_list_item, parent) as ProductCellLayout,
                                     viewType == ViewType.EXPANDED.ordinal)

    }

    override fun getItemViewType(position: Int): Int {
        return if (luckyCartBanner != null && (position == 2 || (position > 0 && position % 30 == 0))) {
            ViewType.LUCKY_CART.ordinal
        } else if (viewsExpanded.contains(getItem(position).product.idProduit))
            ViewType.EXPANDED.ordinal
        else
            ViewType.COLLAPSED.ordinal
    }

    private fun getItem(position: Int): ProductCellLayout.Model {
        return if (position > 2 && luckyCartBanner != null) {
            models[position - 1 - position / 30]
        } else {
            models[position]
        }

    }

    fun updateData(models: List<ProductCellLayout.Model>, diff: DiffResult? = null) {
        this.models = models.toList()
        diff?.dispatchUpdatesTo(this) ?: notifyDataSetChanged()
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
        fun onShowDetails(product: Product, view: ProductCellLayout, position: Int)
        fun onAddToShoppingListClick(product: Product)
    }


    /* ***************** */
    /*     ViewHolder    */
    /* ***************** */

    class ProductCellViewHolder(val view: ProductCellLayout, var isExpanded: Boolean) : ViewHolder(view)

    class LuckyCartViewHolder(val view: View) : ViewHolder(view)


    /* ***************** */
    /*      DiffUtil      */
    /* ***************** */

    class DiffUtilCallback(private val oldItems: List<ProductCellLayout.Model>,
                           private val newItems: List<ProductCellLayout.Model>) : DiffUtil.Callback() {

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldItems[oldItemPosition].product.idProduit == newItems[newItemPosition].product.idProduit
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
