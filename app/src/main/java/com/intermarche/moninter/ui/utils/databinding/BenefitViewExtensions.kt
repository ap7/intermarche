package com.intermarche.moninter.ui.utils.databinding

import androidx.databinding.BindingAdapter
import com.intermarche.moninter.ui.shared.views.benefit.BenefitView
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit


@BindingAdapter("benefitView")
fun bind(view: BenefitView, uiBenefit: UiBenefit?) {
    uiBenefit?.let { view.bindBenefit(uiBenefit) }
}
