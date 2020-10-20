package com.intermarche.moninter.ui.account.management.preferences

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountPreferencesNotificationsActivityBinding
import com.intermarche.moninter.databinding.AccountPreferencesNotificationsActivityLegacyBinding
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping.isConsentManagementEnabled
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.preferences.NotificationsViewModel.Listener
import com.intermarche.moninter.ui.account.management.smsoptin.RequestCellPhoneDialogFragment
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.android.synthetic.main.account_preferences_notifications_activity.*
import javax.inject.Inject

class NotificationsActivity : NavigableActivity(if (isConsentManagementEnabled()) R.layout.account_preferences_notifications_activity else R.layout.account_preferences_notifications_activity_legacy, Type.ACCOUNT, false),
        RequestCellPhoneDialogFragment.Callbacks, Listener {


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

        if (isConsentManagementEnabled()) {
            DataBindingUtil.bind<AccountPreferencesNotificationsActivityBinding>(notifications)?.apply {
                this.model = viewModel
            }
        } else {
            DataBindingUtil.bind<AccountPreferencesNotificationsActivityLegacyBinding>(notifications)?.apply {
                this.model = viewModel
            }
        }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        intent?.extras?.let {
            // set delay to show to the user the optin change
            Handler().postDelayed({
                                      if (!isFinishing) {
                                          if (it.getBoolean(EXTRA_FORCE_OPTIN, false)) {
                                              viewModel.form.mobileNotifications = true
                                          }
                                          if (it.getBoolean(EXTRA_SHOW_APP_SETTING, false)) {
                                              onGotoSystemPreferences()
                                          }
                                      }
                                  }, 300)

        }

        viewModel.showCustomTabObserver.observe(this, Observer {
            openCustomTab(getString(R.string.full_form_partenaire_section_link))
        })

        viewModel.onNotificationPrefsChanged.observe(this, Observer { isChecked ->
            val wording = if (isChecked) getString(R.string.account_notification_dialog_enable) else getString(R.string.account_notification_dialog_disable)
            showAlertDialog {
                setTitle(R.string.notification_center)
                setMessage(getString(R.string.account_notification_dialog, wording))
                setPositiveButton(R.string.ok) { dialog, _ ->
                    goToAppSettings()
                    dialog.dismiss()
                }
                setNegativeButton(R.string.cancel) { dialog, _ ->
                    dialog.dismiss()
                    notifications_switch.isChecked = !isChecked
                }
            }
        })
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
        buildAppSettingsNotification()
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
        fun createIntent(source: Activity, forceOptin: Boolean = false, showAppSettings: Boolean = false) = source.intentFor<NotificationsActivity>()
                .apply {
                    if (forceOptin) {
                        putExtra(EXTRA_FORCE_OPTIN, true)
                    }
                    if (showAppSettings) {
                        putExtra(EXTRA_SHOW_APP_SETTING, true)
                    }
                }

        const val EXTRA_FORCE_OPTIN = "extra_force_optin"
        const val EXTRA_SHOW_APP_SETTING = "extra_show_app_setting"
    }
}

