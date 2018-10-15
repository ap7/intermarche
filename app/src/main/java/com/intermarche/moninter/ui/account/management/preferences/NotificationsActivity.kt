package com.intermarche.moninter.ui.account.management.preferences

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import com.google.android.material.snackbar.Snackbar
import androidx.databinding.DataBindingUtil
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.AccountPreferencesNotificationsActivityBinding
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.preferences.NotificationsViewModel.Listener
import com.intermarche.moninter.ui.account.management.smsoptin.RequestCellPhoneDialogFragment
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.android.synthetic.main.account_preferences_notifications_activity.*
import javax.inject.Inject

class NotificationsActivity : NavigableActivity(R.layout.account_preferences_notifications_activity, Type.ACCOUNT, false),
        RequestCellPhoneDialogFragment.Callbacks, Listener {

    @Inject
    override lateinit var tagManager: TagManager

    @Inject
    lateinit var viewModelFactory: NotificationsViewModelFactory
    lateinit var viewModel: NotificationsViewModel

    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        viewModel = getViewModel { viewModelFactory.create() }

        DataBindingUtil.bind<AccountPreferencesNotificationsActivityBinding>(notifications)?.apply {
            this.model = viewModel
        }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

    }

    override fun onStart() {
        super.onStart()
        viewModel.listener = this
    }

    /* ***************** */
    /*       View        */
    /* ***************** */

    override fun onUpdateSuccess() {
        displaySnackbar(messageResId = R.string.preferences_notifications_saved,
                        duration = Snackbar.LENGTH_SHORT,
                        view = notifications)
    }

    override fun onMobilePhoneNumberRequested() {
        RequestCellPhoneDialogFragment.newInstance().show(supportFragmentManager, "SMS_OPTIN")
    }

    override fun onGotoSystemPreferences() {
        showAlertDialog {
            setTitle(R.string.preferences_notifications_enable_dialog_title)
            setMessage(R.string.preferences_notifications_enable_dialog_text)
            setPositiveButton(R.string.ok) { dialog, _ ->
                goToAppSettings()
                dialog.dismiss()
            }
            setNegativeButton(R.string.cancel) { dialog, _ ->
                dialog.dismiss()
            }
        }
    }

    private fun goToAppSettings() {
        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))
    }

    /* ****************************************
     * Fragment callbacks
     * ****************************************/
    override fun onSmsOptinInvalidated() {
        // Nothing to do normally
    }

    override fun onSmsOptinValidated() {
        displaySnackbar(
                messageResId = R.string.preferences_notifications_saved,
                duration = Snackbar.LENGTH_SHORT,
                view = notifications
        )
        viewModel.refresh(true)
    }

    /* ***************** */
    /*       Static      */
    /* ***************** */

    companion object {
        fun createIntent(source: Activity) = source.intentFor<NotificationsActivity>()
        const val NOTIFICATION_SETTINGS_REQUEST_CODE = 10
    }
}
