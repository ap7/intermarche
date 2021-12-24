package com.intermarche.moninter.ui.utils.databinding

import android.graphics.drawable.Drawable
import android.graphics.drawable.StateListDrawable
import android.util.StateSet
import android.widget.CheckBox
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.android.toSpannable
import com.intermarche.moninter.utils.android.withStrikethrough

@BindingAdapter("checkboxTint", "checkboxCustomDrawable", requireAll = false)
fun setCheckboxTint(checkBox: CheckBox, checkboxTint: Int, checkboxCustomDrawable: Int?) {
    val iconFull: Drawable?
    val iconEmpty: Drawable?

    if (checkboxCustomDrawable != null) {
        iconFull = ContextCompat.getDrawable(checkBox.context, checkboxCustomDrawable)
        iconEmpty = ContextCompat.getDrawable(checkBox.context, checkboxCustomDrawable)
        iconEmpty?.mutate()
    } else {
        iconFull = ContextCompat.getDrawable(checkBox.context, R.drawable.ic_checkbox_ticked)
        iconEmpty = ContextCompat.getDrawable(checkBox.context, R.drawable.ic_checkbox_empty)
    }

    iconEmpty?.setTint(ContextCompat.getColor(checkBox.context, R.color.grey_border))
    iconFull?.setTint(checkboxTint)

    val stateListDrawable = StateListDrawable()
    stateListDrawable.addState(
        intArrayOf(android.R.attr.state_checked),
        iconFull
    ) // if activated true
    stateListDrawable.addState(StateSet.WILD_CARD, iconEmpty) // rest all the state

    checkBox.buttonDrawable = stateListDrawable
}

@BindingAdapter("isStrikeThrough", "originalText", requireAll = true)
fun isStrikeThrough(itemTextView: TextView, isStrikeThrough: Boolean, originalText: String) {
    if (isStrikeThrough) {
        itemTextView.text = originalText.toSpannable().withStrikethrough()
    } else {
        itemTextView.text = originalText.toSpannable()
    }
}
