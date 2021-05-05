package com.intermarche.moninter.ui.account.management.smartconso.answers

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.NumberPicker
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestion
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import java.util.*

const val YEAR_SUB_MINI = 130
const val YEAR_DEFAULT = 1990

const val MIN_AGE  = 18

class SmartConsoAnswerDateEntryViewModel(private val question: SmartConsoPreferencesQuestion,
                                         val tintColor: Int,
                                         private val onAnswerValueReceived: ((answerValue: String) -> Unit)?,
                                         override val layout: Int = R.layout.smartconso_preferences_answer_date,
                                         override val variable: Int = BR.model) : AutobindedViewModel {

    private val currentYear = Calendar.getInstance().get(Calendar.YEAR)

    val yearValue = ObservableString(if (question.answeredValue.isNotEmpty()) question.answeredValue else "Votre année de naissance")
    var dialog: AlertDialog? = null

    fun onDateButtonClicked(context: Context) {
        val dialogBuilder = AlertDialog.Builder(context)
        val view = LayoutInflater.from(context).inflate(R.layout.smartconso_preferences_answer_date_dialog, null)

        // Number picker related
        val numberPicker = view.findViewById<NumberPicker>(R.id.number_picker_year)
        numberPicker.minValue = currentYear - YEAR_SUB_MINI
        numberPicker.maxValue = currentYear - MIN_AGE
        numberPicker.value = if (question.answeredValue.isNotEmpty() && question.answeredValue.toIntOrNull() != null) {
            question.answeredValue.toInt()
        } else {
            YEAR_DEFAULT
        }

        // Dialog Related
        dialogBuilder.setView(view)
        dialogBuilder.setPositiveButton(android.R.string.ok) { dialog, _ ->
            yearValue.set(numberPicker.value.toString())
            onAnswerValueReceived?.invoke(numberPicker.value.toString())
            dialog.dismiss()
        }
        dialog = dialogBuilder.create()
        dialog?.show()
        dialog?.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(tintColor)
    }

}
