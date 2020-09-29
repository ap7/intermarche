package com.intermarche.moninter.ui.account.management.smartconso.answers

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionAnswer
import com.intermarche.moninter.domain.score.getChosenValue
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class SmartConsoAnswerCheckboxEntryViewHolder(val answer: SmartConsoPreferencesQuestionAnswer,
                                              private val onAnswerSelectedListener: ((SmartConsoPreferencesQuestionAnswer) -> Unit)? = null,
                                              val tintColor: Int,
                                              override val layout: Int = R.layout.smartconso_preferences_answer_checkbox,
                                              override val variable: Int = BR.model) : AutobindedViewModel {

    fun onCheckedChanged(newValue: Boolean) {
        if (newValue != (answer.getChosenValue())) {
            answer.temporarySelected = newValue
            onAnswerSelectedListener?.invoke(answer)
        }
    }

    fun isChecked(): Boolean {
        return answer.getChosenValue()
    }

    fun hasExclusiveIcon() = if(answer.exclusive) R.drawable.ic_none else null
}
