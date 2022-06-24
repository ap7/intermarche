package com.intermarche.moninter.data.network.community

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.community.CommunityFamilyChild
import com.intermarche.moninter.domain.community.CommunityFamilyRequest
import com.intermarche.moninter.domain.community.CommunityFamilyResponse

data class CommunityFamilyRequestJson(
    @SerializedName("communityType") val communityType: String,
    @SerializedName("type") val type: String,
    @SerializedName("children") val children: List<CommunityFamilyChildJson>,
)

data class CommunityFamilyChildJson(
    @SerializedName("firstname") val firstName: String,
    @SerializedName("lastname") val lastName: String,
    @SerializedName("birthDate") val birthDate: String,
)

data class CommunityFamilyResponseJson(
    @SerializedName("customerId") val customerId: String,
    @SerializedName("loyaltyCardId") val loyaltyCardId: String,
    @SerializedName("status") val status: String,
    @SerializedName("communityType") val communityType: String,
    @SerializedName("type") val type: String
)

fun CommunityFamilyChild.toData(): CommunityFamilyChildJson {
    return CommunityFamilyChildJson(
        firstName,
        lastName,
        birthDate,
    )
}

fun CommunityFamilyRequest.toData(): CommunityFamilyRequestJson {
    return CommunityFamilyRequestJson(
        communityType,
        type,
        children.map { it.toData() },
    )
}

fun CommunityFamilyResponseJson.toDomain(): CommunityFamilyResponse {
    return CommunityFamilyResponse(customerId, loyaltyCardId, status, communityType, type)
}
