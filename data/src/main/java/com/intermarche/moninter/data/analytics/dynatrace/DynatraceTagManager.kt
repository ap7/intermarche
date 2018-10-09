package com.intermarche.moninter.data.analytics.dynatrace

import com.intermarche.moninter.data.analytics.dynatrace.DynatraceActionName.CHECKOUT

class DynatraceTagManager(private val sender: DynatraceActionSender) {


    fun launchCheckout() = sender.enterAction(CHECKOUT.actionName)
    fun finishCheckout() = sender.leaveAction(CHECKOUT.actionName)
    fun cancelCheckout(e: Throwable) = sender.leaveActionWithError(CHECKOUT.actionName, CHECKOUT.actionName, e)


}

enum class DynatraceActionName(val actionName: String) {
    CHECKOUT("CHECKOUT")
}