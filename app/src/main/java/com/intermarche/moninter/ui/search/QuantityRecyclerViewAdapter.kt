package com.intermarche.moninter.ui.search

import android.content.Context
import android.graphics.Typeface
import android.os.Parcelable
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.RecyclerView.ViewHolder
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.search.QuantityContent.Item
import com.intermarche.moninter.utils.inflate
import org.parceler.Parcels

class QuantityRecyclerViewAdapter(val context: Context) : RecyclerView.Adapter<ViewHolder>() {

    interface OnQuantityPickerListener {
        fun onQuantityItemPicked(item: Item)
        fun onCancelClicked()
    }

    private var onQuantityPickerListener: OnQuantityPickerListener? = null
    private var items = arrayListOf<Item>()

    val openSansRegular: Typeface? = Typeface.createFromAsset(context.assets, "fonts/open_sans/opensans_regular.ttf")
    val openSansBold: Typeface? = Typeface.createFromAsset(context.assets, "fonts/open_sans/opensans_bold.ttf")

    override fun onCreateViewHolder(parent: ViewGroup?, viewType: Int): ViewHolder {

        return CellViewHolder(context.inflate(R.layout.search_quantity_picker_cell, parent))

    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        when (holder) {
            is CellViewHolder -> holder.apply {
                this.item = item

                unitView.apply {
                    text = items[position].label
                    typeface = openSansRegular ?: typeface
                }

                if (item.units != -1) {

                    view.setOnClickListener {
                        onQuantityPickerListener?.onQuantityItemPicked(item)
                    }
                }
            }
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
