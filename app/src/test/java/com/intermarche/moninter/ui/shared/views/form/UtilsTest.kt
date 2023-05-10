package com.intermarche.moninter.ui.shared.views.form

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UtilsTest {
    @Test
    fun testValidateWithLhunAlgorithm() {
        assertTrue(validateWithLhunAlgorithm("4929939187355598"))
        assertTrue(validateWithLhunAlgorithm("4485383550284604"))
        assertTrue(validateWithLhunAlgorithm("5454422955385717"))
        assertTrue(validateWithLhunAlgorithm("5582087594680466"))
        assertTrue(validateWithLhunAlgorithm("6011574229193527"))
        assertTrue(validateWithLhunAlgorithm("6011908281701522"))

        assertFalse(validateWithLhunAlgorithm("5454452295585717"))
        assertFalse(validateWithLhunAlgorithm("6011574229193127"))
        assertFalse(validateWithLhunAlgorithm("4242424242424243"))
        assertFalse(validateWithLhunAlgorithm("6031908281701522"))
        assertFalse(validateWithLhunAlgorithm("4242424242424245"))
        assertFalse(validateWithLhunAlgorithm("4242424242424246"))
    }
}
