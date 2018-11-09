package com.intermarche.moninter.data.feedback

import android.content.Context
import com.apptentive.android.sdk.Apptentive
import com.intermarche.moninter.domain.feedback.FeedbackManager
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.toDate
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm.HS512
import io.jsonwebtoken.security.Keys
import timber.log.Timber
import java.util.Date

class ApptentiveFeedbackManager(context: Context, private val apptentiveJwtSecret: String) : FeedbackManager {

    private val prefs = context.getSharedPreferences("APPTENTIVE_CONFIG", Context.MODE_PRIVATE)

    override fun login(accountId: String) {
        val jwt = getLocalJwt(accountId) ?: makeJWT(accountId)

        Apptentive.login(jwt, object : Apptentive.LoginCallback {
            override fun onLoginFail(errorMessage: String?) {
                Timber.e("Apptentive Login failed : $errorMessage")
                prefs.edit().clear().apply()
                Timber.e("Apptentive local JWT was deleted because login failed.")
            }

            override fun onLoginFinish() {
                Timber.i("Apptentive login succeeded !")
                prefs.edit().putString(accountId, jwt).apply()
            }
        })
    }

    private fun getLocalJwt(accountId: String) = prefs.getString(accountId, null)

    private fun makeJWT(accountId: String): String = Jwts.builder()
            .setSubject(accountId)
            .setIssuedAt(Date())
            .setExpiration(now().plusYears(1).toDate())
            .setHeaderParam("typ", "JWT")
            .signWith(Keys.hmacShaKeyFor(apptentiveJwtSecret.leftPadTo(128).hexToByteArray()), HS512)
            .compact()

    override fun logout() {
        prefs.edit().clear().apply()
        Apptentive.logout()
    }
}

/* *********************************************
 * Hash utils (hopefully won't be used elsewhere)
 * *********************************************/

private fun String.leftPadTo(requestedLength: Int): String =
        if (length >= requestedLength)
            this
        else
            CharArray(requestedLength - length) { '0' }.joinToString(separator = "") + this

private fun String.hexToByteArray(): ByteArray = this.toUpperCase().toCharArray().run { ByteArray(this.size / 2) { "${this[it * 2]}${this[it * 2 + 1]}".toInt(16).toByte() } }


