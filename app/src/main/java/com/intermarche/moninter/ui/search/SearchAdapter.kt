package com.intermarche.moninter.ui.search

import android.content.Context
import android.os.Parcelable
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.RecyclerView.ViewHolder
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.search.ProductCellLayout.Model
import com.intermarche.moninter.ui.search.ProductCellLayout.ProductClickListener
import com.intermarche.moninter.ui.search.SearchAdapter.ProductCellViewHolder
import com.intermarche.moninter.utils.inflate
import org.parceler.Parcels

class SearchAdapter(private val context: Context) : RecyclerView.Adapter<ProductCellViewHolder>() {

    private var itemClickListener: OnItemClickListener? = null

    private enum class ViewType {
        EXPANDED, COLLAPSED
    }

    private val models = arrayListOf<ProductCellLayout.Model>()
    private val viewsExpanded = mutableSetOf<String>()
    override fun onBindViewHolder(holder: ProductCellViewHolder, position: Int) {
        holder.view.apply {
            bind(getItem(holder.adapterPosition), holder.isExpanded)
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

    override fun getItemCount(): Int = models.size

    override fun onCreateViewHolder(parent: ViewGroup?, viewType: Int): ProductCellViewHolder {
        return ProductCellViewHolder(context.inflate(R.layout.search_result_cell_content, parent) as ProductCellLayout,
                                     viewType == ViewType.EXPANDED.ordinal)
    }

    fun setItemAt(position: Int, item: ProductCellLayout.Model) {
        models[position] = item
    }

    override fun getItemViewType(position: Int): Int {
        return if (viewsExpanded.contains(getItem(position).product.ean13))
            ViewType.EXPANDED.ordinal
        else
            ViewType.COLLAPSED.ordinal
    }

    private fun getItem(position: Int): ProductCellLayout.Model = models[position]

    fun setData(models: List<ProductCellLayout.Model>) {
        this.models.apply {
            clear()
            addAll(models)
        }
        notifyDataSetChanged()
    }

    fun reset() = setData(listOf())

    fun onSaveInstanceState(): Parcelable = Parcels.wrap(models)
    fun onRestoreInstanceState(state: Parcelable) = setData(Parcels.unwrap(state))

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
}
