package com.intermarche.moninter.analytics.trackers.dynatrace

import com.intermarche.moninter.analytics.TagDebug
import com.intermarche.moninter.analytics.TagError
import com.intermarche.moninter.analytics.trackers.dynatrace.DynatraceActionName.CHECKOUT
import com.intermarche.moninter.analytics.trackers.dynatrace.DynatraceActionName.CHECKOUT_PAYMENT
import com.intermarche.moninter.analytics.trackers.dynatrace.DynatraceActionName.CHECKOUT_PAYMENT_CB
import com.intermarche.moninter.analytics.trackers.dynatrace.DynatraceActionName.CHECKOUT_RECAP
import com.intermarche.moninter.analytics.trackers.dynatrace.DynatraceActionName.CHECKOUT_TIME_SLOT
import com.intermarche.moninter.analytics.trackers.dynatrace.DynatraceActionName.DISPLAY_PRODUCTS_BY_CATEGORY
import com.intermarche.moninter.analytics.trackers.dynatrace.DynatraceActionName.DISPLAY_PRODUCTS_BY_SEARCH
import com.intermarche.moninter.analytics.trackers.dynatrace.DynatraceActionName.ORDER_RECAP

class DynatraceTagManager(private val sender: DynatraceActionSender) {


    private val tagDebug = object : TagDebug<Pair<String, String>>() {
        override val debugger = "DYNATRACE"

        override fun Pair<String, String>.format(): Pair<String, List<String>> = first to listOf(second)
    }

    companion object {
        const val ACTION_ENTER = "ENTER"
        const val ACTION_LEAVE = "LEAVE"
        const val ACTION_ABORT = "ABORT"
        const val ACTION_CANCEL = "CANCEL"
        const val ACTION_ERROR = "ERROR"
    }

    fun getDebugger() = tagDebug

    fun launchCheckout() {
        tagDebug.addTag(ACTION_ENTER to CHECKOUT.actionName)
        return sender.enterAction(CHECKOUT.actionName)
    }

    fun finishCheckout() {
        tagDebug.addTag(ACTION_LEAVE to CHECKOUT.actionName)
        return sender.leaveAction(CHECKOUT.actionName)
    }

    fun cancelCheckout(errorType: String, e: Throwable) {
        tagDebug.addTag(ACTION_CANCEL to CHECKOUT.actionName)
        return sender.cancelActionWithError(CHECKOUT.actionName, errorType, e)
    }

    fun abortCheckout() {
        tagDebug.addTag(ACTION_ABORT to CHECKOUT.actionName)
        return sender.abortAction(CHECKOUT.actionName)
    }

    fun launchCheckoutTimeSlot() {
        tagDebug.addTag(ACTION_ENTER to CHECKOUT.actionName)
        return sender.enterAction(CHECKOUT_TIME_SLOT.actionName)
    }

    fun finishCheckoutTimeSlot() {
        tagDebug.addTag(ACTION_LEAVE to CHECKOUT.actionName)
        return sender.leaveAction(CHECKOUT_TIME_SLOT.actionName)
    }

    fun cancelCheckoutTimeSlot() {
        tagDebug.addTag(ACTION_ABORT to CHECKOUT.actionName)
        return sender.abortAction(CHECKOUT_TIME_SLOT.actionName)
    }

    fun cancelCheckoutTimeSlot(errorType: String, e: Throwable) {
        tagDebug.addTag(ACTION_CANCEL to CHECKOUT.actionName)
        return sender.cancelActionWithError(CHECKOUT_TIME_SLOT.actionName, errorType, e)
    }

    fun launchCheckoutRecap() {
        tagDebug.addTag(ACTION_ENTER to CHECKOUT.actionName)
        return sender.enterAction(CHECKOUT_RECAP.actionName)
    }

    fun finishCheckoutRecap() {
        tagDebug.addTag(ACTION_LEAVE to CHECKOUT.actionName)
        return sender.leaveAction(CHECKOUT_RECAP.actionName)
    }

    fun cancelCheckoutRecap() {
        tagDebug.addTag(ACTION_ABORT to CHECKOUT.actionName)
        return sender.abortAction(CHECKOUT_RECAP.actionName)
    }

    fun launchCheckoutPayment() {
        tagDebug.addTag(ACTION_ENTER to CHECKOUT.actionName)
        return sender.enterAction(CHECKOUT_PAYMENT.actionName)
    }

