package com.intermarche.moninter.ui.checkout.recap

import androidx.databinding.ObservableArrayList
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProviderMetaData
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.ui.checkout.packages.ShippingPackageItemViewModel
import com.intermarche.moninter.ui.checkout.payment.PaymentDetailsViewModel
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.recap.RecapDeliveryItemItm
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class SellerOrderRecapViewHolder(val cartSeller: CartSeller,
                                 val sellerPickedPackages: List<Package>?,
                                 val pickedDeliveryMethod: DeliveryMethod?,
                                 val pickedTimeSlot: TimeSlot?,
                                 val paymentDetailsViewModel: PaymentDetailsViewModel?,
                                 val pickedServiceProvider: ServiceProviderMetaData?,
                                 val transactionId: String,
                                 val productsNumber: Int,
                                 val price: String,
                                 val isOrderSuccessful: Boolean = true,
                                 override val layout: Int = R.layout.seller_order_recap_item_layout,
                                 override val variable: Int = BR.model) : AutobindedViewModel {

    val recapItems = ObservableArrayList<AutobindedViewModel>()
    val productCountTextRes: Int = R.plurals.op_cart_header_product_number
    val productCountArgs = arrayOf(productsNumber)

    init {
        getSellerRecapInfo()
    }

    private fun getSellerRecapInfo() {
        recapItems.clear()
        if (cartSeller.id == ITM_SELLER_ID) {
            pickedDeliveryMethod?.let {
                recapItems.add(RecapDeliveryItemItm(
                        pickedTimeSlot,
                        it.accessMode,
                        pickedServiceProvider,
                        ShippingExtraCostViewModel(it),
                        paymentDetailsViewModel,
                        isEnabled = isOrderSuccessful,
                        isOrderRecap = true))
            }
        } else {
            if (!sellerPickedPackages.isNullOrEmpty()) {
                sellerPickedPackages.filter { item -> item.pickedShippingType != null }.forEachIndexed { index, packages ->
                    recapItems.add(ShippingPackageItemViewModel(packId = index + 1, timeToShip = packages.leadTimeToShip, shippingType = packages.pickedShippingType!!, isEnabled = isOrderSuccessful))
                }
            }
        }
    }

}