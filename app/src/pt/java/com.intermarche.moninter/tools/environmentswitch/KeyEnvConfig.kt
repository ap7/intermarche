package com.intermarche.moninter.tools.environmentswitch

class KeyEnvConfig private constructor(
    val recaptchaEnterpriseKey: String,
) {
    companion object {
        val QA = KeyEnvConfig(
            recaptchaEnterpriseKey = "6Ld2DhgmAAAAAIfwHe3-SjDWS4lmI-Iz2Go8qGcP",
        )

        val INTEG = KeyEnvConfig(
            recaptchaEnterpriseKey = "6LeB__0lAAAAAONPZyAKNLvJCOcmlqAJdpEyzpxR",
        )

        val PREPROD = KeyEnvConfig(
            recaptchaEnterpriseKey = "6Lcj_hcmAAAAAHoVQt9RCgecYycv4ZIqnc-HRQxi",
        )

        val HOMOLOGATION = KeyEnvConfig(
            recaptchaEnterpriseKey = "6LfT9RcmAAAAAAqyAS984autOWB4p7fyK_7-sttv",
        )

        val HOMOLOGATION_EXTERNAL = KeyEnvConfig(
            recaptchaEnterpriseKey = "6LfT9RcmAAAAAAqyAS984autOWB4p7fyK_7-sttv",
        )

        val POSTPROD = KeyEnvConfig(
            recaptchaEnterpriseKey = "6Lcj_hcmAAAAAHoVQt9RCgecYycv4ZIqnc-HRQxi",
        )

        val PROD = KeyEnvConfig(
            recaptchaEnterpriseKey = "6LdupQwmAAAAACnOi5uMBps-3hCdgcyWbPeiHelH",
        )
    }
}
