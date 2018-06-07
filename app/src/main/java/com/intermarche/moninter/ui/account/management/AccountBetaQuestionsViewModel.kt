package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.content.res.Resources.NotFoundException
import android.view.View
import com.intermarche.moninter.data.local.feedback.FeedbackType
import com.intermarche.moninter.data.local.feedback.FeedbackType.BATCH_ACCOUNT_CREATION
import com.intermarche.moninter.data.local.feedback.FeedbackType.BATCH_ACCOUNT_UPDATE
import com.intermarche.moninter.data.local.feedback.FeedbackType.BATCH_ADD_TO_CART
import com.intermarche.moninter.data.local.feedback.FeedbackType.BATCH_APP_LAUNCH
import com.intermarche.moninter.data.local.feedback.FeedbackType.BATCH_FID_ASSOC
import com.intermarche.moninter.data.local.feedback.FeedbackType.BATCH_FILTERS
import com.intermarche.moninter.data.local.feedback.FeedbackType.BATCH_NAVIGATE_UNIVERSES
import com.intermarche.moninter.data.local.feedback.FeedbackType.BATCH_NO_ADD_TO_CART
import com.intermarche.moninter.data.local.feedback.FeedbackType.BATCH_ORDER
import com.intermarche.moninter.data.local.feedback.FeedbackType.BATCH_PDV_CHOICE
import com.intermarche.moninter.data.local.feedback.FeedbackType.BATCH_SEARCH
import timber.log.Timber

interface OnQuestionClickListener{
    fun onClick(feedbackType: FeedbackType)
}

class AccountBetaQuestionsViewModelFactory(val context: Context) {
    fun supplyViewModel(listener: OnQuestionClickListener) = AccountBetaQuestionsViewModel(context, listener)
}

class AccountBetaQuestionsViewModel(val context: Context, listener: OnQuestionClickListener) {

    private val questions = mutableListOf<FeedbackType>().apply {
        add(BATCH_PDV_CHOICE)
        add(BATCH_ACCOUNT_CREATION)
        add(BATCH_ACCOUNT_UPDATE)
        add(BATCH_FID_ASSOC)
        add(BATCH_APP_LAUNCH)
        add(BATCH_NAVIGATE_UNIVERSES)
        add(BATCH_SEARCH)
        add(BATCH_ADD_TO_CART)
        add(BATCH_FILTERS)
        add(BATCH_NO_ADD_TO_CART)
        add(BATCH_ORDER)
    }

    val questionsViewModel = questions.map { AccountBetaQuestionViewModel(context, it, listener) }
}

class AccountBetaQuestionViewModel(val context: Context, private val feedbackType: FeedbackType, val listener: OnQuestionClickListener) {

    val question = context.getString("account_beta_question_${feedbackType.name}")

    fun onClick(view: View) {
        listener.onClick(feedbackType)
    }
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
