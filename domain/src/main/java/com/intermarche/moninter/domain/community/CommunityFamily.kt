package com.intermarche.moninter.domain.community

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class CommunityFamilyRequest(
    val communityType: String,
    val type: String,
    val children: List<CommunityFamilyChild>,
)

@Parcelize
data class CommunityFamilyChild(
    val firstName: String,
    val lastName: String,
    val birthDate: String
) : Parcelable

data class CommunityFamilyResponse(
    val customerId: String,
    val loyaltyCardId: String,
    val status: String,
    val communityType: String,
    val type: String
)
