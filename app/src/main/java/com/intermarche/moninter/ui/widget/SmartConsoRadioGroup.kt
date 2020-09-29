package com.intermarche.moninter.ui.widget

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import androidx.appcompat.widget.AppCompatRadioButton
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionnaire
import com.intermarche.moninter.utils.children

class SmartConsoRadioGroup @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : LinearLayout(context, attrs, defStyleAttr), OnSmartConsoRadioButtonChecked {

    var listener: OnSmartConsoRadioButtonChecked? = null

    override fun addView(child: View?, index: Int, params: ViewGroup.LayoutParams?) {
        if (child is SmartConsoRadioButton) {
            child.setOnClickListener {
                child.checkButton()
            }
            child.listener = this
        }
        super.addView(child, index, params)
    }

    override fun onCheckChanged(button: SmartConsoRadioButton) {
        if (button.isButtonChecked()) {
            listener?.onCheckChanged(button)
            children.filterIsInstance(SmartConsoRadioButton::class.java).filter {
                it != button && (it.excludesOthers || it.exclusionGroup != button.exclusionGroup)
            }.forEach {
                it.unCheckButton()
            }
        }
    }
}

interface OnSmartConsoRadioButtonChecked {
    fun onCheckChanged(button: SmartConsoRadioButton)
}

@BindingAdapter("resolveThemesRadioButtons", "themesSelected", requireAll = false)
fun resolveThemesRadioButtons(view: SmartConsoRadioGroup, smartConsoPreferencesQuestionnaire: SmartConsoPreferencesQuestionnaire?, themesSelected: ArrayList<Int>?) {
    smartConsoPreferencesQuestionnaire?.themes?.forEach {
        val button = SmartConsoRadioButton(view.context)
        button.setRadioLabel(it.name)
        button.setTint(it.color)
        button.tag = it.themeId
        if (themesSelected?.contains(it.themeId) == true) {
            button.checkButton()
        }
        button.setExclusionPolitic(false, 1)
        view.addView(button)
    }
}

@BindingAdapter("addCheckListener")
fun addCheckListener(view: SmartConsoRadioGroup, listener: OnSmartConsoRadioButtonChecked) {
    view.listener = listener
}
