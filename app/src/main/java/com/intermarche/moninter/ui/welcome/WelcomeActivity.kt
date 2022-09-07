package com.intermarche.moninter.ui.welcome

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.signin.SignInViewModel
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class WelcomeActivity : BaseActivity(R.layout.welcome_activity), SignInDialog.Callbacks {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<WelcomeActivity>()
    }

    // ================================================
    // Fields
    // ================================================

    private val startShoppingButton by bindView<Button>(R.id.welcome_store_button)
    private val signInButton by bindView<Button>(R.id.sign_in_button)

    private val disposable = CompositeDisposable()
    private val storeLocatorActivityResultLauncher =
        registerForActivityResult(StoreLocatorActivityResultContract()) { result ->
            result?.let {
                tagManager.sendSignInSuccess()
                goToSignUpAndFinish()
            }
        }

    @Inject
    lateinit var viewModel: SignInViewModel

    @Inject
    lateinit var userLocalStoreRepository: UserLocalStoreRepository

    // ================================================
    // Lifecycle
    // ================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signInComponent().inject(this)

        setSupportActionBar(findViewById(R.id.welcome_toolbar))
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(false)
            setDisplayShowTitleEnabled(false)
        }

        signInButton.setOnClickListener {
            tagManager.tagInteractionLoginOrPdvSelection(true)
            launchSignInFragment()
        }
        startShoppingButton.setOnClickListener {
            tagManager.tagInteractionLoginOrPdvSelection(false)
            startShopping()
        }

//        if (savedInstanceState == null && viewModel.shouldShowOnboarding() && BuildConfig.DEBUG)
//            goTo(OnboardingActivity.createIntent(this@WelcomeActivity))
    }

    override fun onPause() {
        super.onPause()
        disposable.clear()
    }

    // ================================================
    // Private
    // ================================================

    private fun startShopping() {

        if (userLocalStoreRepository.hasLocalStore()) {
            goTo(SignUpCredentialsActivity.createIntent(this))
            finish()
        } else {
            storeLocatorActivityResultLauncher.launch(StoreType.DRIVE)
        }
    }

    private fun goHomeAndFinish() {
        goTo(HomeActivity.createIntent(this))
        finish()
    }

    private fun goToSignUpAndFinish() {
        goTo(SignUpCredentialsActivity.createIntent(this, true))
        finish()
    }
    // ================================================
    // SignInFragment Callbacks
    // ================================================

    override fun onSignInSuccess() {
        reloadDataLayer()
        tagManager.sendSignInSuccess()
        goHomeAndFinish()
    }

    override fun onSignInFailure() {
        displaySnackbar(
            messageRes = R.string.signin_email_error_dialog_unknown_msg,
            duration = Snackbar.LENGTH_LONG
        )
    }
}
