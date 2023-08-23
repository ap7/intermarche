package com.intermarche.moninter.ui.onboarding

import android.os.Parcelable
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.OnboardingTemplates
import kotlinx.android.parcel.Parcelize

@Parcelize
class OnBoardingFragmentViewHolder(
    val imageUrl: String,
    val title: String,
    val description: String,
    val firstCta: OnboardingTemplates.PageButton?,
    val secondCta: OnboardingTemplates.PageButton?,
    val isNewFeatureBannerVisible: Boolean = false,
) : Parcelable
