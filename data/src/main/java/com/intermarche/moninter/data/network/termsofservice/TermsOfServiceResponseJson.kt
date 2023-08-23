package com.intermarche.moninter.data.network.termsofservice

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class TermsOfServiceResponseJson(
    @SerializedName("cgu") val termsOfService: TermsOfServiceJson,
) {
    @Keep
    data class TermsOfServiceJson(
        @SerializedName("text") val termsOfServiceRaw: String,
        @SerializedName("version") val versionTermsOfService: String?,
        @SerializedName("code") val codeTermsOfService: String?,
    )
}
