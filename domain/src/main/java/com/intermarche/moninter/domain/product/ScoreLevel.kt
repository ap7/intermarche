package com.intermarche.moninter.domain.product

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class ScoreLevel(
    var color: String?,
    val labelHeader: String?,
    val labelDescription: String?,
    val key: String?,
    val min: Int?,
    val max: Int?,
) : Parcelable

@Parcelize
@Keep
data class ScoreNutritionLevel(
    val key: String?,
    val color: String?,
    val labelHeader: String?,
    val labelDescription: String?,
) : Parcelable

@Keep
data class ScoreAdditiveLevel(
    val key: String?,
    val color: String?,
    val labelHeader: String?,
    val labelDescription: String?,
    val labelHeaderPlural: String?,
)

@Keep
data class ScoreLevelsContainer(
    val levels: List<ScoreLevel> = emptyList(),
    @SerializedName("chips") val nutritionLevels: List<ScoreNutritionLevel> = emptyList(),
    @SerializedName("additiveLevels") val additiveLevel: List<ScoreAdditiveLevel> = emptyList(),
)

@Keep
const val AVOIDABLE_KEY = "avoid"

fun ScoreLevel.isAvoidableLevel() = key.equals(AVOIDABLE_KEY, true)

@Parcelize
@Keep
data class QualityLabel(
    val key: Int,
    val display: String,
    val picto: String,
    val order: Int,
    val description: String?,
    val mainCtaText: String? = null,
    val secondaryCtaText: String? = null,
    val onMainCtaClicked: (() -> Unit)? = null,
    val onSecondaryClicked: (() -> Unit)? = null,
) : Parcelable

@Parcelize
@Keep
data class InnitLabelContainer(@SerializedName("labels") val labels: List<QualityLabel>) :
    Parcelable
