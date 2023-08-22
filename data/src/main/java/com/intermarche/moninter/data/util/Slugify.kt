package com.intermarche.moninter.data.util

import java.text.Normalizer
import java.util.Locale

/***
 * Format text with Slugify
 *
 *
 */

fun String.toSlugify(checkForGa: Boolean = true): String = if (checkForGa) {
    if (this.contains("::")) {
        this
    } else {
        this.slugify()
    }
} else {
    this.slugify()
}

private fun String.slugify(replacement: String = "_", locale: Locale = Locale.getDefault()) =
    Normalizer
        .normalize(this, Normalizer.Form.NFD)
        .replace("[^\\p{ASCII}]".toRegex(), "")
        .replace("[^a-zA-Z0-9_\\s]+".toRegex(), "").trim()
        .replace("\\s+".toRegex(), replacement)
        .replace("'", "")
        .lowercase(locale = locale)
