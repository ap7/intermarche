package com.intermarche.moninter.ui.utils.databinding

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.view.View
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.utils.RadioButtonContainer
import com.intermarche.moninter.utils.convertDpToPixel

@BindingAdapter(
    "radioButtonValues",
    "radioButtonTint",
    "radioButtonFont",
    "radioGroupListener",
    requireAll = false
)
fun setRadioAnswers(
    radioGroup: RadioGroup,
    radioButtonValues: List<RadioButtonContainer>?,
    radioButtonTint: Int?,
    radioButtonFont: Typeface?,
    radioGroupListener: ((Any) -> Unit)?
) {
    val colorStateList = ColorStateList(
        arrayOf(intArrayOf(android.R.attr.state_enabled)),
        intArrayOf(radioButtonTint ?: R.color.grey900)
    )

    var rprms: RadioGroup.LayoutParams
    radioGroup.removeAllViews()
    radioButtonValues?.forEach { radioButtonValue ->
        val radioButton = RadioButton(radioGroup.context)
        radioButton.typeface = radioButtonFont
        radioButton.id = View.generateViewId()

        radioButton.buttonTintList = colorStateList

        radioButton.text = radioButtonValue.name

        radioButtonValue.tag?.let {
            radioButton.tag = it
        }
        radioButtonValue.checked?.let {
            radioButton.isChecked = it
        }

        rprms = RadioGroup.LayoutParams(
            RadioGroup.LayoutParams.MATCH_PARENT,
            RadioGroup.LayoutParams.WRAP_CONTENT
        )
        rprms.topMargin = radioGroup.context.convertDpToPixel(8)
        radioGroup.addView(radioButton, rprms)
    }
    radioGroup.setOnCheckedChangeListener { group, checkedId ->
        group.findViewById<RadioButton>(checkedId)?.let {
            if (it.isPressed) {
                radioGroupListener?.invoke(it.tag)
            }
        }
    }
}
