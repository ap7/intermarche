package com.intermarche.moninter.ui.account.management.smartconso.answers

import android.content.Context
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.core.content.ContextCompat
import com.intermarche.moninter.BR
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionAnswer
import com.intermarche.moninter.domain.score.getChosenValue
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.convertDpToPixel

class SmartConsoAnswerListEntryViewHolder(val answer: SmartConsoPreferencesQuestionAnswer,
                                          private val onAnswerSelectedListener: ((SmartConsoPreferencesQuestionAnswer) -> Unit)? = null,
                                          val tintColor: Int,
                                          override val layout: Int = R.layout.smartconso_preferences_answer_list,
                                          override val variable: Int = BR.model) : AutobindedViewModel {

    val label = answer.label

    val urlPicto = if (!answer.picto.isNullOrEmpty()) BuildConfig.CDN_URL + answer.picto else null

    fun onClick(view: View) {
        answer.temporarySelected = !answer.getChosenValue()
        view.background = getBackground(view.context)
        onAnswerSelectedListener?.invoke(answer)
    }

    fun getBackground(context: Context): Drawable? {
        val gradientDrawable = ContextCompat.getDrawable(context, R.drawable.question_background_selected)
        if (gradientDrawable is GradientDrawable) {
            if (answer.getChosenValue()) {
                gradientDrawable.setStroke(context.convertDpToPixel(2), tintColor)
            } else {
                gradientDrawable.setStroke(context.convertDpToPixel(1), ContextCompat.getColor(context, R.color.filter_item_divider))
            }
        }
        return gradientDrawable
    }
}

