package com.intermarche.moninter.utils

import com.intermarche.moninter.BuildConfig

fun countNumberOfPages(numberOfObjects: Int, pageMaximumSize: Int): Int {
    return ((numberOfObjects / pageMaximumSize) + (if (numberOfObjects % pageMaximumSize == 0) 0 else 1))
}

fun formatCDNImageUrl(cdnRepo: String, path: String?): String? {
    return if (!path.isNullOrBlank()) {
        "${BuildConfig.CDN_URL}${cdnRepo}$path.png"
    } else {
        null
    }
}
