package com.intermarche.moninter.data.analytics.trackers.dynatrace

import com.intermarche.moninter.data.analytics.TagError
import com.intermarche.moninter.data.analytics.trackers.dynatrace.DynatraceActionName.CHECKOUT
import com.intermarche.moninter.data.analytics.trackers.dynatrace.DynatraceActionName.CHECKOUT_PAYMENT
import com.intermarche.moninter.data.analytics.trackers.dynatrace.DynatraceActionName.CHECKOUT_PAYMENT_CB
import com.intermarche.moninter.data.analytics.trackers.dynatrace.DynatraceActionName.CHECKOUT_RECAP
import com.intermarche.moninter.data.analytics.trackers.dynatrace.DynatraceActionName.CHECKOUT_TIME_SLOT
import com.intermarche.moninter.data.analytics.trackers.dynatrace.DynatraceActionName.ORDER_RECAP
import com.intermarche.moninter.data.analytics.trackers.dynatrace.DynatraceActionName.DISPLAY_PRODUCTS_BY_CATEGORY
import com.intermarche.moninter.data.analytics.trackers.dynatrace.DynatraceActionName.DISPLAY_PRODUCTS_BY_SEARCH

class DynatraceTagManager(private val sender: DynatraceActionSender) {


    fun launchCheckout() = sender.enterAction(CHECKOUT.actionName)
    fun finishCheckout() = sender.leaveAction(CHECKOUT.actionName)
    fun cancelCheckout(errorType: String, e: Throwable) = sender.cancelActionWithError(CHECKOUT.actionName, errorType, e)
    fun abortCheckout() = sender.abortAction(CHECKOUT.actionName)

    fun launchCheckoutTimeSlot() = sender.enterAction(CHECKOUT_TIME_SLOT.actionName)
    fun finishCheckoutTimeSlot() = sender.leaveAction(CHECKOUT_TIME_SLOT.actionName)
    fun cancelCheckoutTimeSlot() = sender.abortAction(CHECKOUT_TIME_SLOT.actionName)
    fun cancelCheckoutTimeSlot(errorType: String, e: Throwable) = sender.cancelActionWithError(CHECKOUT_TIME_SLOT.actionName, errorType, e)

    fun launchCheckoutRecap() = sender.enterAction(CHECKOUT_RECAP.actionName)
    fun finishCheckoutRecap() = sender.leaveAction(CHECKOUT_RECAP.actionName)
    fun cancelCheckoutRecap() = sender.abortAction(CHECKOUT_RECAP.actionName)

    fun launchCheckoutPayment() = sender.enterAction(CHECKOUT_PAYMENT.actionName)
    fun finishCheckoutPayment() = sender.leaveAction(CHECKOUT_PAYMENT.actionName)
    fun cancelCheckoutPayment() = sender.abortAction(CHECKOUT_PAYMENT.actionName)

    fun launchCheckoutPaymentCB() = sender.enterAction(CHECKOUT_PAYMENT_CB.actionName)
    fun finishCheckoutPaymentCB() = sender.leaveAction(CHECKOUT_PAYMENT_CB.actionName)
    fun errorCheckoutPaymentCB(errorType: DynatraceErrorName) = sender.cancelActionWithError(CHECKOUT_PAYMENT_CB.actionName, errorType.errorName)

    fun launchOrderRecap() = sender.enterAction(ORDER_RECAP.actionName)
    fun finishOrderRecap() = sender.leaveAction(ORDER_RECAP.actionName)

    fun launchDisplayProductsBySearch() = sender.enterAction(DISPLAY_PRODUCTS_BY_SEARCH.actionName)
    fun finishDisplayProductsBySearch() = sender.leaveAction(DISPLAY_PRODUCTS_BY_SEARCH.actionName)
    fun cancelDisplayProductsBySearch(throwable: Throwable?) = throwable?.let { sender.cancelActionWithError(DISPLAY_PRODUCTS_BY_SEARCH.actionName, it.toString(), it) }
            ?: sender.abortAction(DISPLAY_PRODUCTS_BY_SEARCH.actionName)

    fun reportErrorDisplayProductsBySearch(tagError: TagError) = sender.reportError(DISPLAY_PRODUCTS_BY_SEARCH.actionName, tagError.name)

    fun launchDisplayProductsByCategory() = sender.enterAction(DISPLAY_PRODUCTS_BY_CATEGORY.actionName)
    fun finishDisplayProductsByCategory() = sender.leaveAction(DISPLAY_PRODUCTS_BY_CATEGORY.actionName)
    fun cancelDisplayProductsByCategory(throwable: Throwable?) = throwable?.let { sender.cancelActionWithError(DISPLAY_PRODUCTS_BY_CATEGORY.actionName, it.toString(), it) }
            ?: sender.abortAction(DISPLAY_PRODUCTS_BY_CATEGORY.actionName)

    fun reportErrorDisplayProductsByCategory(tagError: TagError) = sender.reportError(DISPLAY_PRODUCTS_BY_CATEGORY.actionName, tagError.name)
}

enum class DynatraceActionName(val actionName: String) {
    CHECKOUT("CHECKOUT"),
    CHECKOUT_TIME_SLOT("CHECKOUT_TIME_SLOT"),
    CHECKOUT_RECAP("CHECKOUT_RECAP"),
    CHECKOUT_PAYMENT("CHECKOUT_PAYMENT"),
    CHECKOUT_PAYMENT_CB("CHECKOUT_PAYMENT_CB"),
    ORDER_RECAP("ORDER_RECAP"),
    DISPLAY_PRODUCTS_BY_SEARCH("PRODUCT_SEARCH"),
    DISPLAY_PRODUCTS_BY_CATEGORY("PRODUCT_TREE")

}

enum class DynatraceErrorName(val errorName: String) {
    ERROR_TIME_SLOTS_REQUEST("ERROR_TIME_SLOTS_REQUEST"),
    ERROR_CHECKOUT_MIN_CART("ERROR_CHECKOUT_MIN_CART"),
    PAYMENT_CANCELLED("PAYMENT_CANCELLED"),
    UNKNOWN_ERROR("UNKNOWN_ERROR"),
    KO_ERROR("KO_ERROR"),
    KO_SECURITY_ERROR("KO_SECURITY_ERROR"),
    TIMEOUT_ERROR("TIMEOUT_ERROR")
}