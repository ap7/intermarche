package com.intermarche.moninter.ui.account.management

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.browser.customtabs.CustomTabsCallback
import androidx.browser.customtabs.CustomTabsClient
import androidx.browser.customtabs.CustomTabsIntent
import androidx.browser.customtabs.CustomTabsServiceConnection
import androidx.browser.customtabs.CustomTabsSession
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.USABILLA_FORM_ID_SES_SURVEY
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.consomieux.AccountConsoMieuxActivity
import com.intermarche.moninter.ui.account.games.GamesHubActivity
import com.intermarche.moninter.ui.account.legal.notice.AccountLegalNoticeActivity
import com.intermarche.moninter.ui.account.loyalty.FullScreenLoyaltyCardActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyDeleteActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyLinkingActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.account.management.AccountConnectedViewModel.AccountDashboardActions
import com.intermarche.moninter.ui.account.management.accountdashboard.AccountDashboardCompose
import com.intermarche.moninter.ui.account.management.accountinfo.AccountInfoActivity
import com.intermarche.moninter.ui.account.management.deletion.AccountDeletionActivity
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesActivity
import com.intermarche.moninter.ui.account.ordersList.v2.OrdersHistoryActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.usabilla.UsabillaExtendedFabWrapper
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import net.openid.appauth.AppAuthConfiguration
import net.openid.appauth.browser.BrowserSelector
import timber.log.Timber

class AccountConnectedFragment : BaseFragment() {

    companion object {
        fun newInstance() = AccountConnectedFragment()
    }

    private val usabillaCta by bindView<ExtendedFloatingActionButton>(R.id.fab_usabilla_button)
    private var alertDialog: AlertDialog? = null

    private val disposable = CompositeDisposable()

    @Inject
    lateinit var activityViewModelFactory: AccountViewModelFactory
    private val activityViewModel: AccountViewModel by activityViewModels {
        activityViewModelFactory
    }

    @Inject
    lateinit var viewModelFactory: AccountConnectedViewModelFactory
    private val viewModel by viewModels<AccountConnectedViewModel> { viewModelFactory }

    @Inject
    lateinit var authConfig: AppAuthConfiguration

    private lateinit var customTabsLogoutHelper: CustomTabsLogoutHelper

