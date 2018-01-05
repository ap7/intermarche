package com.intermarche.moninter.ui.splash.view

import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.support.v7.app.AppCompatActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.home.HomeActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.splash.SplashViewModel
import com.intermarche.moninter.ui.welcome.WelcomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject

class SplashScreenActivity : AppCompatActivity() {

    @Inject lateinit var viewModel: SplashViewModel

    private val disposables = CompositeDisposable()
    private var dialog: AlertDialog? = null


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        checkApplicationStatus()
    }

    override fun onDestroy() {
        disposables.clear()
        dialog?.dismiss()
        super.onDestroy()
    }


    /* ***************** */
    /*      Private      */
    /* ***************** */

    private fun checkApplicationStatus() {
        disposables += viewModel.observeAppVersionInfos()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                        { appVersionInfos ->
                            when (appVersionInfos.status) {
                                AppVersionInfos.Status.BLOCKED -> displayBlockedDialog(appVersionInfos.message!!)
                                else -> openApplication()
                            }
                        },
                        { error ->
                            Timber.w(error)
                            openApplication()
                        }
                )
    }

    private fun openApplication() {
        if (viewModel.isFreshVisitor) {
            goTo(WelcomeActivity.createIntent(this))
        } else {
            goTo(HomeActivity.createIntent(this))
        }
        finish()
    }

    private fun displayBlockedDialog(message: AppVersionInfos.Message) = showAlertDialog {
        setTitle(message.title)
        setMessage(message.text)
        setPositiveButton(R.string.ok) { dialog, _ ->
            dialog.dismiss()
            finish()
        }
        setCancelable(false)
    }.also { dialog = it }
}

