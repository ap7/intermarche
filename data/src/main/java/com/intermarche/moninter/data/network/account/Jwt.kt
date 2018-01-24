package com.intermarche.moninter.data.network.account

import android.util.Base64
import timber.log.Timber
import java.io.UnsupportedEncodingException
import java.nio.charset.Charset


@Throws(UnsupportedEncodingException::class)
internal fun String.decodeJwt(): String {
    val split = split("\\.".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
    Timber.d("JWT_DECODED Payload : ${getJson(split[1])}")
    return getJson(split[1])
}

@Throws(UnsupportedEncodingException::class)
private fun getJson(strEncoded: String): String {
    val decodedBytes = Base64.decode(strEncoded, Base64.URL_SAFE)
    return decodedBytes.toString(Charset.forName("UTF-8"))
}