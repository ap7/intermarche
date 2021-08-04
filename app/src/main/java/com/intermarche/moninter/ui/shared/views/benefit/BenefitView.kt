package com.intermarche.moninter.ui.shared.views.benefit

import android.content.Context
import android.os.Build
import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import android.util.AttributeSet
import android.view.ViewGroup.LayoutParams
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.utils.toColorStateList
import com.intermarche.moninter.utils.android.toSpannable
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show
import java.util.Locale

open class BenefitView : LinearLayout {

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr)

    private val leftView by bindView<TextView>(R.id.benefit_left)
    private val rightView by bindView<TextView>(R.id.benefit_right)
    private fun bindBenefitBackground(benefit: UiBenefit) {
        if (Build.VERSION.SDK_INT > 21) {
            backgroundTintList = benefit.backgroundTint.toColorStateList()
        } else {
            setBackgroundColor(benefit.backgroundTint)
        }
    }

    open fun bindBenefit(benefit: UiBenefit) {
        bindBenefitBackground(benefit)
        if (benefit.leftText == null) {
            leftView.go()
            updateWidth(true)
            changeStyleRightView(true)
        } else {
            leftView.show()
            updateWidth(false)
            changeStyleRightView(false)
            leftView.apply {
                wording = benefit.leftText
                layoutParams = layoutParams.apply { width = benefit.leftTextWidth }
            }
        }
        rightView.wording = benefit.rightText
    }

    private fun updateWidth(oneText: Boolean) {
        val updateLayoutParams = this.layoutParams
        if (oneText) {
            updateLayoutParams.width = android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        }else{
            updateLayoutParams.width=this.context.convertDpToPixel(96)
        }
        this.layoutParams = updateLayoutParams
        requestLayout()
    }

    private fun changeStyleRightView(oneText: Boolean) {
        if (VERSION.SDK_INT >= VERSION_CODES.M) {
            rightView.setTextAppearance( if (oneText) R.style.AppTheme_Benefit_Text_OneText else R.style.AppTheme_Benefit_Text_Right)
        } else {
            rightView.setTextAppearance(rightView.context,if (oneText) R.style.AppTheme_Benefit_Text_OneText else R.style.AppTheme_Benefit_Text_Right)
        }

    }
}

class BindableBenefitView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : BenefitView(context, attrs, defStyleAttr) {

    init {
        orientation = HORIZONTAL
        inflate(context, R.layout.benefit_view_contents_prospectus, this)

        if (isInEditMode) {
            setDummyBenefitForDebug()
        }
    }

    private fun setDummyBenefitForDebug() {
        val discountBenefit = UiBenefit(backgroundTint = ContextCompat.getColor(context, R.color.benefit_immediate_reduction),
                                        leftText = "10%".toSpannable(),
                                        rightText = resources.getString(R.string.benefit_immediate_reduction_text).toSpannable(),
                                        leftTextWidth = resources.getDimension(R.dimen.benefit_text_left_width_immediate_reduction).toInt())
        bindBenefit(discountBenefit)
    }

    var benefit: Benefit? = null
        set(value) {
            field = value
            benefit?.toUiBenefit(AndroidResources(context), Locale.getDefault(), currency)?.let {
                bindBenefit(it)
            }
        }
}
