package com.intermarche.moninter.utils

import org.junit.Assume.assumeFalse

/**
 * Invoke it inside a test ([org.junit.Before]) to ignore the test on Windows platform
 */
fun ignoreOnWindows() {
    assumeFalse(System.getProperty("os.name").startsWith("Windows"))
}
