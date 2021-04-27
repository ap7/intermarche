package com.intermarche.moninter.ui.account.management

import android.app.Activity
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
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.browser.customtabs.CustomTabsCallback
import androidx.browser.customtabs.CustomTabsClient
import androidx.browser.customtabs.CustomTabsIntent.Builder
import androidx.browser.customtabs.CustomTabsServiceConnection
import androidx.constraintlayout.widget.Group
import androidx.fragment.app.viewModels
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountConnectedFragmentBinding
import com.intermarche.moninter.domain.PaylineNotConfiguredException
import com.intermarche.moninter.domain.account.fullName
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.onboarding.Highlights
import com.intermarche.moninter.domain.onboarding.IsHighlightShownUseCase
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.event.EventObserver
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.consomieux.AccountConsoMieuxActivity
import com.intermarche.moninter.ui.account.management.discount.AccountDiscountsActivity
import com.intermarche.moninter.ui.account.management.preferences.NotificationsActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoPrefencesRecapActivity
import com.intermarche.moninter.ui.account.ordersList.AccountOrdersListWithMarketPlaceActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.stickers.StickersActivity
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.CompositeDisposable
import net.openid.appauth.AppAuthConfiguration
import net.openid.appauth.browser.BrowserSelector
import timber.log.Timber
import javax.inject.Inject

class AccountConnectedFragment : BaseFragment() {

    companion object {
        private const val ACCOUNT_DELETION_REQUEST_CODE = 1002
        fun newInstance() = AccountConnectedFragment()
    }

    /* *********************************************
     * Interactions with activity
     * *********************************************/
    interface Callbacks {
        fun onAccountStatusChanged()
    }

    var callbacks: Callbacks? = null

    /* *********************************************
     * Fields
     * *********************************************/

    private var alertDialog: AlertDialog? = null

    private val nameView by bindView<TextView>(R.id.account_user_name)
    private val profileView by bindView<View>(R.id.account_item_info)
    private val ordersView by bindView<View>(R.id.account_item_orders)
    private val preferencesView by bindView<View>(R.id.account_item_preferences)
    private val helpView by bindView<View>(R.id.account_item_help)
    private val meansOfPayment by bindView<View>(R.id.account_item_meansOfPayment)
    private val meansOfPaymentGroup by bindView<Group>(R.id.account_item_meansOfPayment_group)
    private val discountView by bindView<View>(R.id.account_item_discount_codes)
    private val scoreView by bindView<View>(R.id.account_item_score_ses)
    private val consoMieuxView by bindView<View>(R.id.account_item_conso_mieux)
    private val consoMieuxNew by bindView<TextView>(R.id.new_consomieux)
    private val scoreViewGroup by bindView<Group>(R.id.questionnaire_group)
    private val consoMieuxViewGroup by bindView<Group>(R.id.consomieux_group)
    private val signOutView by bindView<View>(R.id.account_signout_textview)
    private val progressBar by bindView<View>(R.id.progressBar)

    private val disposable = CompositeDisposable()

    private lateinit var binding: AccountConnectedFragmentBinding

    @Inject lateinit var viewModel: AccountViewModel
    @Inject lateinit var authConfig: AppAuthConfiguration
    @Inject lateinit var shoppingCart: ShoppingCart
    @Inject lateinit var highlightUsecase: IsHighlightShownUseCase

    @Inject lateinit var viewModelFactory: AccountConnectedViewModelFactory
    private val connectedViewModel by viewModels<AccountConnectedViewModel> { viewModelFactory }

    private lateinit var customTabsLogoutHelper: CustomTabsLogoutHelper
    private var lastStoreStatus: StoreStatus? = null


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = AccountConnectedFragmentBinding.inflate(inflater, container, false)
        val safeActivity = activity
        if (safeActivity is AccountActivity && safeActivity.openOrdersActivityAfterSignIn) {
            val intent =
                    if (FeatureFlippingConfig.isMarketplaceEnabled() || FeatureFlippingConfig.isMarketplacev2Enabled()) {
                        AccountOrdersListWithMarketPlaceActivity.createIntent(safeActivity)
                    } else {
                        AccountOrdersActivity.createIntent(safeActivity)
                    }
            startActivity(intent)
        }
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.model = connectedViewModel
        binding.executePendingBindings()

