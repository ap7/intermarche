package com.intermarche.moninter.data.util

import com.imangazaliev.slugify.Slugify

/***
 * Format text with Slugify
 *
 * https://github.com/ImangazalievM/Slugify
 */
private val slugifier = Slugify().apply {
    withLowerCase(true)
    withUnderscoreSeparator(true)
    withCustomReplacement("'", "")
}

fun String.toSlugify(checkForGa: Boolean = true): String = if (checkForGa) {
    if (this.contains("::")) {
        this
    } else slugifier.slugify(this)
} else slugifier.slugify(this)
