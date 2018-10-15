package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.content.res.Resources.NotFoundException
import androidx.databinding.ObservableBoolean
import android.view.View
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.feedback.FeedbackType
import com.intermarche.moninter.domain.feedback.FeedbackType.ACCOUNT_CREATION
import com.intermarche.moninter.domain.feedback.FeedbackType.ACCOUNT_UPDATE
import com.intermarche.moninter.domain.feedback.FeedbackType.ADD_TO_CART
import com.intermarche.moninter.domain.feedback.FeedbackType.APP_LAUNCH
import com.intermarche.moninter.domain.feedback.FeedbackType.FID_ASSOC
import com.intermarche.moninter.domain.feedback.FeedbackType.FILTERS
import com.intermarche.moninter.domain.feedback.FeedbackType.NAVIGATE_UNIVERSES
import com.intermarche.moninter.domain.feedback.FeedbackType.NO_ADD_TO_CART
import com.intermarche.moninter.domain.feedback.FeedbackType.ORDER
import com.intermarche.moninter.domain.feedback.FeedbackType.PDV_CHOICE
import com.intermarche.moninter.domain.feedback.FeedbackType.SEARCH
import timber.log.Timber

interface OnQuestionClickListener{
    fun onClick(feedbackType: FeedbackType)
}

class AccountBetaQuestionsViewModelFactory(val context: Context, val localPreferences: LocalPreferences) {
    fun supplyViewModel(listener: OnQuestionClickListener) = AccountBetaQuestionsViewModel(context, localPreferences, listener)
}

class AccountBetaQuestionsViewModel(val context: Context, val localPreferences: LocalPreferences, listener: OnQuestionClickListener) {

    private val questions = mutableListOf<FeedbackType>().apply {
        add(PDV_CHOICE)
        add(ACCOUNT_CREATION)
        add(ACCOUNT_UPDATE)
        add(FID_ASSOC)
        add(APP_LAUNCH)
        add(NAVIGATE_UNIVERSES)
        add(SEARCH)
        add(ADD_TO_CART)
        add(FILTERS)
        add(NO_ADD_TO_CART)
        add(ORDER)
    }

    val questionsViewModel = questions.map { AccountBetaQuestionViewModel(context, localPreferences, it, listener) }

    fun refreshData() = questionsViewModel.forEach { it.refreshData() }
}

class AccountBetaQuestionViewModel(val context: Context, val localPreferences: LocalPreferences, private val feedbackType: FeedbackType, val listener: OnQuestionClickListener) {

    val question = context.getString("account_beta_question_${feedbackType.name}")
    var isAnswered= ObservableBoolean(localPreferences.hasAnsweredBetaQuestion(feedbackType))

    fun onClick(view: View) {
        listener.onClick(feedbackType)
    }

    fun refreshData() = isAnswered.set(localPreferences.hasAnsweredBetaQuestion(feedbackType))
}

fun Context.getString(resName: String): String {
    return try {
        getString(resources.getIdentifier(resName, "string", packageName))
    }
    catch (e: NotFoundException) {
        Timber.e("resName: $resName not found")
        ""
    }
}
