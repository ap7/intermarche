package com.intermarche.moninter.ui.search

import android.content.Context
import android.graphics.Typeface
import android.os.Parcelable
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.intermarche.moninter.R

import com.intermarche.moninter.ui.search.dummy.QuantityContent.Item
import org.parceler.Parcels

class QuantityRecyclerViewAdapter(context: Context) : RecyclerView.Adapter<QuantityRecyclerViewAdapter.QuantityViewHolder>() {

    interface OnQuantityPickListener {
        fun onQuantityItemPicked(item: Item)
    }

    private var onQuantityPickListener: OnQuantityPickListener? = null
    private var items = arrayListOf<Item>()

    val openSansRegular: Typeface? = Typeface.createFromAsset(context.assets, "fonts/open_sans/opensans_regular.ttf")
    val openSansBold: Typeface? = Typeface.createFromAsset(context.assets, "fonts/open_sans/opensans_bold.ttf")

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuantityViewHolder {
        val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.search_quantity_picker_item, parent, false)
        return QuantityViewHolder(view)
    }

    override fun onBindViewHolder(holder: QuantityViewHolder, position: Int) {
        val item = items[position]
        holder.item = item
        holder.contentView.apply {
            text = items[position].label
            typeface =  openSansRegular ?: typeface
        }

        holder.mView.setOnClickListener {
            onQuantityPickListener?.onQuantityItemPicked(item)

        }
    }

    override fun getItemCount() = items.size

    fun setOnQuantityPickListener(l: OnQuantityPickListener) {
        onQuantityPickListener = l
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

    class QuantityViewHolder(val mView: View) : RecyclerView.ViewHolder(mView) {
        val contentView: TextView = mView.findViewById<TextView>(R.id.search_quantity_item)
        var item: Item? = null

        override fun toString(): String {
            return super.toString() + " '" + contentView.text + "'"
        }
    }
}
