package com.intermarche.moninter.domain.product

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class AdditiveDetail(
        val name: AdditiveDetailName?,
        val type: AdditiveDetailType?,
        val level: AdditiveDetailLevel?,
        val sources: List<AdditiveDetailSource>?) : Parcelable

@Parcelize
data class AdditiveDetailName(val key: String, val display: String,
                              val code: String, val description: String) : Parcelable

@Parcelize
data class AdditiveDetailType(val key: String, val displayGroup: String,
                              val display: String, val description: String,
                              val image: String) : Parcelable

@Parcelize
data class AdditiveDetailLevel(val key: String, val display: String) : Parcelable, Comparable<AdditiveDetailLevel> {
    override fun compareTo(other: AdditiveDetailLevel): Int {
        val currentLevel = getLevelPriority()
        val compareLevel = other.getLevelPriority()

        // 0 equals
        // -1 less (better additive)
        // 1 more (worse additive)
        return when {
            currentLevel == compareLevel -> 0
            currentLevel > compareLevel -> -1
            else -> 1
        }
    }
}

fun AdditiveDetailLevel.getLevelPriority(): Int {
    return when (key) {
        "high" -> 4
        "moderate" -> 3
        "low" -> 2
        else -> 1
    }
}

@Parcelize
data class AdditiveDetailSource(val title: String, val author: String,
                                val publisher: String, val year: String) : Parcelable
