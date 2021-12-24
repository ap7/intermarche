package com.intermarche.moninter.utils

import android.net.Uri
import android.webkit.URLUtil

fun Uri.checkIsUrl() = URLUtil.isValidUrl(this.toString())
