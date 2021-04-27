package com.intermarche.moninter.ui.onboarding

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
open class OnBoardingFragmentViewModel(val image: Int, val title: Int, val text: Int) : Parcelable

@Parcelize
class OnBoardingUpdateFragmentViewModel(private val updateImage: Int, private val updateTitle: Int, private val updateText: Int,
                                        val lottieAnimation: Int? = null, val ctaText: Int? = null, val ctaDeeplink: Int? = null) :
        OnBoardingFragmentViewModel(updateImage, updateTitle, updateText)
