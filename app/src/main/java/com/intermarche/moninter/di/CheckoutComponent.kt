package com.intermarche.moninter.di

import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.ui.checkout.CheckoutRecapActivity
import com.intermarche.moninter.ui.checkout.CheckoutRecapFragment
import com.intermarche.moninter.ui.checkout.DeliveryAlertDialogFragment
import com.intermarche.moninter.ui.checkout.DeliveryDriveFragment
import com.intermarche.moninter.ui.checkout.DeliveryMethodsActivity
import com.intermarche.moninter.ui.checkout.DeliveryPickupFragment
import com.intermarche.moninter.ui.checkout.DeliveryShippingFragment
import com.intermarche.moninter.ui.checkout.DeliverySlotPickerActivity
import com.intermarche.moninter.ui.checkout.DeliverySlotsFragment
import com.intermarche.moninter.ui.checkout.OrderRecapActivity
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.checkout.drive24.DeliveryDrive24Fragment
import com.intermarche.moninter.ui.checkout.payment.PaymentActivity
import com.intermarche.moninter.ui.checkout.payment.PaymentWebViewActivity
import dagger.BindsInstance
import dagger.Subcomponent

@CheckoutScope
@Subcomponent(modules = [(CheckoutModule::class)])
interface CheckoutComponent {

    fun inject(activity: DeliveryMethodsActivity)
    fun inject(activity: DeliverySlotPickerActivity)
    fun inject(activity: CheckoutRecapActivity)
    fun inject(activity: PaymentActivity)
    fun inject(activity: OrderRecapActivity)
    fun inject(activity: PaymentWebViewActivity)

    fun inject(fragment: CheckoutRecapFragment)
    fun inject(fragment: DeliverySlotsFragment)
    fun inject(fragment: DeliveryDriveFragment)
    fun inject(fragment: DeliveryDrive24Fragment)
    fun inject(fragment: DeliveryPickupFragment)
    fun inject(fragment: DeliveryShippingFragment)
    fun inject(fragment: DeliveryAlertDialogFragment)

    @dagger.Subcomponent.Builder
    interface Builder {
        @BindsInstance
        fun checkoutMethods(deliveryMethods: DeliveryMethods): Builder

        @BindsInstance
        fun cartSummary(cartSummary: ShoppingCartSummary): Builder

        fun checkoutModule(module: CheckoutModule): Builder
        fun build(): CheckoutComponent
    }
}