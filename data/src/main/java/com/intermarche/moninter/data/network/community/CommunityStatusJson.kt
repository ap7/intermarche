package com.intermarche.moninter.data.network.community

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.community.CommunitiesStatusResponse
import com.intermarche.moninter.domain.community.CommunityDetailChildrenResponse
import com.intermarche.moninter.domain.community.CommunityDetailsStatusResponse
import com.intermarche.moninter.domain.community.CommunityStatus
import com.intermarche.moninter.domain.community.CommunityStatusResponse
import com.intermarche.moninter.domain.community.CommunityType
import com.intermarche.moninter.utils.DateFormatter.communityDateFormatter
import com.intermarche.moninter.utils.toLocalDate

@Keep
data class CommunitiesStatusResponseJson(
    @SerializedName("customerId") val customerId: String?,
    @SerializedName("loyaltyCard") val loyaltyCard: String?,
    @SerializedName("communities") val communities: List<CommunityStatusResponseJson>?
)

@Keep
data class CommunityStatusResponseJson(
    @SerializedName("communityType") val communityType: String?,
    @SerializedName("status") val status: String?,
    @SerializedName("expirationDate") val expirationDate: String?,
    @SerializedName("communityDetails") val communityDetails: CommunityDetailsStatusResponseJson?
)

@Keep
data class CommunityDetailsStatusResponseJson(
    @SerializedName("infantFirstName") val infantFirstName: String?,
    @SerializedName("infantDueDate") val infantDueDate: String?,
    @SerializedName("children") val children: List<CommunityDetailChildrenResponseJson>?
)

@Keep
data class CommunityDetailChildrenResponseJson(
    @SerializedName("firstName") val firstName: String?,
    @SerializedName("lastName") val lastName: String?,
    @SerializedName("birthDate") val birthDate: String?
)

fun CommunitiesStatusResponseJson.toDomain() = kotlin.runCatching {
    CommunitiesStatusResponse(communities?.map { it.toDomain().getOrNull()!! } ?: emptyList())
}

fun CommunityStatusResponseJson.toDomain() = kotlin.runCatching {
    CommunityStatusResponse(
        CommunityType.valueOf(communityType!!),
        CommunityStatus.valueOf(status!!),
        expirationDate?.toLocalDate(communityDateFormatter)!!,
        communityDetails?.toDomain()?.getOrNull()!!
    )
}

fun CommunityDetailsStatusResponseJson.toDomain() = kotlin.runCatching {
    CommunityDetailsStatusResponse(
        infantFirstName,
        infantDueDate?.toLocalDate(communityDateFormatter),
        children?.mapNotNull { it.toDomain().getOrNull() }
    )
}

fun CommunityDetailChildrenResponseJson.toDomain() = kotlin.runCatching {
    CommunityDetailChildrenResponse(
        firstName!!,
        lastName!!,
        birthDate?.toLocalDate(communityDateFormatter)!!
    )
}
