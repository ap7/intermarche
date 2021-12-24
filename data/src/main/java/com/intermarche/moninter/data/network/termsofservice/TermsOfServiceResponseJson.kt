package com.intermarche.moninter.data.network.termsofservice

import com.google.gson.annotations.SerializedName

data class TermsOfServiceResponseJson(@SerializedName("cgu") val termsOfService: TermsOfServiceJson) {
    data class TermsOfServiceJson(
        @SerializedName("text") val termsOfServiceRaw: String,
        @SerializedName("version") val versionTermsOfService: String?,
        @SerializedName("code") val codeTermsOfService: String?
    )
}
