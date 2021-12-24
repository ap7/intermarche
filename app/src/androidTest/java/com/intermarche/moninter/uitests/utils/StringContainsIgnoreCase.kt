package com.intermarche.moninter.uitests.utils

import org.hamcrest.core.StringContains

class StringContainsIgnoreCase(substring: String) : StringContains(substring.toLowerCase()) {
    override fun evalSubstringOf(s: String?): Boolean {
        return super.evalSubstringOf(s?.toLowerCase())
    }
}
