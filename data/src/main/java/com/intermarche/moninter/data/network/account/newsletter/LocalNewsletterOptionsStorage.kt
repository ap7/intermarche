package com.intermarche.moninter.data.network.account.newsletter

import android.content.Context
import com.intermarche.moninter.domain.account.NewsletterOptions

class LocalNewsletterOptionsStorage(context: Context) {

    companion object {
        private const val SP_NAME = "NEWSLETTER_OPTIONS"
        private const val HAS_DATA = "HAS_DATA"
        private const val DRIVE_INFO = "DRIVE_INFO"
        private const val PROMO_INFO = "PROMO_INFO"
        private const val VOUCHER_INFO = "VOUCHER_INFO"
    }

    private val prefs = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE)

    var localOptions: NewsletterOptions?

        get() {
            if (!prefs.getBoolean(HAS_DATA, false)) return null

            return NewsletterOptions(
                    driveInfo = opt(DRIVE_INFO),
                    promo = opt(PROMO_INFO),
                    voucher = opt(VOUCHER_INFO)
            )
        }

        set(value) {
            if (value == null) {
                prefs.edit().clear().apply()
                return
            }
            prefs.edit().clear().apply {
                value.voucher?.let { putBoolean(VOUCHER_INFO, it) }
                value.promo?.let { putBoolean(PROMO_INFO, it) }
                value.driveInfo?.let { putBoolean(DRIVE_INFO, it) }
                putBoolean(HAS_DATA, true)
                apply()
            }
        }

    private fun opt(opt: String): Boolean? = if (prefs.contains(opt)) {
        prefs.getBoolean(opt, false)
    } else {
        null
    }

}
