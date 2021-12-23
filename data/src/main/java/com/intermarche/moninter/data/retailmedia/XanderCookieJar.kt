package com.intermarche.moninter.data.retailmedia

import android.webkit.CookieManager
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import timber.log.Timber

class XanderCookieJar : CookieJar {
    companion object {
        private const val COOKIE_XANDER_KEY = "uuid2"
    }

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val urlString = url.toString()

        cookies.filter { it.name == COOKIE_XANDER_KEY }.forEach { cookie ->
            try {
                val webCookieManager = CookieManager.getInstance()
                webCookieManager.setCookie(urlString, cookie.toString())
                webCookieManager.flush()
            } catch (e: Exception) {
                Timber.e("Unable to save cookie $e")
            }
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        return try {
            val webCookieManager = CookieManager.getInstance()
            val cookie: String? = webCookieManager.getCookie(url.toString())

            if (cookie.isNullOrBlank()) {
                listOf<Cookie>()
            } else {
                cookie.split(";").mapNotNull { Cookie.parse(url, it) }.toList()
            }
        } catch (e: Exception) {
            Timber.e("unable to load cookie $e")
            listOf<Cookie>()
        }

    }

}
