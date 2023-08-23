package com.intermarche.moninter.ui.shared.dialog

import android.content.Context
import android.graphics.Typeface
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.intermarche.moninter.R
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.R.string
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser
import com.intermarche.moninter.ui.shared.dialog.QuantityContent.Item
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.FontProvider
import com.intermarche.moninter.utils.FontProvider.FontType
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.show

class QuantityRecyclerViewAdapter(
    private val context: Context,
    private val selectedQuantityIncrementCount: Int,
) : RecyclerView.Adapter<ViewHolder>() {

    interface OnQuantityPickerListener {
        fun onQuantityItemPicked(item: Item)
        fun onCancelClicked()
    }

    private var onQuantityPickerListener: OnQuantityPickerListener? = null
    private var items = arrayListOf<Item>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return if (CellProductRenderChooser.isProductCellRedesignEnabled) {
            CellViewHolder(context.inflate(R.layout.search_quantity_picker_cell_new, parent))
        } else {
            CellViewHolder(context.inflate(R.layout.search_quantity_picker_cell, parent))
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        (holder as CellViewHolder).apply {
            this.item = item

            if (item.units != -1) {
                unitView.apply {
                    setItem(item)

                    if (selectedQuantityIncrementCount != item.units) {
                        itemView.isSelected = false
                        setTextColor(context.getColorCompat(R.color.text_normal))
                        typeface = FontProvider.getFont(context, FontType.OPENSANS, Typeface.NORMAL)
                            ?: typeface
                    } else {
                        itemView.isSelected = true
                        setTextColor(context.getColorCompat(R.color.primary))
                        typeface = FontProvider.getFont(context, FontType.OPENSANS, Typeface.BOLD)
                            ?: typeface
                    }
                }
                discountView.apply {
                    if (item.benefit == null) {
                        hide()
                    } else {
                        wording = item.benefit.text
                        show()
                    }
                }
                view.setOnClickListener {
                    onQuantityPickerListener?.onQuantityItemPicked(item)
                }
            } else {
                itemView.isEnabled = false
                unitView.apply {
                    wording = items[position].label
                    typeface = FontProvider.getFont(context, FontType.OPENSANS, Typeface.BOLD)
                        ?: typeface
                }
                discountView.hide()
                view.setOnClickListener(null)
            }
        }
    }

    private fun TextView.setItem(item: Item) {
        if (item === Item.DeleteItem) {
            setText(string.delete)
            setCompoundDrawablesWithIntrinsicBounds(0, 0, drawable.ic_trash_query, 0)
        } else {
            wording = item.label
            setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
        }
    }

    override fun getItemCount() = items.size

    fun setOnQuantityPickListener(l: OnQuantityPickerListener) {
        onQuantityPickerListener = l
    }

    fun setData(models: List<Item>) {
        this.items.apply {
            clear()
            addAll(models)
        }
        notifyDataSetChanged()
    }

    fun onSaveInstanceState(): List<Item> = items
    fun onRestoreInstanceState(state: List<Item>) = setData(state)

    class CellViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val unitView: TextView = view.findViewById(R.id.search_quantity_picker_unit)
        val discountView: TextView = view.findViewById(R.id.search_quantity_picker_discount)

        var item: Item? = null
    }
}
