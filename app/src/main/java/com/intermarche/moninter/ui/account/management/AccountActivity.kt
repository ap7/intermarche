package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.support.customtabs.CustomTabsCallback
import android.support.customtabs.CustomTabsClient
import android.support.customtabs.CustomTabsIntent.Builder
import android.support.customtabs.CustomTabsServiceConnection
import android.support.customtabs.CustomTabsSession
import android.support.design.widget.Snackbar
import android.support.v7.app.AlertDialog
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.fullName
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendAccountHomeViewTag
import com.intermarche.moninter.tools.analytics.sendAccountLogOutTouchTag
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.preferences.PreferencesActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.showStoreSelectDialog
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import net.openid.appauth.AppAuthConfiguration
import net.openid.appauth.browser.BrowserSelector
import timber.log.Timber
import javax.inject.Inject

class AccountActivity : NavigableActivity(R.layout.account_activity, Type.ACCOUNT, true) {

    //================================================
    // Companion Object
    //================================================

    companion object {
        private const val NEED_STORE_UPDATED_NOTIFICATION = "NEED_STORE_UPDATED_NOTIFICATION"
        private const val ACCOUNT_DELETION_REQUEST_CODE = 1002

        fun createIntent(source: Activity, needStoreUpdatedNotification: Boolean) =
                source.intentFor<AccountActivity>().apply {
                    putExtra(NEED_STORE_UPDATED_NOTIFICATION, needStoreUpdatedNotification)
                }
    }

    //================================================
    // Fields
    //================================================

    private var alertDialog: AlertDialog? = null

    private val nameView by bindView<TextView>(R.id.account_user_name)
    private val profileView by bindView<View>(R.id.account_item_info)
    private val ordersView by bindView<View>(R.id.account_item_orders)
    private val preferencesView by bindView<View>(R.id.account_item_preferences)
    private val helpView by bindView<View>(R.id.account_item_help)
    private val betaTestView by bindView<View>(R.id.account_item_beta_test)

    private val disposable = CompositeDisposable()

    @Inject lateinit var viewModel: AccountViewModel
    @Inject override lateinit var tagManager: TagManager
    @Inject lateinit var authConfig: AppAuthConfiguration

    private lateinit var customTabsLogoutHelper: CustomTabsLogoutHelper

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        initViews()
        initCustomTabsForLogout()

        val needStoreUpdateNotification = intent.getBooleanExtra(NEED_STORE_UPDATED_NOTIFICATION, false)

        when {
            viewModel.needsStoreSelect -> showStoreSelectDialog()
            needStoreUpdateNotification && savedInstanceState == null -> showStoreUpdatedDialog()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ACCOUNT_DELETION_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendAccountHomeViewTag()

        nameView.text = viewModel.getAccount()?.fullName

        disposable += viewModel.requestSync()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({},
                           { Timber.w(it, "Failed to sync account") })
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.account_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.account_menu_signout -> showSignOutDialog()
            R.id.account_menu_delete -> goTo(AccountDeletionActivity.createIntent(this), ACCOUNT_DELETION_REQUEST_CODE)
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onPause() {
        alertDialog?.dismiss()
        super.onPause()
    }

    override fun onDestroy() {
        disposable.clear()
        super.onDestroy()
    }

    //================================================
    // Private methods
    //================================================

    private fun initViews() {
        profileView.setOnClickListener { goTo(AccountInfoActivity.createIntent(this)) }
        ordersView.setOnClickListener { goTo(AccountOrdersActivity.createIntent(this)) }
        preferencesView.setOnClickListener { goTo(PreferencesActivity.createIntent(this)) }
        helpView.setOnClickListener { goTo(AccountHelpActivity.createIntent(this)) }
        betaTestView.setOnClickListener { goTo(AccountBetaActivity.createIntent(this)) }
    }

    private fun initCustomTabsForLogout() {
        customTabsLogoutHelper = CustomTabsLogoutHelper(this,
                                                        viewModel.getEndSessionUrl(),
                                                        {
                                                            goTo(createIntent(this@AccountActivity, false))
                                                        },
                                                        {
                                                            goTo(createIntent(this@AccountActivity, false))
                                                            displaySnackbar(R.string.error_ws, Snackbar.LENGTH_LONG)
                                                        },
                                                        BrowserSelector.select(this, authConfig.browserMatcher)?.packageName)
    }

    private fun showSignOutDialog() {
        alertDialog = showAlertDialog {
            setTitle(R.string.account_signout_title)
            setMessage(R.string.account_signout_msg)
            setCancelable(false)
            setPositiveButton(R.string.confirm) { dialog, _ ->
                tagManager.sendAccountLogOutTouchTag()
                signOut()
                dialog.dismiss()

            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showStoreUpdatedDialog() {
        alertDialog = showAlertDialog {
            setTitle(R.string.account_profile_store_updated_dialog_title)
            setMessage(R.string.account_profile_store_updated_dialog_msg)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun signOut() {
        disposable += viewModel.signOut()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               customTabsLogoutHelper.startCustomTabsForLogout(this)
                               finish()
                           },
                           { error ->
                               Timber.w(error)
                               finish()
                           })
    }
}

class CustomTabsLogoutHelper(val activity: Activity,
                             private val endSessionUrl: String?,
                             val onSuccessCallback: () -> Unit,
                             val onErrorCallback: () -> Unit,
                             private val browserPackageName: String?) {


    private lateinit var customTabsServiceConnection: CustomTabsServiceConnection
    private lateinit var customTabsSession: CustomTabsSession
    private lateinit var customTabsClient: CustomTabsClient
    private var customTabsOk: Boolean = false


    init {
        customTabsOk = connectAndInitializeCustomTabs()
    }


    private fun connectAndInitializeCustomTabs(): Boolean {
        val applicationContext = activity.applicationContext
        customTabsServiceConnection = object : CustomTabsServiceConnection() {
            override fun onCustomTabsServiceConnected(name: ComponentName, client: CustomTabsClient) {
                client.warmup(0L)
                customTabsClient = client
                customTabsSession = client.newSession(null)
            }

            override fun onServiceDisconnected(componentName: ComponentName) {
                applicationContext.unbindService(this)
            }
        }
        return try {
            CustomTabsClient.bindCustomTabsService(applicationContext, browserPackageName, customTabsServiceConnection)
        } catch (e: SecurityException) {
            Timber.e(e.stackTrace.toString())
            false
        }
    }


    fun startCustomTabsForLogout(context: Context) {

        if (endSessionUrl == null || !customTabsOk) return

        val session = customTabsClient.newSession(object : CustomTabsCallback() {
            var navigationFailed = false
            override fun onNavigationEvent(navigationEvent: Int, extras: Bundle?) {
                when (navigationEvent) {
                    NAVIGATION_STARTED -> {
                        Timber.d("Navigation Started")
                    }
                    NAVIGATION_FINISHED -> {
                        Timber.d("Navigation Finished")
                        if (!navigationFailed) onSuccessCallback()
                        else onErrorCallback()
                    }
                    NAVIGATION_FAILED -> {
                        Timber.d("Navigation Failed")
                        navigationFailed = true
                    }
                    NAVIGATION_ABORTED -> {
                        Timber.d("Navigation Aborted")
                        navigationFailed = true
                    }
                }
            }
        })

        Builder(session)
                .setStartAnimations(context, R.anim.fade_in, 0)
                .build()
                .apply { intent.flags = Intent.FLAG_ACTIVITY_NO_HISTORY }
                .launchUrl(activity, Uri.parse(endSessionUrl))
    }
}
