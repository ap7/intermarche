package com.intermarche.moninter.domain.remoteconfig.onboardingtemplates

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import kotlinx.parcelize.Parcelize
import org.threeten.bp.LocalDateTime

@Parcelize
@Keep
data class OnboardingTemplates(
    val installTemplates: OnboardingPages,
    val updateTemplates: OnboardingPages
) : Parcelable {

    companion object {
        const val BAG_MANAGEMENT_TEMPLATE_ID = "consigne_sac"
        const val STICKERS_TEMPLATE_ID = "op_vignette"
    }

    @Parcelize
    @Keep
    data class OnboardingPages(
        val templates: List<PageTemplate>,
        val targetVersion: String? = null
    ) : Parcelable

    @Parcelize
    @Keep
    data class PageTemplate(
        val id: String,
        val title: String,
        val image: String,
        val description: String,
        val gaScreenName: String? = null,
        val isDelayedDisplay: Boolean,
        val storeIdCondition: String? = null,
        val rank: Int,
        val firstCta: PageButton? = null,
        val secondCta: PageButton? = null,
        val displayRules: DisplayRule? = null
    ) : Parcelable

    @Parcelize
    @Keep
    data class PageButton(
        val label: String,
        val deeplink: String?
    ) : Parcelable

    @Keep
    sealed class DisplayRule : Parcelable {
        abstract fun isFullFiled(): Boolean
    }

    @Parcelize
    @Keep
    data class DisplayRuleDate(val startDate: LocalDateTime) : DisplayRule() {
        override fun isFullFiled() = LocalDateTime.now().isAfter(startDate)
    }

    @Parcelize
    @Keep
    data class DisplayRuleFeatureFlipping(val ffKey: String) : DisplayRule() {
        override fun isFullFiled() = FeatureFlippingLocal.isFeatureActivated(ffKey)
    }
}
