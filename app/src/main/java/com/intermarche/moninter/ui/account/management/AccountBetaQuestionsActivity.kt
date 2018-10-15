package com.intermarche.moninter.ui.account.management

import android.app.Activity
import androidx.databinding.DataBindingUtil
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.AccountBetaQuestionsActivityBinding
import com.intermarche.moninter.domain.feedback.FeedbackType
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.feedback.FeedbackActivity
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
    lateinit var model: AccountBetaQuestionsViewModel


    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        DataBindingUtil.bind<AccountBetaQuestionsActivityBinding>(findViewById(R.id.account_beta_questions)).apply {
            this@AccountBetaQuestionsActivity.model = viewModelFactory.supplyViewModel(this@AccountBetaQuestionsActivity)
            model = this@AccountBetaQuestionsActivity.model
        }
    }

    override fun onResume() {
        super.onResume()
        model.refreshData()
    }

    //================================================
    // QuestionClickListener
    //================================================

    override fun onClick(feedbackType: FeedbackType) {
        goTo(FeedbackActivity.createIntent(this, feedbackType))
    }
}
