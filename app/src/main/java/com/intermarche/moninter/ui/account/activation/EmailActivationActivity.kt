package com.intermarche.moninter.ui.account.activation

import android.content.Intent
import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.home.view.HomeActivity
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.launchSignInFragment
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.CompositeDisposable
import kotlinx.android.synthetic.main.activity_activation_email.*
import timber.log.Timber
import javax.inject.Inject

class EmailActivationActivity : BaseActivity(R.layout.activity_activation_email), SignInDialog.Callbacks {

    @Inject lateinit var viewModel: EmailActivationViewModel
    val compositeDisposable = CompositeDisposable()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        handleIntent(intent)
        connect.setOnClickListener {
            launchSignInFragment()
        }

        later.setOnClickListener {
            handleBack()
        }

    }


    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }


    override fun onSignInSuccess() {
        handleBack()
    }

    override fun onSignInFailure() {
        displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)
    }

    override fun onBackPressed() {
        handleBack()
    }

    override fun onDestroy() {
        super.onDestroy()
        compositeDisposable.dispose()
    }

    private fun handleBack() {
        if (isTaskRoot) {
            goTo(HomeActivity.createIntent(this))
            finish()
        } else {
            finish()
        }
    }

    private fun handleIntent(intentDeeplink: Intent?) {
        intentDeeplink?.data?.lastPathSegment?.let {
            compositeDisposable.add(
                    viewModel.activateEmail(it)
                            .subscribe(
                                    {
                                        root.show(true)
                                        progress.go(true)
                                    }, {
                                        progress.go(true)
                                        Timber.e(it.toString())
                                    }))
        }
    }

}
