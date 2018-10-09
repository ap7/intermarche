package com.intermarche.moninter.data.analytics.dynatrace

import com.intermarche.moninter.data.analytics.dynatrace.DynatraceActionName.CHECKOUT
import com.intermarche.moninter.data.analytics.dynatrace.DynatraceActionName.CHECKOUT_TIME_SLOT

class DynatraceTagManager(private val sender: DynatraceActionSender) {


    fun launchCheckout() = sender.enterAction(CHECKOUT.actionName)
    fun finishCheckout() = sender.leaveAction(CHECKOUT.actionName)
    fun cancelCheckout(e: Throwable) = sender.cancelActionWithError(CHECKOUT.actionName, e.toString(), e)

    fun launchCheckoutTimeSlot() = sender.enterAction(CHECKOUT_TIME_SLOT.actionName)
    fun finishCheckoutTimeSlot() = sender.leaveAction(CHECKOUT_TIME_SLOT.actionName)
    fun cancelCheckoutTimeSlot() = sender.abortAction(CHECKOUT_TIME_SLOT.actionName)


}

enum class DynatraceActionName(val actionName: String) {
    CHECKOUT("CHECKOUT"),
    CHECKOUT_TIME_SLOT("CHECKOUT_TIME_SLOT"),
    CHECKOUT_RECAP("CHECKOUT_RECAP"),

}