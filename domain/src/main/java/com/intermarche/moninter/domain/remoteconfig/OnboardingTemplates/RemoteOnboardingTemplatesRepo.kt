package com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import io.reactivex.Single
import kotlinx.android.parcel.Parcelize

interface RemoteOnboardingTemplatesRepo {
    fun fetchRemoteOnboardingTemplates(): Single<OnboardingTemplates>
}

@Parcelize
data class OnboardingTemplates(
        @SerializedName("install") val installTemplates: OnboardingPages,
        @SerializedName("update") val updateTemplates: OnboardingPages
) : Parcelable {

    companion object {
        const val BAG_MANAGEMENT_TEMPLATE_ID = "consigne_sac"
    }

    @Parcelize
    data class OnboardingPages(
            @SerializedName("pages") val templates: List<PageTemplate>,
            @SerializedName("targetVersion") val targetVersion: String? = null
    ) : Parcelable

    @Parcelize
    data class PageTemplate(
            @SerializedName("id") val id: String,
            @SerializedName("title") val title: String,
            @SerializedName("image") val image: String,
            @SerializedName("description") val description: String,
            @SerializedName("ga_key_android") val gaScreenName : String? = null,
            @SerializedName("isDelayedDisplay") val isDelayedDisplay: Boolean,
            @SerializedName("rank") val rank: Int,
            @SerializedName("cta") val firstCta: PageButton? = null,
            @SerializedName("second_cta") val secondCta: PageButton? = null
    ) : Parcelable

    @Parcelize
    data class PageButton(
            @SerializedName("label") val label: String,
            @SerializedName("action") val deeplink: String?
    ) : Parcelable
}

fun OnboardingTemplates.getInstallTemplates() = this.installTemplates.templates.filter { !it.isDelayedDisplay }.sortedBy { it.rank }
fun OnboardingTemplates.getUpdateTemplates() = this.updateTemplates.templates.filter { !it.isDelayedDisplay }.sortedBy { it.rank }