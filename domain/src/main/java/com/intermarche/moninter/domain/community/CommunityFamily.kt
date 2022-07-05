package com.intermarche.moninter.domain.community

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class CommunityRequest(
    val communityType: String,
    val type: String,
    val children: List<CommunityFamilyChild>? = null,
    val infant: CommunityBaby? = null,
)

@Parcelize
data class CommunityFamilyChild(
    val firstName: String,
    val lastName: String,
    val birthDate: String
) : Parcelable

@Parcelize
data class CommunityBaby(
    val firstName: String,
    val dueDate: String,
    val birthDate: String
) : Parcelable

data class CommunityResponse(
    val customerId: String,
    val loyaltyCardId: String,
    val status: String,
    val communityType: String,
    val type: String
)
