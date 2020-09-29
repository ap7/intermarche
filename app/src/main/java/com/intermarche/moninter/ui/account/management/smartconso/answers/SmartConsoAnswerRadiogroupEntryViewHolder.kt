package com.intermarche.moninter.ui.account.management.smartconso.answers

import android.content.Context
import android.graphics.Typeface
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionAnswer
import com.intermarche.moninter.domain.score.getChosenValue
import com.intermarche.moninter.domain.utils.RadioButtonContainer
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.FontProvider

class SmartConsoAnswerRadiogroupEntryViewHolder(val answers: List<SmartConsoPreferencesQuestionAnswer>,
                                                val onRadioAnswerSelectedListener: ((Any) -> Unit)? = null,
                                                val tintColor: Int,
                                                override val layout: Int = R.layout.smartconso_preferences_answer_radiogroup,
                                                override val variable: Int = BR.model) : AutobindedViewModel {

    fun getListRadioButtonContainers() = answers.map { RadioButtonContainer(it.label, it.answerId, it.getChosenValue()) }
    fun getFont(context: Context) = FontProvider.getFont(context, FontProvider.FontType.OPENSANS, Typeface.NORMAL)
}
