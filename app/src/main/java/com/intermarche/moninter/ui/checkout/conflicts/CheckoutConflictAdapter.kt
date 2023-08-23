package com.intermarche.moninter.ui.checkout.conflicts

import android.content.Context
import android.content.res.Resources
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.cart.ConflictItemType.INVALID_ADVANTAGE
import com.intermarche.moninter.ui.cart.ConflictItemType.NO_STOCK
import com.intermarche.moninter.ui.cart.ConflictItemType.STOCK_CHANGED
import com.intermarche.moninter.ui.cart.ConflictItemType.UNAVAILABLE
import com.intermarche.moninter.ui.cart.UiConflictCartHeaderItem
import com.intermarche.moninter.ui.cart.UiConflictCartItem
import com.intermarche.moninter.ui.shared.views.ImageOption
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.setonClickDebounced
import com.intermarche.moninter.utils.show

class CheckoutConflictAdapter(
    var list: ArrayList<UiConflictCartHeaderItem>,
    var callbacks: CheckOutConflictCallbacks,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER: Int = 0
        private const val ITEM_TYPE: Int = 1
    }

    private var nbrUnavailableProducts = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            CheckoutConflictHeaderViewHolder(inflater, parent)
        } else {
            CheckoutConflictViewHolder(inflater, parent)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = list[position]
        if (item.isHeaderView) {
            holder as CheckoutConflictHeaderViewHolder
            holder.bind(item, callbacks, nbrUnavailableProducts)
        } else {
            holder as CheckoutConflictViewHolder
            holder.bind(item as UiConflictCartItem, callbacks, nbrUnavailableProducts)
        }
    }

    override fun getItemCount(): Int = list.size

    override fun getItemViewType(position: Int): Int {
        // return 0 when it's header
        // and 1 when it's an item
        val item = list[position]
        return if (item.isHeaderView) {
            TYPE_HEADER
        } else {
            ITEM_TYPE
        }
    }

    fun updateData(newItems: ArrayList<UiConflictCartHeaderItem>) {
        this.list.clear()
        this.list.addAll(newItems)
        initNbrIndispoProduct()
        notifyDataSetChanged()
    }

    fun getItem(position: Int): UiConflictCartHeaderItem {
        return list[position]
    }

    fun removeItemAt(position: Int) {
        list.removeAt(position)
        initNbrIndispoProduct()
        notifyItemRemoved(position)
    }

    private fun initNbrIndispoProduct() {
        nbrUnavailableProducts =
            list.count { !it.isHeaderView && it.typeConflict in listOf(UNAVAILABLE, NO_STOCK) }
    }
}

