package com.intermarche.moninter.di

import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.ui.checkout.delivery.BaseDeliveryAlertDialog
import com.intermarche.moninter.ui.checkout.CheckoutRecapActivity
import com.intermarche.moninter.ui.checkout.CheckoutRecapFragment
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsActivity
import com.intermarche.moninter.ui.checkout.delivery.DeliveryServicesProvidersActivity
import com.intermarche.moninter.ui.checkout.delivery.DeliverySlotsFragment
import com.intermarche.moninter.ui.checkout.delivery.DeliverySlotsShippingFragment
import com.intermarche.moninter.ui.checkout.OrderRecapActivity
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.checkout.packages.PackagesSellerActivity
import com.intermarche.moninter.ui.checkout.packages.PackagesSellerFragment
import com.intermarche.moninter.ui.checkout.payment.PaymentActivity
import com.intermarche.moninter.ui.checkout.payment.PaymentWebViewActivity
import com.intermarche.moninter.ui.checkout.shipping.CheckoutRecapShippingFragment
import com.intermarche.moninter.ui.recap.RecapAddressActivity
import com.intermarche.moninter.ui.recap.RecapDeliveryDetailsActivity
import dagger.BindsInstance
import dagger.Subcomponent

@CheckoutScope
@Subcomponent(modules = [(CheckoutModule::class)])
interface CheckoutComponent {
    fun inject(activity: DeliveryMethodsActivity)
    fun inject(activity: CheckoutRecapActivity)
    fun inject(activity: PaymentActivity)
    fun inject(activity: OrderRecapActivity)
    fun inject(activity: PaymentWebViewActivity)
    fun inject(activity: DeliveryServicesProvidersActivity)
    fun inject(activity: PackagesSellerActivity)
    fun inject(activity: RecapDeliveryDetailsActivity)
    fun inject(activity: RecapAddressActivity)

    fun inject(fragment: CheckoutRecapFragment)
    fun inject(fragment: CheckoutRecapShippingFragment)
    fun inject(fragment: DeliverySlotsFragment)
    fun inject(fragment: BaseDeliveryAlertDialog)
    fun inject(fragment: DeliverySlotsShippingFragment)
    fun inject(fragment: PackagesSellerFragment)

    @dagger.Subcomponent.Builder
    interface Builder {
        @BindsInstance
        fun setCheckoutMethods(deliveryMethods: DeliveryMethods?): Builder

        @BindsInstance
        fun setPackages(packages:Map<SynchronizedItems.CartSeller, List<SynchronizedItems.Delivery.Package>>?):Builder

        @BindsInstance
        fun setCartSummary(cartSummary: ShoppingCartSummary): Builder

        fun checkoutModule(module: CheckoutModule): Builder
        fun build(): CheckoutComponent
    }
}
