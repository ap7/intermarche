package com.intermarche.moninter.ui.checkout.conflicts

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.ui.cart.ConflictItemType.INVALID_ADVANTEGE
import com.intermarche.moninter.ui.cart.UiConflictCartHeaderItem
import com.intermarche.moninter.ui.cart.UiConflictCartItem
import com.intermarche.moninter.ui.shared.views.ImageOption
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show


class CheckoutConflictAdapter(private var list: ArrayList<UiConflictCartHeaderItem>, var callbacks: CheckOutConflictCallbacks)
    : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var nbrIndipoProducts = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        if (viewType == 0)
            return CheckoutConflictHeaderViewHolder(inflater, parent)
        else
            return CheckoutConflictViewHolder(inflater, parent)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = list[position]
        when (item.isHeaderView) {
            true -> {
                holder as CheckoutConflictHeaderViewHolder
                if (position < list.size && item.typeConflict == list[position +1].typeConflict)
                    holder.bind(item, callbacks, nbrIndipoProducts)
            }
            false -> {
                holder as CheckoutConflictViewHolder
                holder.bind(item as UiConflictCartItem, callbacks, nbrIndipoProducts)
            }
        }

    }

    override fun getItemCount(): Int = list.size

    override fun getItemViewType(position: Int): Int {
        //return 0 when it's header
        // and 1 when it's an item
        val item = list[position]
        if (item.isHeaderView)
            return 0
        else
            return 1
    }


    fun updateData(newItems: ArrayList<UiConflictCartHeaderItem>) {
        this.list = newItems
        initNbrIndispoProduct()
        notifyDataSetChanged()
    }

    fun getItem(position: Int): UiConflictCartHeaderItem {
        return list.get(position)
    }

    fun removeItemAt(position: Int) {
        list.removeAt(position)
        initNbrIndispoProduct()
        notifyItemRemoved(position)
    }

    fun initNbrIndispoProduct() {
        nbrIndipoProducts = 0
        list.forEach {
            if (it.typeConflict != INVALID_ADVANTEGE)
                nbrIndipoProducts++
        }
    }

}


class CheckoutConflictViewHolder(inflater: LayoutInflater, parent: ViewGroup) :
        RecyclerView.ViewHolder(inflater.inflate(R.layout.checkout_conflict_cart_list_item, parent, false)) {


    var isInvalidAdvantage = false
    var context: Context

    private var descriptionView: TextView? = null
    private var conditioningView: TextView? = null
    private var imageView: ImageView? = null
    private var productOriginView: TextView? = null
    private var volumeView: TextView? = null
    private var productPriceView: TextView? = null
    private var totalPriceView: TextView? = null
    private var totalInitialPriceView: TextView? = null

    private var quantityReadOnlyView: TextView? = null
    private var quantityPick: TextView? = null
    private var labelInfo: TextView? = null
    private var labelTypeConflict: TextView? = null
    private var unavailableView: View? = null
    private var availableView: View? = null
    private var replaceView: View? = null

    init {
        descriptionView = itemView.findViewById(R.id.cart_item_description)
        conditioningView = itemView.findViewById(R.id.cart_item_conditioning)
        imageView = itemView.findViewById(R.id.cart_item_image)
        productOriginView = itemView.findViewById(R.id.cart_item_product_origin)
        volumeView = itemView.findViewById(R.id.cart_item_volume)
        productPriceView = itemView.findViewById(R.id.cart_item_product_price)
        quantityReadOnlyView = itemView.findViewById(R.id.cart_item_quantity_unavailable)
        quantityPick = itemView.findViewById(R.id.cart_item_quantity)
        availableView = itemView.findViewById<View>(R.id.cart_item_available)
        unavailableView = itemView.findViewById<View>(R.id.cart_item_unavailable)
        replaceView = itemView.findViewById(R.id.cart_item_unavailable_replace)
        labelInfo = itemView.findViewById(R.id.labelInfo)
        labelTypeConflict = itemView.findViewById(R.id.labelTypeConflict)
        productPriceView = itemView.findViewById<TextView>(R.id.cart_item_product_price)
        totalPriceView = itemView.findViewById<TextView>(R.id.cart_item_total_price)
        totalInitialPriceView = itemView.findViewById<TextView>(R.id.cart_item_total_initial_price)

        context = itemView.context
    }

    fun bind(item: UiConflictCartItem, callbacks: CheckOutConflictCallbacks, nbrIndipoProducts: Int) {

        if (item.typeConflict == INVALID_ADVANTEGE) {
            quantityReadOnlyView?.apply {
                text = item.quantity
            }
            quantityPick?.apply {
                text = item.quantity
                setOnClickListener { callbacks.onQuantityClick(item.cartItem) }
            }
            productPriceView?.text = item.productPrice
            totalPriceView?.text = item.totalPrice

            imageView?.apply {
                item.imageUrl.let {
                    loadUrl(it, ImageOption.placeholder(R.drawable.bg_product_placeholder), ImageOption.error(R.drawable.ic_product_no_visual))
                }
            }
            isInvalidAdvantage = true
            availableView?.show()
            unavailableView?.hide()
        } else {
            labelTypeConflict?.text = context.resources.getString(R.string.checkout_conflict_no_stock_header) + " (" + nbrIndipoProducts + ")"

            quantityReadOnlyView?.apply {
                text = item.quantity
            }

            imageView?.apply {
                item.imageUrl.let {
                    loadUrl(it, ImageOption.disabled(), ImageOption.placeholder(R.drawable.bg_product_placeholder), ImageOption.error(R.drawable.ic_product_no_visual))
                }
            }
            isInvalidAdvantage = false
            availableView?.hide()
            unavailableView?.show()
        }

        descriptionView?.apply {
            text = item.description
            isEnabled = isInvalidAdvantage
        }

        volumeView?.apply {
            text = item.volume
            if (item.volume == null) hide() else show()
        }
        productOriginView?.apply {
            item.productOrigin?.let {
                show()
                text = it
            } ?: go()
        }

        replaceView?.apply {
            show()
            setOnClickListener { callbacks.onReplaceClick(item.cartItem) }
        }
    }


}


