package com.intermarche.moninter.ui.splash.view

import android.content.Intent
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.support.v7.app.AppCompatActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.createIntent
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

    companion object {
        const val UPDATE_REQUEST_CODE = 7465
    }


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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) = when (requestCode) {
        UPDATE_REQUEST_CODE -> openApplication()
        else -> super.onActivityResult(requestCode, resultCode, data)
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
                                AppVersionInfos.Status.OPTIONAL_UPDATE -> displayUpdateDialog(appVersionInfos.message!!, appVersionInfos.lastAppUrl)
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

    private fun displayUpdateDialog(message: AppVersionInfos.Message, updateUrl: String) = showAlertDialog {
        setTitle(message.title)
        setMessage(message.text)
        setPositiveButton(R.string.splash_dialog_update_ok) { dialog, _ ->
            dialog.dismiss()
            startActivityForResult(createIntent(updateUrl), UPDATE_REQUEST_CODE)
        }
        setNegativeButton(R.string.splash_dialog_update_later) { dialog, _ ->
            dialog.dismiss()
            openApplication()
        }
        setCancelable(false)
    }.also { dialog = it }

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

