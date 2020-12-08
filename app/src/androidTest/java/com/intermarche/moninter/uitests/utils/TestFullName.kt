package com.intermarche.moninter.uitests.utils

import org.junit.rules.TestWatcher
import org.junit.runner.Description


/**
 * The TestFullName Rule makes the current test name available inside test methods, with it's test
 * class name.
 */
class TestFullName : TestWatcher() {
    /**
     * @return the name of the currently-running test method
     */
    var methodName: String? = null
        private set

    var className: String? = null
        private set

    override fun starting(d: Description) {
        methodName = d.methodName
        className = d.testClass.simpleName
    }

    fun fullName(): String = "$className.$methodName"
}
