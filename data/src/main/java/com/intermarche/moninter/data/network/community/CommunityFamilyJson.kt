package com.intermarche.moninter.data.network.community

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.community.CommunityBaby
import com.intermarche.moninter.domain.community.CommunityFamilyChild
import com.intermarche.moninter.domain.community.CommunityRequest
import com.intermarche.moninter.domain.community.CommunityResponse

@Keep
data class CommunityFamilyRequestJson(
    @SerializedName("communityType") val communityType: String,
    @SerializedName("type") val type: String,
    @SerializedName("children") val children: List<CommunityFamilyChildJson>?,
    @SerializedName("infant") val infant: CommunityBabyJson?,
)

@Keep
data class CommunityFamilyChildJson(
    @SerializedName("firstName") val firstName: String,
    @SerializedName("lastName") val lastName: String,
    @SerializedName("birthdate") val birthDate: String,
)

@Keep
data class CommunityBabyJson(
    @SerializedName("firstName") val firstName: String,
    @SerializedName("dueDate") val dueDate: String,
    @SerializedName("birthdate") val birthDate: String,
)

@Keep
data class CommunityFamilyResponseJson(
    @SerializedName("customerId") val customerId: String,
    @SerializedName("loyaltyCardId") val loyaltyCardId: String,
    @SerializedName("status") val status: String,
    @SerializedName("communityType") val communityType: String,
    @SerializedName("type") val type: String,
)

fun CommunityFamilyChild.toData(): CommunityFamilyChildJson {
    return CommunityFamilyChildJson(
        firstName,
        lastName,
        birthDate ?: "",
    )
}

fun CommunityBaby.toData(): CommunityBabyJson {
    return CommunityBabyJson(
        firstName,
        dueDate,
        birthDate,
    )
}

fun CommunityRequest.toData(): CommunityFamilyRequestJson {
    return CommunityFamilyRequestJson(
        communityType,
        type,
        children?.map { it.toData() },
        infant?.toData(),
    )
}

fun CommunityFamilyResponseJson.toDomain(): CommunityResponse {
    return CommunityResponse(customerId, loyaltyCardId, status, communityType, type)
}
