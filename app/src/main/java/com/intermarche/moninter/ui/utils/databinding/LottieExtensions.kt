package com.intermarche.moninter.ui.utils.databinding

import android.view.View
import androidx.databinding.BindingAdapter
import com.airbnb.lottie.LottieAnimationView

@BindingAdapter("startAnimation", requireAll = false)
fun startAnimation(view: LottieAnimationView, startAnimation: Boolean?) {
    if (startAnimation == true) {
        view.visibility = View.VISIBLE
        view.playAnimation()
    } else {
        view.visibility = View.GONE
    }
}