class CheckoutConflictHeaderViewHolder(inflater: LayoutInflater, parent: ViewGroup) :
        RecyclerView.ViewHolder(inflater.inflate(R.layout.checkout_conflict_header_item, parent, false)) {


    var context: Context

    private var labelInfo: TextView? = null
    private var labelTypeConflict: TextView? = null
    private var labelInfoContainer: View? = null
    private var nbrUnavailableContainer: View? = null
    private var deleteAll: Button? = null

    init {

        labelInfoContainer = itemView.findViewById(R.id.labelInfoContainer)
        nbrUnavailableContainer = itemView.findViewById(R.id.nbrUnavailableContainer)
        labelInfo = itemView.findViewById(R.id.labelInfo)
        labelTypeConflict = itemView.findViewById(R.id.labelTypeConflict)
        deleteAll = itemView.findViewById(R.id.deleteAll)
        context = itemView.context
    }

    fun bind(item: UiConflictCartHeaderItem, callbacks: CheckOutConflictCallbacks, nbrIndipoProducts: Int) {

        if (item.typeConflict == INVALID_ADVANTEGE) {
            labelTypeConflict?.text = context.resources.getString(R.string.checkout_conflict_advantage_header)
            labelInfo?.text = context.resources.getString(R.string.checkout_conflict_advantage_info)
            deleteAll?.visibility = View.GONE
        } else {
            labelTypeConflict?.text = context.resources.getString(R.string.checkout_conflict_no_stock_header) + " (" + nbrIndipoProducts + ")"
            labelInfo?.text = context.resources.getString(R.string.checkout_conflict_no_stock_info)
            deleteAll?.apply {
                visibility = View.VISIBLE
                setOnClickListener { callbacks.onDeleteAll() }
            }
        }

        labelInfoContainer?.apply {
            visibility = View.VISIBLE
        }
        nbrUnavailableContainer?.apply {
            visibility = View.VISIBLE
        }

    }

}


interface CheckOutConflictCallbacks {
    fun onQuantityClick(item: Item)
    fun onReplaceClick(item: Item)
    fun onDeleteAll()
}