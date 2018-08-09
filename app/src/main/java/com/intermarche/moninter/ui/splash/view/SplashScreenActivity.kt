package com.intermarche.moninter.ui.splash.view

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.support.v4.app.DialogFragment
import android.support.v7.app.AlertDialog
import android.support.v7.app.AppCompatActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.createIntent
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendAppLaunchTag
import com.intermarche.moninter.ui.createAlertDialog
import com.intermarche.moninter.ui.home.view.HomeActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.splash.SplashViewModel
import com.intermarche.moninter.ui.welcome.WelcomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject

class SplashScreenActivity : AppCompatActivity(), MandatoryUpdateDialog.Delegate {

    @Inject lateinit var viewModel: SplashViewModel
    @Inject lateinit var tagManager: TagManager

    private val disposables = CompositeDisposable()
    private var dialog: AlertDialog? = null

    companion object {
        const val OPTIONAL_UPDATE_REQUEST_CODE = 7465
    }

    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        if (savedInstanceState == null) {
            checkApplicationStatus()
        }
        setContentView(R.layout.splash_screen_layout)
        tagManager.sendAppLaunchTag()
    }

    override fun onDestroy() {
        disposables.clear()
        dialog?.dismiss()
        super.onDestroy()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) = when (requestCode) {
        OPTIONAL_UPDATE_REQUEST_CODE -> openApplication()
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
                                AppVersionInfos.Status.OPTIONAL_UPDATE -> displayOptionalUpdateDialog(appVersionInfos.message!!, appVersionInfos.lastAppUrl)
                                AppVersionInfos.Status.MANDATORY_UPDATE -> displayMandatoryUpdateDialog(appVersionInfos.message!!, appVersionInfos.lastAppUrl)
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

    private fun displayOptionalUpdateDialog(message: AppVersionInfos.Message, updateUrl: String) = showAlertDialog {
        setTitle(message.title)
        setMessage(message.text)
        setPositiveButton(R.string.splash_dialog_update_ok) { dialog, _ ->
            dialog.dismiss()
            startActivityForResult(createIntent(updateUrl), OPTIONAL_UPDATE_REQUEST_CODE)
        }
        setNegativeButton(R.string.splash_dialog_update_later) { dialog, _ ->
            dialog.dismiss()
            openApplication()
        }
        setCancelable(false)
    }.also { dialog = it }

    private fun displayMandatoryUpdateDialog(message: AppVersionInfos.Message, updateUrl: String) =
            MandatoryUpdateDialog.newInstance(message, updateUrl).show(supportFragmentManager, "MandatoryUpdateDialog")

    private fun displayBlockedDialog(message: AppVersionInfos.Message) = showAlertDialog {
        setTitle(message.title)
        setMessage(message.text)
        setPositiveButton(R.string.ok) { dialog, _ ->
            dialog.dismiss()
            finish()
        }
        setCancelable(false)
    }.also { dialog = it }


    /* *************************** */
    /*  Mandatory Update Delegate  */
    /* *************************** */

    override fun onUpdate(url: String) {
        startActivity(createIntent(url))
    }

    override fun onCancel() {
        finish()
    }
}

class MandatoryUpdateDialog : DialogFragment() {

    private var delegate: Delegate? = null
    lateinit var message: AppVersionInfos.Message
    lateinit var updateUrl: String

    companion object {
        private const val ARG_MESSAGE = "arg-message"
        private const val ARG_UPDATE_URL = "arg-update-url"

        fun newInstance(message: AppVersionInfos.Message, updateUrl: String) = MandatoryUpdateDialog().apply {
            arguments = Bundle().apply {
                putParcelable(ARG_MESSAGE, message)
                putString(ARG_UPDATE_URL, updateUrl)
            }
            isCancelable = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        message = arguments.getParcelable<AppVersionInfos.Message>(ARG_MESSAGE)
        updateUrl = arguments.getString(ARG_UPDATE_URL)
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        delegate = activity as Delegate
    }

    override fun onDetach() {
        delegate = null
        super.onDetach()
    }

    override fun onCreateDialog(savedInstanceState: Bundle?) = activity.createAlertDialog {
        setTitle(message.title)
        setMessage(message.text)
        setPositiveButton(R.string.splash_dialog_update_ok) { _, _ -> /* Nothing to do : see workaround in onResume() */ }
        setNegativeButton(R.string.splash_dialog_update_later) { _, _ -> delegate?.onCancel() }
    }

    override fun onResume() {
        super.onResume()
        // Workaround to prevent fragment to be closed when "OK" button is fired
        (dialog as? AlertDialog)?.let { dialog ->
            dialog.getButton(Dialog.BUTTON_POSITIVE).setOnClickListener { delegate?.onUpdate(updateUrl) }
        }
    }

    interface Delegate {
        fun onUpdate(url: String)
        fun onCancel()
    }
}
