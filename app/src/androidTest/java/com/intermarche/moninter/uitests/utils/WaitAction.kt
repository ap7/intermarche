package com.intermarche.moninter.uitests.utils

import android.view.View
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import org.hamcrest.CoreMatchers.anything
import org.hamcrest.Matcher
import java.util.concurrent.TimeoutException


const val DEFAULT_TIMEOUT = 10000L

class WaitAction(private val condition: Matcher<View>, private val timeoutMs: Long): ViewAction {

    override fun getConstraints(): Matcher<View> {
        return anything() as Matcher<View>
    }

    override fun getDescription(): String {
        return "wait"
    }

    override fun perform(controller: UiController, view: View) {
        controller.loopMainThreadUntilIdle()
        val startTime = System.currentTimeMillis()
        val endTime = startTime + timeoutMs

        while (System.currentTimeMillis() < endTime) {
            if (condition.matches(view)) {
                return
            }

            controller.loopMainThreadForAtLeast(100);
        }

        // Timeout.
        throw TimeoutException()
    }

    companion object {
        fun waitFor(condition: Matcher<View>, timeoutMs: Long = DEFAULT_TIMEOUT): ViewAction {
            return WaitAction(condition, timeoutMs)
        }
    }
}
