package com.intermarche.moninter.data.network.account.newsletter

import android.content.Context
import com.intermarche.moninter.domain.account.NewsletterOption
import com.intermarche.moninter.domain.account.NewsletterOptions
import com.intermarche.moninter.domain.utils.buildGson

class LocalNewsletterOptionsStorage(context: Context) {

    companion object {
        private const val SP_NAME = "NEWSLETTER_OPTIONS"
        private const val HAS_DATA = "HAS_DATA"
        private const val DRIVE_INFO = "DRIVE_INFO"
        private const val PROMO_INFO = "PROMO_INFO"
        private const val FID_INFO = "FID_INFO"
        private const val STORE_NEWS = "STORE_NEWS"
    }

    private val prefs = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE)

    var localOptions: NewsletterOptions?
        get() {
            if (!prefs.getBoolean(HAS_DATA, false)) return null

            return NewsletterOptions(
                    driveInfo = opt(DRIVE_INFO),
                    promo = opt(PROMO_INFO),
                    fid = opt(FID_INFO),
                    storeNews = opt(STORE_NEWS)
            )
        }
        set(value) {
            if (value == null) {
                prefs.edit().clear().apply()
                return
            }
            prefs.edit().clear().apply {
                value.fid?.let { putString(FID_INFO, buildGson().toJson(it)) }
                value.promo?.let { putString(PROMO_INFO, buildGson().toJson(it)) }
                value.driveInfo?.let { putString(DRIVE_INFO, buildGson().toJson(it)) }
                value.storeNews?.let { putString(STORE_NEWS, buildGson().toJson(it)) }

                putBoolean(HAS_DATA, true)
                apply()
            }
        }

    private fun opt(opt: String): NewsletterOption? = if (prefs.contains(opt)) {
        try {
            buildGson().fromJson(prefs.getString(opt, ""), NewsletterOption::class.java)
        } catch (e: Exception) {
            null
        }
    } else {
        null
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

}
