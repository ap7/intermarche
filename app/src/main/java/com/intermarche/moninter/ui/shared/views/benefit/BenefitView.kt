package com.intermarche.moninter.ui.shared.views.benefit

import android.content.Context
import android.util.AttributeSet
import android.widget.LinearLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.bindView

class BenefitView : LinearLayout {

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int) : super(context, attrs, defStyleAttr)

    private val leftView by bindView<TextView>(R.id.benefit_left)
    private val rightView by bindView<TextView>(R.id.benefit_right)

    fun bindBenefit(benefit: UiBenefit) {
        backgroundTintList = benefit.backgroundTint
        leftView.apply {
            text = benefit.leftText
            layoutParams = layoutParams.apply { width = benefit.leftTextWidth }
        }
        rightView.apply {
            text = benefit.rightText
        }
    }
}

