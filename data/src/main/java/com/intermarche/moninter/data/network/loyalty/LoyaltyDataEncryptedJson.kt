package com.intermarche.moninter.data.network.loyalty

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.loyalty.LoyaltyDataEncrypted

@Keep
data class LoyaltyDataEncryptedJson(
    @SerializedName("encryptedLoyaltyCard") val encryptedLoyaltyCard: String?,
    @SerializedName("encryptedEmail") val encryptedEmail: String?,
    @SerializedName("encryptedFirstname") val encryptedFirstName: String?,
)

fun LoyaltyDataEncryptedJson.toDomain(): LoyaltyDataEncrypted? {
    return if (encryptedLoyaltyCard.isNullOrBlank() ||
        encryptedFirstName.isNullOrBlank() ||
        encryptedEmail.isNullOrBlank()
    ) {
        null
    } else {
        LoyaltyDataEncrypted(encryptedLoyaltyCard, encryptedEmail, encryptedFirstName)
    }
}
