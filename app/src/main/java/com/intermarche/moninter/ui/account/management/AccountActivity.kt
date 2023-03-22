package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.USABILLA_FORM_ID_SES_SURVEY
import com.intermarche.moninter.ui.BottomNavBarHelper
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.ordersList.AccountOrdersListActivity
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.molecule.SearchUiConfig
import com.intermarche.moninter.ui.designsystem.organisms.topappbar.ItmAppBarStyles
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.valueOf
import com.usabilla.sdk.ubform.sdk.entity.FeedbackResult
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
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

        fun createIntent(
            source: Context,
            redirectionType: OrdersRedirectionType = OrdersRedirectionType.NONE
        ) =
            source.intentFor<AccountActivity>().apply {
                putExtra(EXTRA_OPEN_ORDER_AFTER_SIGNIN, redirectionType.name)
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
    private val notificationState = MutableStateFlow(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        initToolbarContent()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                consentManager.onUserConsentChanged().collectLatest {
                    if (it) {
                        displaySnackbar(R.string.account_consent_update_infos_message)
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    private fun initToolbarContent() {
        findViewById<ComposeView>(R.id.toolbar_compose_content).setContent {
            val state = notificationState.collectAsState()
            MonInterTheme {
                Row(
                    modifier = Modifier
                        .wrapContentWidth()
                        .height(SearchUiConfig.TOP_APPBAR_HEIGHT_SIZE)
                        .background(ItmColors.white),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    IconButton(onClick = { }) {
                        Box(
                            modifier = Modifier.wrapContentSize(),
                        ) {
                            Icon(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(24.dp),
                                painter = painterResource(id = R.drawable.ic_notification_filled),
                                tint = ItmColors.grey900,
                                contentDescription = null,
                            )
                            if (state.value > 0) {
                                Box(
                                    modifier = Modifier
                                        .wrapContentSize()
                                        .align(Alignment.BottomEnd)
                                        .padding(start = 18.dp, bottom = 12.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = 2.dp,
                                            color = Color.White,
                                            shape = CircleShape
                                        ),
                                ) {
                                    Badge(
                                        modifier = Modifier
                                            .padding(2.dp)
                                            .aspectRatio(1f),
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = ItmColors.white,
                                    ) {
                                        Text(
                                            text = "${state.value}",
                                            style = ItmAppBarStyles.badgeStyle,
                                            modifier = Modifier
                                                .align(Alignment.CenterVertically)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onUsabillaFormClosed(feedbackResult: FeedbackResult?) {
        super.onUsabillaFormClosed(feedbackResult)
        loadUsabilla(USABILLA_FORM_ID_SES_SURVEY)
    }

    override fun onResume() {
        super.onResume()
        if (tagManager.isUserInChatBot()) {
            tagManager.tagEvent(
                getString(R.string.interaction_finish_chatbot),
                eventLabel = null
            )
            tagManager.tagEvent(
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
        notificationState.update { unreadNotificationCount }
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
                if (BuildConfig.FLAVOR != "pt") {
                    menu.findItem(MoreMenuItems.CGV_MKP.itemId)?.isVisible = true
                }
                menu.findItem(MoreMenuItems.CGV_ITM.itemId)?.isVisible = true
            }
        }
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            MoreMenuItems.CGU.itemId -> {
                tagManager.tagAccountMoreMenuInteraction(MoreMenuItems.CGU.interactionLabel)
                goToCGU()
            }
            MoreMenuItems.RECALL_PRODUCT.itemId -> {
                goToRecallProducts()
            }
            MoreMenuItems.PERSONAL_DATA.itemId -> {
                tagManager.tagAccountMoreMenuInteraction(
                    MoreMenuItems.PERSONAL_DATA.interactionLabel
                )
                goToPersonalData()
            }
            MoreMenuItems.COOKIES.itemId -> {
                tagManager.tagAccountMoreMenuInteraction(
                    MoreMenuItems.COOKIES.interactionLabel
                )
                goToCookies()
            }
            MoreMenuItems.CGV_MKP.itemId -> {
                tagManager.tagAccountMoreMenuInteraction(MoreMenuItems.CGV_MKP.interactionLabel)
                openCustomTab(BuildConfig.TOS_MKP_URL)
            }
            MoreMenuItems.CGV_ITM.itemId -> {
                tagManager.tagAccountMoreMenuInteraction(MoreMenuItems.CGV_ITM.interactionLabel)
                openCustomTab("${BuildConfig.TOS_BASE_URL}/$storeId")
            }
            MoreMenuItems.USER_CONSENT.itemId -> {
                tagManager.tagAccountMoreMenuInteraction(
                    MoreMenuItems.USER_CONSENT.interactionLabel
                )
                consentManager.showPreferenceNotice(this)
            }
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onSignInSuccess(loginProvider: LoginProvider) {
        tagManager.sendSignInSuccess()
    }

    override fun onSignInFailure() {
        displaySnackbar(
            messageRes = R.string.signin_email_error_dialog_unknown_msg,
            duration = Snackbar.LENGTH_LONG
        )
    }

    enum class MoreMenuItems(val itemId: Int, val interactionLabel: String) {
        RECALL_PRODUCT(R.id.account_menu_product_recall, "recall_product"),
        CGU(R.id.account_menu_legal_notice, "cgu"),
        PERSONAL_DATA(R.id.account_menu_personal_data, "données_personnelles"),
        COOKIES(R.id.account_menu_cookies, "politique_de_cookies"),
        CGV_ITM(R.id.account_menu_cgv_itm, "cgv_itm"),
        CGV_MKP(R.id.account_menu_cgv_mkp, "cgv_mkp"),
        USER_CONSENT(R.id.account_menu_user_consent_data, "mes_consentements"),
        DISSOCIATE_CARD(R.id.account_menu_dissociate, "supprimer_carte"),
        DELETE_ACCOUNT(R.id.account_menu_delete, "supprimer_mon_compte"),
        LOGOUT(R.id.account_menu_signout, "déconnexion"),
        SAV(R.id.account_menu_contact_sav, "sav")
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

    fun redirecToOrdersIfNeeded() {
        valueOf(
            intent.getStringExtra(EXTRA_OPEN_ORDER_AFTER_SIGNIN),
            OrdersRedirectionType.NONE
        ).let { type ->
            if (type != OrdersRedirectionType.NONE) {
                goTo(AccountOrdersListActivity.createIntent(this, type))
            }
        }
    }
}

enum class OrdersRedirectionType {
    ORDERS,
    RECEIPTS,
    MKP,
    NONE
}