    private val eventActionListener: (AccountDashboardActions) -> Unit = { action ->
        when (action) {
            AccountDashboardActions.GoToOrders -> {
                tagInteractionOnAccountDashboard(InteractionTags.ORDERS)
                goTo(
                    OrdersHistoryActivity.createIntent(
                        requireActivity()
                    )
                )
            }

            AccountDashboardActions.GoToLoyalty -> {
                tagInteractionOnAccountDashboard(InteractionTags.ADVANTAGES)
                goTo(
                    AccountAdvantagesActivity.createIntent(
                        requireActivity()
                    )
                )
            }

            AccountDashboardActions.GoToConso -> {
                tagInteractionOnAccountDashboard(InteractionTags.CONSOMIEUX)
                goTo(
                    AccountConsoMieuxActivity.createIntent(
                        requireActivity()
                    )
                )
            }

            AccountDashboardActions.GoToAccountInformation -> {
                tagInteractionOnAccountDashboard(InteractionTags.INFORMATIONS)
                goTo(
                    AccountInfoActivity.createIntent(
                        requireActivity()
                    )
                )
            }

            AccountDashboardActions.GoToSAV -> {
                tagInteractionOnAccountDashboard(InteractionTags.SAV)
                goTo(
                    AccountHelpActivity.createIntent(
                        requireActivity()
                    )
                )
            }

            AccountDashboardActions.GoToLegalNotice -> {
                tagInteractionOnAccountDashboard(InteractionTags.LEGAL_NOTICE)
                goTo(
                    AccountLegalNoticeActivity.createIntent(
                        requireActivity()
                    )
                )
            }

            AccountDashboardActions.GoToCard -> goTo(
                FullScreenLoyaltyCardActivity.createIntent(
                    requireActivity()
                )
            )

            AccountDashboardActions.GoToCreateCard -> {
                tagManager.tagEvent(
                    getString(R.string.interaction_loyalty_new_card),
                    getString(R.string.op_card),
                    eventPageName = getString(R.string.screen_sscard_has_card_choice)
                )
                goTo(LoyaltyTosActivity.createIntent(requireActivity()))
            }

            AccountDashboardActions.GoToLinkCard -> {
                tagManager.tagEvent(
                    getString(R.string.interaction_loyalty_keep_card),
                    getString(R.string.op_card),
                    eventPageName = getString(R.string.screen_sscard_has_card_choice)
                )
                goTo(LoyaltyLinkingActivity.createIntent(requireActivity()))
            }

            AccountDashboardActions.GoToGames -> {
                goTo(GamesHubActivity.createIntent(requireActivity()))
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        lifecycle.addObserver(viewModel)
        return inflater.inflate(R.layout.account_connected_fragment, container, false).also {
            it.findViewById<ComposeView>(R.id.compose_content).setContent {
                AccountDashboardCompose(
                    accountHeaderState = viewModel.accountHeaderState,
                    ordersState = viewModel.ordersState,
                    loyaltyState = viewModel.loyaltyState,
                    showGames = viewModel.shouldShowGamesHub,
                    consoMieuxData = Pair(
                        viewModel.shouldShowConsoMieux,
                        viewModel.consoMieuxState
                    ),
                    actionListener = eventActionListener,
                    dashBoardEntryTextItemsState = viewModel.dashBoardEntryTextItems
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        customTabsLogoutHelper = CustomTabsLogoutHelper(
            activity = requireActivity(),
            onFinishCallback = {
                activity?.let {
                    startActivity(AccountActivity.createIntent(it))
                }
            },
            browserPackageName = BrowserSelector.select(
                requireContext(),
                authConfig.browserMatcher
            )?.packageName,
            onCustomTabReady = {
                lifecycleScope.launch {
                    repeatOnLifecycle(Lifecycle.State.RESUMED) {
                        activityViewModel.actionShowLogoutTab.collectLatest {
                            customTabsLogoutHelper.startCustomTabsForLogout(requireContext(), it)
                        }
                    }
                }
            }
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setHasOptionsMenu(true)
        viewModel.hasLoyaltyCard.observe(viewLifecycleOwner) {
            activity?.invalidateOptionsMenu()
        }
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.loyaltyResiliated.collect {
                    (activity as? BaseActivity)?.showLoyaltyCardCanceled()
                }
            }
        }
        bindUsabillaFabCta()
    }

    private fun bindUsabillaFabCta() {
        if (!FeatureFlippingConfig.isUsabillaIdEnabled()) {
            usabillaCta.visibility = View.GONE
        } else {
            usabillaCta.visibility = View.VISIBLE
            (requireActivity() as? BaseActivity)?.let {
                it.usabillaCta = UsabillaExtendedFabWrapper(usabillaCta)
                it.loadUsabilla(USABILLA_FORM_ID_SES_SURVEY)
            }
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onResume() {
        super.onResume()
        disposable += activityViewModel.observeAccount()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .filter { it.isPresent }
            .map { it.get() }
            .subscribe({ account -> // nameView.wording = account.fullName
            }, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.observeAccount()"
                )
            })

        activityViewModel.onResume()
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.account_connected_menu, menu)
        menu.findItem(R.id.account_menu_dissociate)?.isVisible = viewModel.hasLoyaltyCard.value
            ?: false
        return super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            AccountActivity.MoreMenuItems.LOGOUT.itemId -> {
                tagManager.tagAccountMoreMenuInteraction(
                    AccountActivity.MoreMenuItems.LOGOUT.interactionLabel
                )
                showSignOutDialog()
            }

            AccountActivity.MoreMenuItems.DELETE_ACCOUNT.itemId -> context?.let {
                tagManager.tagAccountMoreMenuInteraction(
                    AccountActivity.MoreMenuItems.DELETE_ACCOUNT.interactionLabel
                )
                goTo(AccountDeletionActivity.createIntent(it))
            }

            AccountActivity.MoreMenuItems.DISSOCIATE_CARD.itemId -> {
                tagManager.tagAccountMoreMenuInteraction(
                    AccountActivity.MoreMenuItems.DISSOCIATE_CARD.interactionLabel
                )
                activity?.let {
                    startActivity(LoyaltyDeleteActivity.createIntent(it))
                }
            }
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onPause() {
        alertDialog?.dismiss()
        disposable.clear()
        super.onPause()
    }

    private fun showSignOutDialog() {
        alertDialog = context?.showAlertDialog {
            setTitle(R.string.account_signout_title)
            setMessage(R.string.account_signout_msg)
            setCancelable(false)
            setPositiveButton(R.string.confirm) { dialog, _ ->
                requireActivity().let {
                    tagManager.tagEvent(
                        appellant = getString(R.string.interaction_signin_logout),
                        eventLabel = getString(R.string.event_label_succes)
                    )
                }
                activityViewModel.doSignOut()
                dialog.dismiss()
            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }

    // TAGS
    private enum class InteractionTags(val label: String) {
        ORDERS("mes_commandes"),
        ADVANTAGES("mes_avantages"),
        CONSOMIEUX("consomieux"),
        INFORMATIONS("mes_informations"),
        LEGAL_NOTICE("mentions_légales"),
        SAV("aide_et_contact")
    }

    private fun tagInteractionOnAccountDashboard(tag: InteractionTags) {
        tagManager.tagEvent(
            appellant = getString(R.string.interaction_rubrique_mon_compte),
            eventLabel = tag.label
        )
    }
}

class CustomTabsLogoutHelper(
    private val activity: FragmentActivity,
    private val onFinishCallback: () -> Unit,
    private val browserPackageName: String?,
    private val onCustomTabReady: (CustomTabsLogoutHelper) -> Unit
) : DefaultLifecycleObserver {

    private lateinit var customTabsServiceConnection: CustomTabsServiceConnection
    private lateinit var customTabsClient: CustomTabsClient
    private var customTabsOk: Boolean = false
    private var session: CustomTabsSession? = null

    init {
        activity.lifecycle.addObserver(this)
        customTabsOk = connectAndInitializeCustomTabs()
    }

    @Suppress("TooGenericExceptionCaught")
    private fun connectAndInitializeCustomTabs(): Boolean {
        val applicationContext = activity.applicationContext
        customTabsServiceConnection = object : CustomTabsServiceConnection() {
            override fun onCustomTabsServiceConnected(
                name: ComponentName,
                client: CustomTabsClient
            ) {
                client.warmup(0L)
                customTabsClient = client
                session = customTabsClient.newSession(object : CustomTabsCallback() {
                    var navigationFinished = false
                    override fun onNavigationEvent(navigationEvent: Int, extras: Bundle?) {
                        when (navigationEvent) {
                            NAVIGATION_FINISHED -> {
                                navigationFinished = true
                                try {
                                    onFinishCallback()
                                } catch (e: Exception) {
                                    CrashlyticsExceptionReporter.reportNotFatalException(
                                        e,
                                        this::class.java.simpleName +
                                            ".startCustomTabsForLogout()"
                                    )
                                }
                            }

                            TAB_HIDDEN -> {
                                if (!navigationFinished) {
                                    try {
                                        onFinishCallback()
                                    } catch (e: Exception) {
                                        CrashlyticsExceptionReporter.reportNotFatalException(
                                            e,
                                            this::class.java.simpleName +
                                                ".startCustomTabsForLogout()"
                                        )
                                    }
                                }
                            }
                        }
                    }
                })
                onCustomTabReady(this@CustomTabsLogoutHelper)
            }

            override fun onServiceDisconnected(componentName: ComponentName) {
                applicationContext.unbindService(this)
            }
        }
        return kotlin.runCatching {
            CustomTabsClient.bindCustomTabsService(
                applicationContext,
                browserPackageName,
                customTabsServiceConnection
            )
        }.getOrElse { false }
    }

    @Suppress("TooGenericExceptionCaught")
    fun startCustomTabsForLogout(context: Context, endSessionUrl: String?) {
        if (endSessionUrl == null || session == null || !customTabsOk) return

        CustomTabsIntent.Builder(session)
            .setStartAnimations(context, R.anim.fade_in, 0)
            .build()
            .apply { intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY) }
            .launchUrl(activity, Uri.parse(endSessionUrl))
    }

    override fun onDestroy(owner: LifecycleOwner) {
        super.onDestroy(owner)
        activity.lifecycle.removeObserver(this)
        runCatching {
            if (::customTabsServiceConnection.isInitialized) {
                activity.applicationContext.unbindService(customTabsServiceConnection)
            }
        }
    }
}
