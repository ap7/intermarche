package com.intermarche.moninter.uitests.utils

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import java.util.concurrent.TimeUnit
import org.junit.rules.Timeout
import org.junit.runners.model.MultipleFailureException
import org.junit.runners.model.Statement
import org.junit.runners.model.TestTimedOutException

/**
 * JUnit Timeout Rule, which  press the Android Home button if the timeout occurs.
 */
class BackToHomeTimeout(timeoutSeconds: Long) : Timeout(timeoutSeconds, TimeUnit.SECONDS) {

    private fun backToHome() {
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        device.pressHome()
    }

    override fun createFailOnTimeoutStatement(statement: Statement?): Statement {
        return try {
            super.createFailOnTimeoutStatement(statement)
        } catch (tto: TestTimedOutException) {
            backToHome()
            throw tto
        } catch (multiple: MultipleFailureException) {
            if (multiple.failures.any { it is TestTimedOutException }) {
                backToHome()
            }
            throw multiple
        }
    }
}
