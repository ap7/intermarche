package com.intermarche.moninter.ui.account.management.smartconso.filters

import android.content.Context
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import androidx.core.content.ContextCompat
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableFloat
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionnaire
import com.intermarche.moninter.domain.score.getAvailableQuestions
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesFilterOrientation
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesFilterQuestionsType
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireFilters
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.widget.OnSmartConsoRadioButtonChecked
import com.intermarche.moninter.ui.widget.SmartConsoRadioButton
import com.intermarche.moninter.utils.convertDpToPixel

class SmartConsoQuestionsFilterViewModelFactory {
    fun supply(
        actualFilters: SmartConsoPreferencesQuestionnaireFilters,
        smartConsoPreferencesQuestionnaire: SmartConsoPreferencesQuestionnaire
    ) = SmartConsoQuestionsFilterViewModel(actualFilters, smartConsoPreferencesQuestionnaire)
}

class SmartConsoQuestionsFilterViewModel(
    val actualFilters: SmartConsoPreferencesQuestionnaireFilters,
    val smartConsoPreferencesQuestionnaire: SmartConsoPreferencesQuestionnaire
) : ViewModel(), LifecycleObserver {

    // Orientation
    val backgroundHorizontal = ObservableField<Drawable>()
    val alphaHorizontal = ObservableFloat(1f)
    val backgroundVertical = ObservableField<Drawable>()
    val alphaVertical = ObservableFloat(1f)

    // Themes
    val areAllThemesSelected = ObservableBoolean(actualFilters.themesSelected.isEmpty())

    // Types
    val areAllAnswersSelected =
        ObservableBoolean(actualFilters.filteredQuestionsType == SmartConsoPreferencesFilterQuestionsType.ALL)
    val areAnsweredSelected =
        ObservableBoolean(actualFilters.filteredQuestionsType == SmartConsoPreferencesFilterQuestionsType.ANSWERED)
    val areUnansweredSelected =
        ObservableBoolean(actualFilters.filteredQuestionsType == SmartConsoPreferencesFilterQuestionsType.UNANSWERED)

    // Buttons
    val availableQuestionsButton = ObservableString("")
    val availableQuestionsAlpha = ObservableFloat(getAvailableQuestionsAlphaValue())

    val validateLiveData = MutableLiveData<Boolean>()

    //region Orientation

    fun initOrientationBackground(context: Context) {
        setHorizontalBackground(context)
        setVerticalBackground(context)
        setAlphaHorizontal()
        setAlphaVertical()
    }

    private fun setHorizontalBackground(context: Context) {
        val defaultUnselectedColorTint =
            ContextCompat.getColor(context, R.color.score_innit_text_background)
        val defaultSelectedColorTint = ContextCompat.getColor(context, R.color.filter_group)
        val idColor =
            if (actualFilters.orientation == SmartConsoPreferencesFilterOrientation.HORIZONTAL) defaultSelectedColorTint else defaultUnselectedColorTint
        val gradientDrawable = ContextCompat.getDrawable(context, R.drawable.smartconso_filter_tile)
        if (gradientDrawable is GradientDrawable) {
            gradientDrawable.setStroke(context.convertDpToPixel(2), idColor)
        }
        backgroundHorizontal.set(gradientDrawable)
    }

    private fun setAlphaHorizontal() {
        alphaHorizontal.set(if (actualFilters.orientation == SmartConsoPreferencesFilterOrientation.HORIZONTAL) 1f else 0.5f)
    }

    fun onClickHorizontal(context: Context) {
        if (actualFilters.orientation != SmartConsoPreferencesFilterOrientation.HORIZONTAL) {
            actualFilters.orientation = SmartConsoPreferencesFilterOrientation.HORIZONTAL
        }
        initOrientationBackground(context)
    }

    private fun setVerticalBackground(context: Context) {
        val defaultUnselectedColorTint =
            ContextCompat.getColor(context, R.color.score_innit_text_background)
        val defaultSelectedColorTint = ContextCompat.getColor(context, R.color.filter_group)
        val idColor =
            if (actualFilters.orientation == SmartConsoPreferencesFilterOrientation.VERTICAL) defaultSelectedColorTint else defaultUnselectedColorTint
        val gradientDrawable = ContextCompat.getDrawable(context, R.drawable.smartconso_filter_tile)
        if (gradientDrawable is GradientDrawable) {
            gradientDrawable.setStroke(context.convertDpToPixel(2), idColor)
        }
        backgroundVertical.set(gradientDrawable)
    }

    private fun setAlphaVertical() {
        alphaVertical.set(if (actualFilters.orientation == SmartConsoPreferencesFilterOrientation.VERTICAL) 1f else 0.5f)
    }

    fun onClickVertical(context: Context) {
        if (actualFilters.orientation != SmartConsoPreferencesFilterOrientation.VERTICAL) {
            actualFilters.orientation = SmartConsoPreferencesFilterOrientation.VERTICAL
        }
        initOrientationBackground(context)
    }
    //endregion

    fun resetFilters(
        context: Context,
        allThemesButton: SmartConsoRadioButton,
        allQuestionsButton: SmartConsoRadioButton
    ) {
        actualFilters.orientation = SmartConsoPreferencesFilterOrientation.HORIZONTAL
        initOrientationBackground(context)

        actualFilters.themesSelected = arrayListOf()
        allThemesButton.checkButton()

        actualFilters.filteredQuestionsType = SmartConsoPreferencesFilterQuestionsType.ALL
        allQuestionsButton.checkButton()
    }

    fun getAvailableQuestions(context: Context): String = context.resources.getQuantityString(
        R.plurals.score_filter_button_questions_filtered,
        getAvailableQuestions(),
        getAvailableQuestions()
    )

    private fun getAvailableQuestionsAlphaValue() = if (getAvailableQuestions() == 0) 0.5f else 1f

    private fun getAvailableQuestions() =
        smartConsoPreferencesQuestionnaire.getAvailableQuestions(actualFilters).size

    fun onValidateClick() {
        if (getAvailableQuestions() > 0) {
            validateLiveData.value = true
        }
    }

    fun onRadioCheckListener() = object : OnSmartConsoRadioButtonChecked {
        override fun onCheckChanged(button: SmartConsoRadioButton) {
            when (button.id) {
                R.id.radio_all_questions -> {
                    actualFilters.filteredQuestionsType =
                        SmartConsoPreferencesFilterQuestionsType.ALL
                }
                R.id.radio_answered_questions -> {
                    actualFilters.filteredQuestionsType =
                        SmartConsoPreferencesFilterQuestionsType.ANSWERED
                }
                R.id.radio_unanswered_questions -> {
                    actualFilters.filteredQuestionsType =
                        SmartConsoPreferencesFilterQuestionsType.UNANSWERED
                }
                R.id.radio_all_themes -> {
                    actualFilters.themesSelected.clear()
                }
                else -> {
                    actualFilters.themesSelected.add(button.tag as Int)
                }
            }
            availableQuestionsButton.set(getAvailableQuestions(button.context))
            availableQuestionsAlpha.set(getAvailableQuestionsAlphaValue())
        }
    }
}