        connectedViewModel.nextActivity.observe(viewLifecycleOwner,
                                                EventObserver { goToNextActivity(it) })
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
        callbacks = context as Callbacks
    }

    override fun onDetach() {
        super.onDetach()
        callbacks = null
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        setHasOptionsMenu(true)

        initViews()
        initCustomTabsForLogout()

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ACCOUNT_DELETION_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            // finish() // FIXME check what to do
        }
    }

    override fun onResume() {
        super.onResume()

        if (FeatureFlippingConfig.isOnboardingUpdateEnabled()) {
            if (highlightUsecase.canShowHighlight(Highlights.ACCOUNT_CONSOMIEUX_NEW)) {
                consoMieuxNew.show(true)
                highlightUsecase.hasSeenRepeatingHighlight(Highlights.ACCOUNT_CONSOMIEUX_NEW)
            } else {
                consoMieuxNew.go(true)
            }
        }
        disposable += viewModel.observeAccount()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .filter { it.isPresent }
                .map { it.get() }
                .subscribe({ account -> nameView.wording = account.fullName }, {
                    Timber.e(it)
                    CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeAccount()")
                })

        disposable += viewModel.observeStoreStatus()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               lastStoreStatus = it
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeStoreStatus()")
                           })

        viewModel.onResume()
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater?.inflate(R.menu.account_connected_menu, menu)
        return super.onCreateOptionsMenu(menu, inflater)

    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.account_menu_signout -> showSignOutDialog()
            R.id.account_menu_delete -> context?.let { startActivityForResult(AccountDeletionActivity.createIntent(it), ACCOUNT_DELETION_REQUEST_CODE) }
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onPause() {
        alertDialog?.dismiss()
        disposable.clear()
        super.onPause()
    }

    //================================================
    // Private methods
    //================================================

    private fun initViews() {
        profileView.setOnClickListener { startActivity(AccountInfoActivity.createIntent(it.context)) }
        ordersView.setOnClickListener {
            val intent =
                    if (FeatureFlippingConfig.isMarketplaceEnabled() || FeatureFlippingConfig.isMarketplacev2Enabled()) {
                        AccountOrdersListWithMarketPlaceActivity.createIntent(it.context)
                    } else {
                        AccountOrdersActivity.createIntent(it.context)
                    }
            startActivity(intent)
        }
        meansOfPaymentGroup.apply {
            if (FeatureFlippingConfig.isPelMeansOfPaymentEnabled()) {
                show()
                meansOfPayment.setOnClickListener {
                    disposable += viewModel.observeMeansOfPayments()
                            .subscribeOn(ItmSchedulers.io())
                            .observeOn(ItmSchedulers.mainThread())
                            .doOnSubscribe { progressBar.show() }
                            .doFinally { progressBar.go() }
                            .subscribe({
                                           activity?.openCustomTab(it.redirectURL)
                                       }, {
                                           val message = if (it is PaylineNotConfiguredException) {
                                               resources.getString(R.string.error_pel_not_configured)
                                           } else {
                                               it.toCommonErrorString(resources)
                                           }
                                           activity?.displaySnackbar(message, Snackbar.LENGTH_LONG)
                                       })
                }
            } else go()
        }
        preferencesView.setOnClickListener { startActivity(NotificationsActivity.createIntent(requireActivity())) }
        discountView.setOnClickListener { startActivity(AccountDiscountsActivity.createIntent(it.context)) }
        helpView.setOnClickListener { startActivity(AccountHelpActivity.createIntent(it.context)) }
        if (FeatureFlippingConfig.isSmartconsoQestionnaireEnabled() && !FeatureFlippingConfig.isConsomieuxAccountEnabled()) {
            scoreView.setOnClickListener {
                startActivity(SmartConsoPrefencesRecapActivity.createIntent(it.context))
            }
        } else {
            scoreViewGroup.go()
        }
        if (FeatureFlippingConfig.isConsomieuxAccountEnabled()) {
            consoMieuxView.setOnClickListener {
                if (FeatureFlippingConfig.isOnboardingUpdateEnabled()) {
                    highlightUsecase.hasSeenRepeatingHighlight(Highlights.ACCOUNT_CONSOMIEUX_NEW, true)
                }
                startActivity(AccountConsoMieuxActivity.createIntent(it.context))
            }
        } else {
            consoMieuxViewGroup.go()
        }
        signOutView.setOnClickListener { showSignOutDialog() }
    }

    private fun goToNextActivity(type: AccountConnectedViewModel.NextActivityType) {
        val intent = when (type) {
            AccountConnectedViewModel.NextActivityType.STICKERS -> StickersActivity.createIntent(requireActivity())
        }
        startActivity(intent)
    }

    private fun initCustomTabsForLogout() {
        val activity = requireActivity()
        customTabsLogoutHelper = CustomTabsLogoutHelper(activity,
                                                        viewModel.endSessionUrl,
                                                        {
                                                            startActivity(AccountActivity.createIntent(activity))
                                                        },
                                                        {
                                                            startActivity(AccountActivity.createIntent(activity))
                                                        },
                                                        BrowserSelector.select(requireContext(), authConfig.browserMatcher)?.packageName)
    }

    private fun showSignOutDialog() {
        alertDialog = context?.showAlertDialog {
            setTitle(R.string.account_signout_title)
            setMessage(R.string.account_signout_msg)
            setCancelable(false)
            setPositiveButton(R.string.confirm) { dialog, _ ->
                tagManager.sendAccountLogOutTouchTag()
                requireActivity().let {
                    tagManager.tagEvent(it.applicationContext, eventLabel = getString(R.string.event_label_succes), appellant = getString(R.string.interaction_signin_logout))

                }
                signOut()
                dialog.dismiss()

            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }


    private fun signOut() {
        disposable += viewModel.signOutObsevable()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               tagManager.resetUsabillaCustomVariables()
                               tagContext.getDataLayer()
                               context?.let { customTabsLogoutHelper.startCustomTabsForLogout(it) }
                           },
                           { error ->
                               Timber.w(error)
                           })
    }
}

class CustomTabsLogoutHelper(val activity: Activity,
                             private val endSessionUrl: String?,
                             val onSuccessCallback: () -> Unit,
                             val onErrorCallback: () -> Unit,
                             private val browserPackageName: String?,
                             val showOnInit: Boolean = false) {


    private lateinit var customTabsServiceConnection: CustomTabsServiceConnection
    private lateinit var customTabsClient: CustomTabsClient
    private var customTabsOk: Boolean = false


    init {
        customTabsOk = connectAndInitializeCustomTabs(activity)
    }


    private fun connectAndInitializeCustomTabs(context: Context): Boolean {
        val applicationContext = activity.applicationContext
        customTabsServiceConnection = object : CustomTabsServiceConnection() {
            override fun onCustomTabsServiceConnected(name: ComponentName, client: CustomTabsClient) {
                client.warmup(0L)
                customTabsClient = client
                if (showOnInit) {
                    startCustomTabsForLogout(context)
                }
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
                .apply { intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY) }
                .launchUrl(activity, Uri.parse(endSessionUrl))
    }

}