    fun finishCheckoutPayment() {
        tagDebug.addTag(ACTION_LEAVE to CHECKOUT.actionName)
        return sender.leaveAction(CHECKOUT_PAYMENT.actionName)
    }

    fun cancelCheckoutPayment() {
        tagDebug.addTag(ACTION_ABORT to CHECKOUT.actionName)
        return sender.abortAction(CHECKOUT_PAYMENT.actionName)
    }

    fun launchCheckoutPaymentCB() {
        tagDebug.addTag(ACTION_ENTER to CHECKOUT.actionName)
        return sender.enterAction(CHECKOUT_PAYMENT_CB.actionName)
    }

    fun finishCheckoutPaymentCB() {
        tagDebug.addTag(ACTION_LEAVE to CHECKOUT.actionName)
        return sender.leaveAction(CHECKOUT_PAYMENT_CB.actionName)
    }

    fun errorCheckoutPaymentCB(errorType: DynatraceErrorName) {
        tagDebug.addTag(ACTION_CANCEL to CHECKOUT.actionName)
        return sender.cancelActionWithError(CHECKOUT_PAYMENT_CB.actionName, errorType.errorName)
    }

    fun launchOrderRecap() {
        tagDebug.addTag(ACTION_ENTER to CHECKOUT.actionName)
        return sender.enterAction(ORDER_RECAP.actionName)
    }

    fun finishOrderRecap() {
        tagDebug.addTag(ACTION_LEAVE to CHECKOUT.actionName)
        return sender.leaveAction(ORDER_RECAP.actionName)
    }

    fun launchDisplayProductsBySearch() {
        tagDebug.addTag(ACTION_ENTER to CHECKOUT.actionName)
        return sender.enterAction(DISPLAY_PRODUCTS_BY_SEARCH.actionName)
    }

    fun finishDisplayProductsBySearch() {
        tagDebug.addTag(ACTION_LEAVE to CHECKOUT.actionName)
        return sender.leaveAction(DISPLAY_PRODUCTS_BY_SEARCH.actionName)
    }

    fun cancelDisplayProductsBySearch(throwable: Throwable?) {
        return throwable?.let {
            tagDebug.addTag(ACTION_CANCEL to CHECKOUT.actionName)
            sender.cancelActionWithError(DISPLAY_PRODUCTS_BY_SEARCH.actionName, it.toString(), it)
        }
                ?: run {
                    tagDebug.addTag(ACTION_ABORT to CHECKOUT.actionName)
                    sender.abortAction(DISPLAY_PRODUCTS_BY_SEARCH.actionName)
                }
    }

    fun reportErrorDisplayProductsBySearch(tagError: TagError): Int? {
        tagDebug.addTag(ACTION_ERROR to CHECKOUT.actionName)
        return sender.reportError(DISPLAY_PRODUCTS_BY_SEARCH.actionName, tagError.name)
    }

    fun launchDisplayProductsByCategory() {
        tagDebug.addTag(ACTION_ENTER to CHECKOUT.actionName)
        return sender.enterAction(DISPLAY_PRODUCTS_BY_CATEGORY.actionName)
    }

    fun finishDisplayProductsByCategory() {
        tagDebug.addTag(ACTION_LEAVE to CHECKOUT.actionName)
        return sender.leaveAction(DISPLAY_PRODUCTS_BY_CATEGORY.actionName)
    }

    fun cancelDisplayProductsByCategory(throwable: Throwable?) {
        return throwable?.let {
            tagDebug.addTag(ACTION_CANCEL to CHECKOUT.actionName)
            sender.cancelActionWithError(DISPLAY_PRODUCTS_BY_CATEGORY.actionName, it.toString(), it)
        }
                ?: run {
                    tagDebug.addTag(ACTION_ABORT to CHECKOUT.actionName)
                    sender.abortAction(DISPLAY_PRODUCTS_BY_CATEGORY.actionName)
                }
    }

    fun reportErrorDisplayProductsByCategory(tagError: TagError): Int? {
        tagDebug.addTag(ACTION_ERROR to CHECKOUT.actionName)
        return sender.reportError(DISPLAY_PRODUCTS_BY_CATEGORY.actionName, tagError.name)
    }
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