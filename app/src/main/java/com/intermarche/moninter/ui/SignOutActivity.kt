package com.intermarche.moninter.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign

class SignOutActivity : BaseActivity() {
    companion object {
        private const val AUTO_CLOSE_MODE = "AUTO_CLOSE_MODE"
        const val RESET_DATA_KEY = "reset_data_key"
        const val POPUP_ON_LOGOUT_KEY = "POPUP_ON_LOGOUT_KEY"
        fun createIntent(
            source: Context,
            isResetData: Boolean = false,
            showPopupOnLogout: Boolean = false,
        ): Intent {
            return source.intentFor<SignOutActivity>().apply {
                putExtra(RESET_DATA_KEY, isResetData)
                putExtra(POPUP_ON_LOGOUT_KEY, showPopupOnLogout)
            }
        }

        private fun createAutoCloseIntent(source: Activity) =
            source.intentFor<SignOutActivity>().apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra(AUTO_CLOSE_MODE, AUTO_CLOSE_MODE)
            }
    }

    val disposable = CompositeDisposable()
    var isResetData: Boolean = false
    var showPopupOnLogout: Boolean = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        signOutViewModel = getViewModel { signOutViewModelFactory.supply() }
        isResetData = intent.getBooleanExtra(RESET_DATA_KEY, false)
        showPopupOnLogout = intent.getBooleanExtra(POPUP_ON_LOGOUT_KEY, false)
        showCustomTabSignOut(signOutViewModel.getSignOutUrl())
        signOutViewModel.doSignOut(false)
    }

    override fun observeSessionEndAction() {
        // Nothing to do here
    }

    override fun onSignOut() {
        super.onSignOut()
        if (isResetData) {
            disposable += resetUserData()
        } else {
            if (showPopupOnLogout) {
                goTo(HomeActivity.createIntent(this, true))
                finish()
            } else {
                goTo(createAutoCloseIntent(this))
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (intent?.hasExtra(AUTO_CLOSE_MODE) == true) {
            finish()
        }
    }

    override fun onDestroy() {
        disposable.clear()
        super.onDestroy()
    }
}