class CheckoutConflictViewHolder(inflater: LayoutInflater, parent: ViewGroup) :
    RecyclerView.ViewHolder(
        inflater.inflate(
            R.layout.checkout_conflict_cart_list_item,
            parent,
            false,
        ),
    ) {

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
    private var quantityPicker: TextView? = null
    private var infoLabel: TextView? = null
    private var conflictLabel: TextView? = null
    private var unavailableProductsView: View? = null
    private var availableProductsView: View? = null
    private var replaceView: View? = null
    private var regulationPictogram: ImageView? = null

    init {
        descriptionView = itemView.findViewById(R.id.cart_item_description)
        conditioningView = itemView.findViewById(R.id.cart_item_conditioning)
        imageView = itemView.findViewById(R.id.cart_item_image)
        regulationPictogram = itemView.findViewById(R.id.cart_item_product_quality_picto)
        productOriginView = itemView.findViewById(R.id.cart_item_product_origin)
        volumeView = itemView.findViewById(R.id.cart_item_volume)
        productPriceView = itemView.findViewById(R.id.cart_item_product_price)
        quantityReadOnlyView = itemView.findViewById(R.id.cart_item_quantity_unavailable)
        quantityPicker = itemView.findViewById(R.id.cart_item_quantity)
        availableProductsView = itemView.findViewById(R.id.cart_item_available)
        unavailableProductsView = itemView.findViewById(R.id.cart_item_unavailable)
        replaceView = itemView.findViewById(R.id.cart_item_unavailable_replace)
        infoLabel = itemView.findViewById(R.id.labelInfo)
        conflictLabel = itemView.findViewById(R.id.labelTypeConflict)
        productPriceView = itemView.findViewById(R.id.cart_item_product_price)
        totalPriceView = itemView.findViewById(R.id.cart_item_total_price)
        totalInitialPriceView = itemView.findViewById(R.id.cart_item_total_initial_price)

        context = itemView.context
    }

    fun bind(
        item: UiConflictCartItem,
        callbacks: CheckOutConflictCallbacks,
        nbrIndipoProducts: Int,
    ) {
        if (item.typeConflict.readOnly) {
            quantityReadOnlyView?.apply {
                wording = item.quantity
            }
            quantityPicker?.apply {
                wording = item.quantity
                setOnClickListener { callbacks.onQuantityClick(item.cartItem) }
            }
            productPriceView?.wording = item.productPrice
            totalPriceView?.wording = item.totalPrice

            imageView?.apply {
                loadUrl(
                    item.imageUrl,
                    ImageOption.placeholder(R.drawable.bg_product_placeholder),
                    ImageOption.error(R.drawable.ic_product_error),
                )
            }

            regulationPictogram?.apply {
                item.cartItem.product.pictograms.firstOrNull { it.idCategory == Product.Pictogram.CategoryType.QUALITY.id }
                    ?.let {
                        loadUrl(it.imageUrl)
                        show()
                    } ?: go()
            }

            isInvalidAdvantage = item.typeConflict == INVALID_ADVANTAGE
            availableProductsView?.show()
            unavailableProductsView?.hide()
        } else {
            conflictLabel?.wording = context.resources.getString(
                R.string.checkout_conflict_no_stock_header,
                nbrIndipoProducts.toString(),
            )
            quantityReadOnlyView?.apply {
                wording = item.quantity
            }

            imageView?.apply {
                loadUrl(
                    item.imageUrl,
                    ImageOption.placeholder(R.drawable.bg_product_placeholder),
                    ImageOption.error(R.drawable.ic_product_error),
                )
            }
            isInvalidAdvantage = false
            availableProductsView?.hide()
            unavailableProductsView?.show()
        }

        descriptionView?.apply {
            wording = item.description
            isEnabled = isInvalidAdvantage
        }

        volumeView?.apply {
            wording = item.volume
            if (item.volume == null) {
                go()
            } else {
                show()
            }
        }
        productOriginView?.apply {
            item.productOrigin?.let {
                wording = it
                show()
            } ?: go()
        }

        replaceView?.apply {
            show()
            setonClickDebounced {
                callbacks.onReplaceClick(item.cartItem)
            }
        }
    }
}

class CheckoutConflictHeaderViewHolder(inflater: LayoutInflater, parent: ViewGroup) :
    RecyclerView.ViewHolder(
        inflater.inflate(
            R.layout.checkout_conflict_header_item,
            parent,
            false,
        ),
    ) {

    var context: Context
    var androidResources: Resources

    private var infoLabel: TextView? = null
    private var conflictLabel: TextView? = null
    private var InfoContainerLabel: View? = null
    private var nbrUnavailableContainer: View? = null
    private var deleteAllBtn: Button? = null

    init {

        InfoContainerLabel = itemView.findViewById(R.id.labelInfoContainer)
        nbrUnavailableContainer = itemView.findViewById(R.id.nbrUnavailableContainer)
        infoLabel = itemView.findViewById(R.id.labelInfo)
        conflictLabel = itemView.findViewById(R.id.labelTypeConflict)
        deleteAllBtn = itemView.findViewById(R.id.deleteAll)
        context = itemView.context
        androidResources = context.resources
    }

    fun bind(
        item: UiConflictCartHeaderItem,
        callbacks: CheckOutConflictCallbacks,
        nbrIndipoProducts: Int,
    ) {
        if (item.typeConflict == INVALID_ADVANTAGE) {
            conflictLabel?.wording =
                androidResources.getString(R.string.checkout_conflict_advantage_header)
            infoLabel?.wording =
                androidResources.getString(R.string.checkout_conflict_advantage_info)
        } else if (item.typeConflict == STOCK_CHANGED) {
            conflictLabel?.wording =
                androidResources.getString(R.string.partial_stock_checkout_title)
            infoLabel?.wording = androidResources.getString(R.string.partial_stock_checkout_message)
        } else {
            conflictLabel?.wording = androidResources.getString(
                R.string.checkout_conflict_no_stock_header,
                nbrIndipoProducts.toString(),
            )
            infoLabel?.wording =
                androidResources.getString(R.string.checkout_conflict_no_stock_info)
        }
        deleteAllBtn?.apply {
            visibility = if (item.typeConflict.readOnly) View.GONE else View.VISIBLE
            if (!item.typeConflict.readOnly) {
                setOnClickListener { callbacks.onDeleteAll() }
            }
        }

        InfoContainerLabel?.apply {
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
