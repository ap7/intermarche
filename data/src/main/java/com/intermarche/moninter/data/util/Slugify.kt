package com.intermarche.moninter.data.util

import com.imangazaliev.slugify.Slugify


private val slugifier = Slugify().apply {
    withLowerCase(true)
    withUnderscoreSeparator(true)
    withCustomReplacement("'", "")
}


fun String.toSlugify(): String = slugifier.slugify(this)
