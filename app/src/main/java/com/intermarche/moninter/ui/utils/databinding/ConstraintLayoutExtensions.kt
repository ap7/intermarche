package com.intermarche.moninter.ui.utils.databinding

import android.databinding.BindingAdapter
import android.databinding.BindingMethod
import android.databinding.BindingMethods
import android.support.constraint.ConstraintLayout
import android.support.constraint.Guideline
import android.widget.TextView

@BindingMethods(BindingMethod(type = Guideline::class, attribute = "layout_constraintGuide_begin", method = "setGuidelineBegin"))
class ConstraintLayoutExtensions

@BindingAdapter("layout_constraintEnd_toStartOf")
fun setEndToStart(view: TextView, viewRes: Int) {
    (view.layoutParams as ConstraintLayout.LayoutParams).apply {
        endToStart = viewRes
        view.layoutParams = this
    }
}

@BindingAdapter("layout_constraintEnd_toEndOf")
fun setEndToEnd(view: TextView, viewRes: Int) {
    (view.layoutParams as ConstraintLayout.LayoutParams).apply {
        endToEnd = viewRes
        view.layoutParams = this
    }
}
