package com.intermarche.moninter.ui.shared.entities

import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import java.io.Serializable

inline fun <reified T : Parcelable> Intent.parcelable(key: String): T? =
    @Suppress("DEPRECATION")
    getParcelableExtra(key)
        as? T

inline fun <reified T : Parcelable> Bundle.parcelable(key: String): T? =
    @Suppress("DEPRECATION")
    getParcelable(key)
        as? T

inline fun <reified T : Serializable> Intent.serializable(key: String): T? =
    @Suppress("DEPRECATION")
    getSerializableExtra(key)
        as? T
