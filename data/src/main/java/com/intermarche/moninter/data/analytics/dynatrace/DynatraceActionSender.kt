package com.intermarche.moninter.data.analytics.dynatrace

import com.dynatrace.android.agent.DTXAction
import com.dynatrace.android.agent.Dynatrace


class DynatraceActionSender {

    private var currentActionList: LinkedHashMap<String, DTXAction> = LinkedHashMap()


    /**
     * Create a Dynatrace action
     */
    fun enterAction(actionName: String) {
        val action: DTXAction = Dynatrace.enterAction(actionName)
        currentActionList.set(actionName, action)
    }

    /**
     * Leave a dynatrace Action
     */
    fun leaveAction(actionName: String) {
        val action: DTXAction? = currentActionList[actionName]
        action?.leaveAction()
        currentActionList.remove(actionName)

    }

    /**
     * Cancel the action withError
     */
    fun leaveActionWithError(actionName: String, errorTrace: String, e: Throwable) {
        val action: DTXAction? = currentActionList[actionName]
        action?.reportError(errorTrace, e)
        action?.leaveAction()
        currentActionList.remove(actionName)
    }

    fun flushCurrentActions() {
        for ((_, dtxAction) in currentActionList) {
            dtxAction.leaveAction()
        }
        currentActionList = LinkedHashMap()
    }

}