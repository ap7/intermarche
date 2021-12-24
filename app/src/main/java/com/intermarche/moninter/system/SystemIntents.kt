package com.intermarche.moninter.system

import android.content.Intent
import android.net.Uri

fun createDialerIntent(phoneNumber: String) =
    Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phoneNumber))

fun createIntent(url: String) = Intent(Intent.ACTION_VIEW, Uri.parse(url))

fun createFileChooserIntent() = Intent(Intent.ACTION_GET_CONTENT).apply {
    type = "*/*"
}
