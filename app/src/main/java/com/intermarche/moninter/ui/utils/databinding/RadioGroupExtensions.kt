package com.intermarche.moninter.ui.utils.databinding

import android.view.View
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.domain.utils.RadioButtonContainer
import com.intermarche.moninter.utils.convertDpToPixel

@BindingAdapter(
    "radioButtonValues",
    "radioGroupListener",
    requireAll = false,
)
fun setRadioAnswers(
    radioGroup: RadioGroup,
    radioButtonValues: List<RadioButtonContainer>?,
    radioGroupListener: ((Any) -> Unit)?,
) {
    var rprms: RadioGroup.LayoutParams
    radioGroup.removeAllViews()
    radioButtonValues?.forEach { radioButtonValue ->
        val radioButton = RadioButton(radioGroup.context)
        radioButton.id = View.generateViewId()
        radioButton.text = radioButtonValue.name

        radioButtonValue.tag?.let {
            radioButton.tag = it
        }
        radioButtonValue.checked?.let {
            radioButton.isChecked = it
        }

        rprms = RadioGroup.LayoutParams(
            RadioGroup.LayoutParams.MATCH_PARENT,
            RadioGroup.LayoutParams.WRAP_CONTENT,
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
