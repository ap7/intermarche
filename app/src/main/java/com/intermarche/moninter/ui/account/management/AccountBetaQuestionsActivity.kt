package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.databinding.DataBindingUtil
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.data.local.feedback.FeedbackType
import com.intermarche.moninter.databinding.AccountBetaQuestionsActivityBinding
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.feedback.FeedbackActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class AccountBetaQuestionsActivity : NavigableActivity(R.layout.account_beta_questions_activity, Type.ACCOUNT), OnQuestionClickListener {

    //================================================
    // Companion object
    //================================================

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountBetaQuestionsActivity>()
    }


    //================================================
    // Fields
    //================================================

    @Inject override lateinit var tagManager: TagManager
    @Inject lateinit var viewModelFactory: AccountBetaQuestionsViewModelFactory


    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        DataBindingUtil.bind<AccountBetaQuestionsActivityBinding>(findViewById(R.id.account_beta_questions)).apply {
            model = viewModelFactory.supplyViewModel(this@AccountBetaQuestionsActivity)
        }
    }

    //================================================
    // QuestionClickListener
    //================================================

    override fun onClick(feedbackType: FeedbackType) {
        goTo(FeedbackActivity.createIntent(this, feedbackType))
    }
}
