package com.intermarche.moninter.data.analytics.trackers.dynatrace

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
        currentActionList[actionName]?.let { action ->
            action.leaveAction()
            currentActionList.remove(actionName)
        }


    }

    /**
     * Cancel the action withError
     */
    fun cancelActionWithError(actionName: String, errorTrace: String, e: Throwable) {
        currentActionList[actionName]?.let { action ->
            action.reportError(errorTrace, e)
            action.leaveAction()
            currentActionList.remove(actionName)
        }

    }

    /**
     * Cancel the action withError
     */
    fun cancelActionWithError(actionName: String, errorTrace: String, errorCode: Int = 0) {
        currentActionList[actionName]?.let { action ->
            action.reportError(errorTrace, errorCode)
            action.leaveAction()
            currentActionList.remove(actionName)
        }
    }


    /**
     * abort Action
     */
    fun abortAction(actionName: String) {
        currentActionList[actionName]?.let { action ->
            action.reportError("ABANDON", 2)
            action.leaveAction()
            currentActionList.remove(actionName)
        }
    }


    /**
     * report error for action without leaving action
     */
    fun reportError(actionName: String, errorName: String) = currentActionList[actionName]?.reportError(errorName, 2)


    /**
     * leave all actions that are still not left and delete from currentListAction
     */
    fun flushCurrentActions() {
        for ((_, dtxAction) in currentActionList) {
            dtxAction.leaveAction()
        }
        currentActionList.clear()
    }

}