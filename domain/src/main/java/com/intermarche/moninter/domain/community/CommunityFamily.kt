package com.intermarche.moninter.domain.community

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
data class CommunityRequest(
    val communityType: String,
    val type: String,
    val children: List<CommunityFamilyChild>? = null,
    val infant: CommunityBaby? = null,
)

@Parcelize
@Keep
data class CommunityFamilyChild(
    val firstName: String,
    val lastName: String,
    val birthDate: String?,
    val dueDate: String? = null,
) : Parcelable

@Parcelize
@Keep
data class CommunityBaby(
    val firstName: String,
    val dueDate: String,
    val birthDate: String,
) : Parcelable

@Keep
data class CommunityResponse(
    val customerId: String,
    val loyaltyCardId: String,
    val status: String,
    val communityType: String,
    val type: String,
)
