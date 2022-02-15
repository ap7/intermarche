package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.USABILLA_FORM_ID_SES_SURVEY
import com.intermarche.moninter.ui.BottomNavBarHelper
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.consent.ConsentManagementCenter
import com.intermarche.moninter.ui.notification.NotificationCenterActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import com.usabilla.sdk.ubform.sdk.entity.FeedbackResult
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject
import kotlinx.android.synthetic.main.account_activity.*
import timber.log.Timber

@Suppress("TooManyFunctions")
class AccountActivity :
    NavigableActivity(R.layout.account_activity, Type.ACCOUNT, true),
    SignInDialog.Callbacks {

    // ================================================
    // Companion Object
    // ================================================

    companion object {
        private const val EXTRA_OPEN_ORDER_AFTER_SIGNIN = "EXTRA_OPEN_ORDER_AFTER_SIGNIN"

        private const val TAG_FRAGMENT_CONNECTED = "TAG_FRAGMENT_CONNECTED"
        private const val TAG_FRAGMENT_NOT_CONNECTED = "TAG_FRAGMENT_NOT_CONNECTED"

        fun createIntent(source: Context, openOrdersActivityAfterSignIn: Boolean = false) =
            source.intentFor<AccountActivity>().apply {
                putExtra(EXTRA_OPEN_ORDER_AFTER_SIGNIN, openOrdersActivityAfterSignIn)
            }
    }

    // ================================================
    // Lifecycle
    // ================================================

    @Inject
    lateinit var viewModelFactory: AccountViewModelFactory
    val viewModel by viewModels<AccountViewModel> { viewModelFactory }

    private val disposable = CompositeDisposable()

    private var lastStoreStatus: StoreStatus? = null
    private val storeId
        get() = lastStoreStatus?.let { (it as? StorePresent)?.store?.id }

    internal var openOrdersActivityAfterSignIn: Boolean = false

    private val consentManager: ConsentManagementCenter by lazy {
        ConsentManagementCenter(hostActivity = this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        if (FeatureFlippingConfig.isChatbotEnabled()) {
            messenger?.show(true)
            messenger?.setOnClickListener {
                tagManager.tagEvent(
                    this,
                    getString(R.string.interaction_start_chatbot),
                    eventLabel = null
                )
                tagManager.setStartTimeChatBot()
                openMessenger()
            }
        }
        openOrdersActivityAfterSignIn = intent.getBooleanExtra(EXTRA_OPEN_ORDER_AFTER_SIGNIN, false)
        loadUsabilla(USABILLA_FORM_ID_SES_SURVEY, getString(R.string.usabilla_button_title))
    }

    override fun onUsabillaFormClosed(feedbackResult: FeedbackResult?) {
        super.onUsabillaFormClosed(feedbackResult)
        loadUsabilla(USABILLA_FORM_ID_SES_SURVEY, getString(R.string.usabilla_button_title))
    }

    override fun onResume() {
        super.onResume()
        if (tagManager.isUserInChatBot()) {
            tagManager.tagEvent(
                this,
                getString(R.string.interaction_finish_chatbot),
                eventLabel = null
            )
            tagManager.tagEvent(
                this,
                getString(R.string.interaction_chatbot_duration),
                eventLabel = tagManager.getDurationChatBot().toString()
            )
        }

        updateNotificationBell()

        disposable += viewModel.observeStoreStatus()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                {
                    lastStoreStatus = it
                    invalidateOptionsMenu()
                    handleStoreStatus(it)
                },
                { t -> Timber.e(t) }
            )

        toggleFragment()
    }

    private fun updateNotificationBell() {
        val unreadNotificationCount = notificationRepository.getAvailableNotifications()
            .count { it.isUnread }
        if (unreadNotificationCount == 0) {
            toolbar_notification_count.go()
        } else {
            toolbar_notification_count.show()
            toolbar_notification_count.wording = unreadNotificationCount.toString()
        }
        toolbar_notification.setOnClickListener {
            goTo(NotificationCenterActivity.createIntent(this))
        }
    }

    override fun onPause() {
        super.onPause()
        disposable.clear()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val menuResources = if (BottomNavBarHelper.isRubricageCompteEnabled) {
            R.menu.account_menu_new
        } else {
            R.menu.account_menu
        }
        menuInflater.inflate(menuResources, menu)
        lastStoreStatus?.let {
            if (it is StorePresent && it.store.eCommerceIsAvailable()) {
                if (BuildConfig.FLAVOR != "pt")
                    menu.findItem(R.id.account_menu_cgv_mkp)?.isVisible = true
                menu.findItem(R.id.account_menu_cgv_itm)?.isVisible = true
            }
        }
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.account_menu_legal_notice -> goToCGU()
            R.id.account_menu_personal_data -> goToCookies()
            R.id.account_menu_cgv_mkp -> openCustomTab(BuildConfig.TOS_MKP_URL)
            R.id.account_menu_cgv_itm -> openCustomTab("${BuildConfig.TOS_BASE_URL}/$storeId")
            R.id.account_menu_user_consent_data -> consentManager.showConsentManagementCenter()
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onSignInSuccess() {
        tagManager.sendSignInSuccess()
        tagContext.getDataLayer()
    }

    override fun onSignInFailure() {
        displaySnackbar(
            R.string.signin_email_error_dialog_unknown_msg,
            Snackbar.LENGTH_LONG
        )
    }

    /* *********************************************
     * Internal
     * *********************************************/

    private fun toggleFragment() {
        if (viewModel.isConnected) {
            showConnectedFragment()
        } else {
            showNotConnectedFragment()
        }
    }

    private fun showConnectedFragment() {
        if (supportFragmentManager.findFragmentByTag(TAG_FRAGMENT_CONNECTED)?.isVisible == true) {
            return
        }
        val fragment = if (BottomNavBarHelper.isRubricageCompteEnabled) {
            AccountConnectedFragmentNew.newInstance()
        } else {
            AccountConnectedFragment.newInstance()
        }
        supportFragmentManager.beginTransaction()
            .replace(
                R.id.fragment_placeholder,
                fragment,
                TAG_FRAGMENT_CONNECTED
            )
            .commit()
    }

    private fun showNotConnectedFragment() {
        val accountFragment = supportFragmentManager.findFragmentByTag(TAG_FRAGMENT_NOT_CONNECTED)
        if (accountFragment?.isVisible != true) {
            supportFragmentManager.beginTransaction()
                .replace(
                    R.id.fragment_placeholder,
                    AccountNotConnectedFragment.newInstance(),
                    TAG_FRAGMENT_NOT_CONNECTED
                )
                .commit()
        }
    }
}
