package com.intermarche.moninter.ui.shared.dialog

import android.content.Context
import android.graphics.Typeface
import android.os.Parcelable
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.RecyclerView.ViewHolder
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.R.string
import com.intermarche.moninter.ui.shared.dialog.QuantityContent.Item
import com.intermarche.moninter.utils.FontProvider
import com.intermarche.moninter.utils.FontProvider.FontType
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.inflate
import org.parceler.Parcels

class QuantityRecyclerViewAdapter(private val context: Context, private val itemSelected: Int) : RecyclerView.Adapter<ViewHolder>() {

    interface OnQuantityPickerListener {
        fun onQuantityItemPicked(item: Item)
        fun onCancelClicked()
    }

    private var onQuantityPickerListener: OnQuantityPickerListener? = null
    private var items = arrayListOf<Item>()

    override fun onCreateViewHolder(parent: ViewGroup?, viewType: Int): ViewHolder {

        return CellViewHolder(context.inflate(R.layout.search_quantity_picker_cell, parent))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        (holder as CellViewHolder).apply {
            this.item = item

            if (item.units != -1) {
                unitView.apply {
                    setItem(item)

                    if (itemSelected != position) {
                        itemView.isSelected = false
                        setTextColor(context.getColorCompat(R.color.text_normal))
                        typeface = FontProvider.getFont(context, FontType.OPENSANS, Typeface.NORMAL) ?: typeface
                    } else {
                        itemView.isSelected = true
                        setTextColor(context.getColorCompat(R.color.intermarche_basket_red))
                        typeface = FontProvider.getFont(context, FontType.OPENSANS, Typeface.BOLD) ?: typeface
                    }
                }

                view.setOnClickListener {
                    onQuantityPickerListener?.onQuantityItemPicked(item)
                }
            } else {
                itemView.isEnabled = false
                unitView.apply {
                    text = items[position].label
                    typeface = FontProvider.getFont(context, FontType.OPENSANS, Typeface.BOLD) ?: typeface
                }
                view.setOnClickListener(null)
            }
        }
    }

    private fun TextView.setItem(item: Item) {
        if (item === Item.DeleteItem) {
            setText(string.delete)
            setCompoundDrawablesWithIntrinsicBounds(0, 0, drawable.ic_trash, 0)
        } else {
            text = item.label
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

    fun onSaveInstanceState(): Parcelable = Parcels.wrap(items)
    fun onRestoreInstanceState(state: Parcelable) = setData(Parcels.unwrap(state))

    class CellViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val unitView: TextView = view.findViewById<TextView>(R.id.search_quantity_picker_unit)
        var item: Item? = null
    }

}
