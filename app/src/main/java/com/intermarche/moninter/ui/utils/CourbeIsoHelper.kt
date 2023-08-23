package com.intermarche.moninter.ui.utils

import android.net.Uri

object CourbeIsoHelper {

    private const val COURBE_ISO_APP_SOURCE = "app"
    private const val COURBE_ISO_ANDROID_OS = "android"
    private const val COURBE_ISO_SOURCE = "source"
    private const val COURBE_ISO_OS = "os"
    private const val COURBE_ISO_STREET_NAME = "streetName"
    private const val COURBE_ISO_ZIPCODE = "zipCode"
    private const val COURBE_ISO_CITY = "city"

    fun buildCourbeIsoGeolocationMapUri(
        path: String,
        address: String,
        zipCode: String,
        city: String?,
    ) =
        Uri.Builder()
            .encodedPath(path)
            .appendQueryParameter(COURBE_ISO_SOURCE, COURBE_ISO_APP_SOURCE)
            .appendQueryParameter(COURBE_ISO_OS, COURBE_ISO_ANDROID_OS)
            .appendQueryParameter(COURBE_ISO_STREET_NAME, address)
            .appendQueryParameter(COURBE_ISO_ZIPCODE, zipCode)
            .appendQueryParameter(COURBE_ISO_CITY, city.orEmpty())
            .build().toString()
}
