package com.intermarche.moninter.ui.shared.views.benefit

import android.content.Context
import android.os.Build
import android.util.AttributeSet
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.utils.toColorStateList
import com.intermarche.moninter.utils.android.toSpannable
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show

open class BenefitView : LinearLayout {

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )

    private val leftView by bindView<TextView>(R.id.benefit_left)
    private val rightView by bindView<TextView>(R.id.benefit_right)
    private val oneTextView by bindView<TextView>(R.id.one_text)
    private fun bindBenefitBackground(benefit: UiBenefit) {
        if (Build.VERSION.SDK_INT > 21) {
            backgroundTintList = benefit.backgroundTint.toColorStateList()
        } else {
            setBackgroundColor(benefit.backgroundTint)
        }
    }

    open fun bindBenefit(benefit: UiBenefit) {
        val loyaltyCardText = resources.getQuantityString(R.plurals.benefit_loyalty_card_text, 1)
        bindBenefitBackground(benefit)
        val colorId = if (benefit.rightText.toString() == loyaltyCardText) {
            R.color.white
        } else {
            R.color.black
        }
        leftView.setTextColor(ContextCompat.getColor(context, colorId))
        rightView.setTextColor(ContextCompat.getColor(context, colorId))
        if (benefit.leftText == null) {
            rightView.go()
            leftView.go()
            oneTextView.show()
            oneTextView.wording = benefit.rightText
            updateWidth(true)
        } else {
            leftView.show()
            rightView.show()
            oneTextView.go()
            leftView.apply {
                wording = benefit.leftText
                layoutParams = layoutParams.apply { width = benefit.leftTextWidth }
            }
            rightView.wording = benefit.rightText
            updateWidth(false)
        }
    }

    private fun updateWidth(oneText: Boolean) {
        val updateLayoutParams = this.layoutParams
        if (oneText) {
            updateLayoutParams.width = android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        } else {
            updateLayoutParams.width = this.context.convertDpToPixel(96)
        }
        this.layoutParams = updateLayoutParams
        requestLayout()
    }
}

class BindableBenefitView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : BenefitView(context, attrs, defStyleAttr) {

    init {
        orientation = HORIZONTAL
        inflate(context, R.layout.benefit_view_contents_prospectus, this)

        if (isInEditMode) {
            setDummyBenefitForDebug()
        }
    }

    private fun setDummyBenefitForDebug() {
        val discountBenefit = UiBenefit(
            backgroundTint = ContextCompat.getColor(context, R.color.primary),
            leftText = "10%".toSpannable(),
            rightText = resources.getString(R.string.benefit_immediate_reduction_text)
                .toSpannable(),
            leftTextWidth = resources.getDimension(R.dimen.benefit_text_left_width_immediate_reduction)
                .toInt()
        )
        bindBenefit(discountBenefit)
    }

    var benefit: Benefit? = null
        set(value) {
            field = value
            benefit?.toUiBenefit(AndroidResources(context), countryLocale, currency)?.let {
                bindBenefit(it)
            }
        }
}
