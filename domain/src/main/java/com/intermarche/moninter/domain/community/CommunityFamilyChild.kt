package com.intermarche.moninter.domain.community

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CommunityFamilyChild(
    val firstName: String,
    val lastName: String,
    val birthDate: String
) : Parcelable
