package com.intermarche.moninter.ui.cart.view

import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.core.getUnitsPerWeight
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getQuantity
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.ui.cart.UiCartItem
import com.intermarche.moninter.ui.shared.views.ImageOption
import com.intermarche.moninter.ui.shared.views.benefit.BenefitView
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.android.toCategoryFormat
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.removeOnClickListener
import com.intermarche.moninter.utils.setonClickDebounced
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.showPopupMenu

class CartItemView(
    override val view: View,
    private val callbacks: Callbacks,
    val typeCart: CartType
) : ViewHolderDelegate<UiCartItem> {

    private val descriptionView = view.findViewById<TextView>(R.id.cart_item_description)
    private val conditioningView = view.findViewById<TextView>(R.id.cart_item_conditioning)
    private val benefitView = view.findViewById<BenefitView>(R.id.cart_item_benefit)
    private val imageView = view.findViewById<ImageView>(R.id.cart_item_image)
    private val productOriginView = view.findViewById<TextView>(R.id.cart_item_product_origin)
    private val productRegulationPicto =
        view.findViewById<ImageView>(R.id.cart_item_product_quality_picto)
    private val productRegulationPictoLocalProducer =
        view.findViewById<ImageView>(R.id.cart_item_product_quality_picto_local_producer)
    private val volumeView = view.findViewById<TextView>(R.id.cart_item_volume)
    private val productPriceView = view.findViewById<TextView>(R.id.cart_item_product_price)
    private val totalPriceView = view.findViewById<TextView>(R.id.cart_item_total_price)
    private val totalInitialPriceView =
        view.findViewById<TextView>(R.id.cart_item_total_initial_price)
    private val quantityView = view.findViewById<TextView>(R.id.cart_item_quantity)
    private val quantityReadOnlyView =
        view.findViewById<TextView>(R.id.cart_item_quantity_unavailable)
    private val availableView = view.findViewById<View>(R.id.cart_item_available)
    private val unavailableView = view.findViewById<View>(R.id.cart_item_unavailable)
    private val replaceView = view.findViewById<Button>(R.id.cart_item_unavailable_replace)
    private val importantPictoContainer =
        view.findViewById<LinearLayout>(R.id.cart_item_important_picto)
    private val importantPictoForAnimations =
        view.findViewById<ImageView>(R.id.product_important_picto_icon_animations)
    private val importantPictoIcon = view.findViewById<ImageView>(R.id.product_important_picto_icon)
    private val importantPictoPointNbr =
        view.findViewById<TextView>(R.id.product_important_picto_point)
    private val importantPictoLabel =
        view.findViewById<TextView>(R.id.product_important_picto_label)
    private val moreMenuCartPictoIcon = view.findViewById<ImageView>(R.id.more_menu_cart_item)
    private val productCommentPictoIcon = view.findViewById<ImageView>(R.id.product_comment_icon)
    private val marketPlaceSellerView = view.findViewById<TextView>(R.id.market_place_seller)
    private val marketPlaceDeliveryView = view.findViewById<TextView>(R.id.market_place_delivery)
    private val unitsPerWeightView = view.findViewById<TextView>(R.id.cart_item_units_per_weight)
    private val productCategoryTextView = view.findViewById<TextView>(R.id.cart_product_category)
    private val tagUnavailableStatusText = view.findViewById<TextView>(R.id.tag_unavailable_status_text)
    override fun bindItem(item: UiCartItem) {

        item.apply {
            if (this.productCategory?.isNotBlank() == true) {
                productCategoryTextView.show()
                productCategoryTextView.text = this.productCategory.toCategoryFormat(view.context)
            } else {
                productCategoryTextView.go()
            }
            view.setOnClickListener {
                if (this.cartItem.product.isAvailable) {
                    callbacks.onProductClick(item = this.cartItem)
                }
            }

            descriptionView.apply {
                wording = description
            }
            conditioningView.wording = conditioning
            volumeView.apply {
                wording = volume
                if (volume == null) go() else show()
            }
            imageView.loadUrl(
                imageUrl,
                ImageOption.placeholder(R.drawable.bg_product_placeholder),
                ImageOption.error(R.drawable.ic_product_error)
            )
            productOriginView.apply {
                productOrigin?.let {
                    wording = it
                    show()
                } ?: go()
            }
            productRegulationPicto.apply {
                cartItem.product.pictograms.firstOrNull { it.idCategory == Product.Pictogram.CategoryType.QUALITY.id }
                    ?.let {
                        loadUrl(it.imageUrl)
                        show()
                    } ?: go()
            }
            productRegulationPictoLocalProducer.apply {
                cartItem.product.pictograms.firstOrNull {
                    it.idCategory == Product.Pictogram.CategoryType.QUALITY_LOCAL_PRODUCER.id
                }?.let {
                    loadUrl(it.imageUrl)
                    show()
                } ?: go()
            }
            if (importantPicto == null || !isAvailable) {
                importantPictoContainer.go()
            } else {
                importantPictoIcon.apply {
                    if (!importantPicto.points.isNullOrBlank()) {
                        importantPictoContainer.background =
                            context.getDrawable(R.drawable.product_collector_shape)
                        loadUrl(importantPicto.imageUrl)
                        show()
                    } else {
                        importantPictoContainer.background = null
                        go()
                    }
                }
                importantPictoForAnimations.apply {
                    if (importantPicto.points.isNullOrBlank()) {
                        loadUrl(importantPicto.imageUrl)
                        show()
                    } else {
                        go()
                    }
                }
                importantPictoPointNbr.apply {
                    if (importantPicto.points.isNullOrBlank()) {
                        go()
                    } else {
                        wording = importantPicto.points
                        show()
                    }
                }
                importantPictoLabel.wording = importantPicto.label
                importantPictoContainer.show()
            }

            if (isAvailable) {
                productPrice?.let {
                    productPriceView.wording =
                        if (productPrice.trim() == "null") "" else productPrice.replace("null", "")
                } ?: kotlin.run {
                    productPriceView.go()
                }
                availableView.show()
                unavailableView.hide()
                benefitView.show()

                totalPriceView.apply {
                    wording = totalPrice
                    setTextColor(ContextCompat.getColor(context, android.R.color.black))
                    if (benefit != null) {
                        setTextColor(ContextCompat.getColor(context, R.color.red500))
                    }
                }
                quantityView.apply {
                    wording = quantity
                    setOnClickListener { callbacks.onQuantityClick(cartItem) }
                }
            } else {
                quantityReadOnlyView.wording = quantity
                availableView.hide()
                benefitView.go()
                unavailableView.show()
            }
            benefitView.apply {
                if (benefit == null || !isAvailable) {
                    hide()
                } else {
                    bindBenefit(benefit)
                    show()
                }
            }
            totalInitialPriceView.apply {
                if (totalInitialPrice == null) {
                    wording = ""
                    go()
                } else {
                    wording = totalInitialPrice
                    show()
                }
            }
            replaceView.apply {
                if (!isAvailable) {
                    show()
                }
                setonClickDebounced {
                    callbacks.onReplaceClick(cartItem)
                }
            }

            if (this.cartItem.product.isMarketPlace) {
                moreMenuCartPictoIcon.go()
            } else {
                if (isAvailable) {
                    moreMenuCartPictoIcon.show()
                    moreMenuCartPictoIcon.setOnClickListener { view ->
                        view.showPopupMenu(R.menu.cart_item_menu) {
                            when (it.itemId) {
                                R.id.cart_item_add_comment -> callbacks.onAddCommentClick(cartItem)
                                R.id.remove_cart_item -> callbacks.onDeleteClick(cartItem)
                            }
                        }
                    }
                } else moreMenuCartPictoIcon.go()
            }

            if (cartItem.comment.isNullOrEmpty()) {
                productCommentPictoIcon.go(true)
            } else {
                productCommentPictoIcon.show(true)
            }

            marketPlaceDelivery?.let {
                marketPlaceDeliveryView.wording = it
                marketPlaceDeliveryView.show()
            } ?: run {
                marketPlaceDeliveryView.go()
            }

            marketPlaceSeller?.let {
                marketPlaceSellerView.wording =
                    view.context.getString(R.string.solde_by, marketPlaceSeller)?.toHtmlSpanned()
                marketPlaceSellerView.show()
            } ?: run {
                marketPlaceSellerView.go()
            }

            unitsPerWeightView.apply {
                val cartItem = item.cartItem
                val unitsPerWeight =
                    cartItem.product.getUnitsPerWeight(cartItem.product.getQuantity(cartItem.quantityIncrementCount))
                unitsPerWeight?.let {
                    show()
                    text = it
                } ?: go()
            }

            tagUnavailableStatusText.apply {
                if (!isAvailable) {
                    show()
                } else hide()
            }
        }
    }

    override fun unbindItem() {
        quantityView.removeOnClickListener()
    }

    interface Callbacks {
        fun onQuantityClick(item: Item)
        fun onDeleteClick(item: Item)
        fun onReplaceClick(item: Item)
        fun onAddCommentClick(item: Item)
        fun onProductClick(item: Item)
    }
}
