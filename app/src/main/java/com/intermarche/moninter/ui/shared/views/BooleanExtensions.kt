package com.intermarche.moninter.ui.shared.views

fun Boolean.toFr(): String {
    return if (this) "oui" else "non"
}

fun Boolean.toOpt(): String {
    return if (this) "optout" else "optin"
}
