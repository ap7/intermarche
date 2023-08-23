package com.intermarche.moninter.data.network.remoteconfig.remoteonboardings

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.OnboardingTemplates
import org.threeten.bp.LocalDateTime

@Keep
data class OnboardingTemplatesJson(
    @SerializedName("install") val installTemplates: OnboardingPagesJson?,
    @SerializedName("update") val updateTemplates: OnboardingPagesJson?,
) {
    fun toDomain() = OnboardingTemplates(
        installTemplates = installTemplates?.toDomain() ?: OnboardingTemplates.OnboardingPages(
            emptyList(),
            null,
        ),
        updateTemplates = updateTemplates?.toDomain() ?: OnboardingTemplates.OnboardingPages(
            emptyList(),
            null,
        ),
    )

    @Keep
    data class OnboardingPagesJson(
        @SerializedName("pages") val templates: List<PageTemplateJson>?,
        @SerializedName("targetVersion") val targetVersion: String? = null,
    ) {
        fun toDomain() = OnboardingTemplates.OnboardingPages(
            templates = templates?.mapNotNull { it.toDomain() }

                ?.sortedBy { it.rank } ?: emptyList(),
            targetVersion = targetVersion,
        )
    }

    @Keep
    data class PageTemplateJson(
        @SerializedName("id") val id: String?,
        @SerializedName("title") val title: String?,
        @SerializedName("image") val image: String?,
        @SerializedName("description") val description: String?,
        @SerializedName("ga_key_android") val gaScreenName: String? = null,
        @SerializedName("isDelayedDisplay") val isDelayedDisplay: Boolean?,
        @SerializedName("rank") val rank: Int?,
        @SerializedName("storeIdCondition") val storeIdCondition: String? = null,
        @SerializedName("cta") val firstCta: PageButtonJson? = null,
        @SerializedName("second_cta") val secondCta: PageButtonJson? = null,
        @SerializedName("displayRules") val displayRules: DisplayRuleJson? = null,
    ) {
        fun toDomain() = if (
            id != null &&
            title != null &&
            image != null &&
            description != null &&
            rank != null
        ) {
            OnboardingTemplates.PageTemplate(
                id = id,
                title = title,
                image = image,
                description = description,
                gaScreenName = gaScreenName,
                isDelayedDisplay = isDelayedDisplay ?: false,
                rank = rank,
                storeIdCondition = storeIdCondition,
                firstCta = firstCta?.toDomain(),
                secondCta = secondCta?.toDomain(),
                displayRules = displayRules?.toDomain(),
            )
        } else {
            null
        }
    }

    @Keep
    data class PageButtonJson(
        @SerializedName("label") val label: String?,
        @SerializedName("action") val action: String?,
    ) {
        fun toDomain() = if (label != null) {
            OnboardingTemplates.PageButton(label = label, deeplink = action)
        } else {
            null
        }
    }

    @Keep
    data class DisplayRuleJson(
        @SerializedName("type") val type: String?,
        @SerializedName("value") val value: String?,
    ) {
        fun toDomain() = when (type) {
            "date" -> LocalDateTime.parse(value)?.let { OnboardingTemplates.DisplayRuleDate(it) }
            "FF" -> value?.let { OnboardingTemplates.DisplayRuleFeatureFlipping(it) }
            else -> null
        }
    }
}
