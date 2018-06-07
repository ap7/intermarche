package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.view.View
import android.widget.LinearLayout
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.R.layout
import com.intermarche.moninter.system.createIntent
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendAccountAuthenticationTouchTag
import com.intermarche.moninter.tools.analytics.sendAccountAuthenticationViewTag
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.onboarding.OnboardingActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInActivity
import com.intermarche.moninter.utils.toast
import javax.inject.Inject


class AccountBetaActivity : NavigableActivity(R.layout.account_beta_activity, Type.ACCOUNT) {

    //================================================
    // Companion object
    //================================================

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountBetaActivity>()
    }

    //================================================
    // Fields
    //================================================

    private val commentView by bindView<View>(R.id.account_beta_comment)
    private val questionsView by bindView<View>(R.id.account_beta_questions)
    private val tutorialView by bindView<View>(R.id.account_beta_tutorial)

    @Inject override lateinit var tagManager: TagManager

    //================================================
    // Lifecycle
    //================================================


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        commentView.setOnClickListener { openCustomTab(BuildConfig.FEEDBACK_URL) }
        questionsView.setOnClickListener { goTo(AccountBetaQuestionsActivity.createIntent(this)) }
        tutorialView.setOnClickListener { goTo(OnboardingActivity.createIntent(this)) }
    }
}
