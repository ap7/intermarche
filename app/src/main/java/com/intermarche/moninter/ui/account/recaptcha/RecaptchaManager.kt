package com.intermarche.moninter.ui.account.recaptcha

import androidx.fragment.app.FragmentActivity
import proguard.annotation.Keep

interface RecaptchaManager {
    fun checkCaptcha(
        activity: FragmentActivity,
        captchaKey: String,
        captchaLog: CaptchaLog,
        actionAfterRecaptcha: (String?) -> Unit,
        onErrorAction: () -> Unit,
    )

    @Keep
    enum class CaptchaLog(val value: String) {
        SIGNUP("signup_android"), VERIFY_EMAIL("verifEmail_android")
    }
}
