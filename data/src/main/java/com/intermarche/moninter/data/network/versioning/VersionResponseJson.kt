package com.intermarche.moninter.data.network.versioning

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class VersionResponseJson(@SerializedName("application") val application: ApplicationJson) {

    @Keep
    data class ApplicationJson(
        @SerializedName("applicationName") val name: String?,
        @SerializedName("lastAvailableVersion") val lastAvailableVersion: String?,
        @SerializedName("lastAvailableVersionUrl") val lastAvailableVersionUrl: String,
        @SerializedName("status") val status: String,
        @SerializedName("version") val installedVersion: String?,
        @SerializedName("update") val update: UpdateJson?,
    ) {

        @Keep
        data class UpdateJson(
            @SerializedName("title") val title: String,
            @SerializedName("message") val message: String,
        )
    }
}
