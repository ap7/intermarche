package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.LoyaltyActivityBinding
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyAuthenticationActivity.Companion.USER_SINGIN_SUCCESS_CODE
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel.Listener
import com.intermarche.moninter.ui.account.loyalty.voucher.DownloadableVouchersActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.store.StoreDetailActivity
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.LOYALTY
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.isLandscape
import javax.inject.Inject

class LoyaltyActivity : NavigableActivity(R.layout.loyalty_activity, Type.LOYALTY, true), Listener {
    //================================================
    // Companion object
    //================================================

    companion object {
        private const val LOYALTY_PENDING_SCREEN_NAME = "screen_loyalty_pending"
        private const val LOYALTY_DETAILS_SCREEN_NAME = "screen_loyalty_detail"
        private const val LOYALTY_EMPTY_SCREEN_NAME = "screen_loyalty_empty"
        private const val DELETE_REQUEST_CODE = 1
        private const val REQUEST_SIGN_IN = 2
        fun createIntent(source: Context) = source.intentFor<LoyaltyActivity>()
    }

    //================================================
    // Fields
    //================================================

    private var loyaltyReceiver: LoyaltyCardActivationReceiver? = null
    @Inject lateinit var viewModelFactory: LoyaltyViewModelFactory
    @Inject lateinit var urlEnvConfig: UrlEnvConfig

    private lateinit var viewModel: LoyaltyViewModel
    private val bindings by bind<LoyaltyActivityBinding>(R.id.loyalty_layout)

    //================================================
    // Lifecycle
    //================================================

    private var alertDialog: AlertDialog? = null

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == DELETE_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            viewModel.refreshData(force = true)
            return
        }
        if (requestCode == REQUEST_SIGN_IN) {
            if (LocalFeatureFlipping.isFeatureLsCardEnabled()) {
                when (resultCode) {
                    Activity.RESULT_OK -> {
                        data?.let {
                            if (it.extras != null) {
                                if (viewModel.cardCreationRequestNotAuth == true) {
                                    onCreateLoyalty(data.extras, true)
                                    return
                                }
                                if (viewModel.cardAssociationRequestNotAuth == true) {
                                    onLinkLoyalty(true, data.extras)
                                }
                            } else {
                                viewModel.autoRefresh = true
                            }
                        } ?: kotlin.run {
                            viewModel.autoRefresh = true
                        }
                    }
                    USER_SINGIN_SUCCESS_CODE -> {
                        viewModel.autoRefresh = true
                    }
                    Activity.RESULT_CANCELED -> {
                        viewModel.autoRefresh = true
                    }

                }
            } else {
                forkWhenNotAuthenticated()
            }
        }
    }

    private fun forkWhenNotAuthenticated(): Boolean {
        if (LocalFeatureFlipping.isFeatureLsCardEnabled()) return false
        if (!viewModel.isUserSignIn()) {
            // Route to authentication activity when no account exists
            goTo(LoyaltyAuthenticationLegacyActivity.createIntent(this), REQUEST_SIGN_IN)
            return true
        }
        return false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        viewModel = getViewModel { viewModelFactory.supply() }
        bindings.model = viewModel
        if (forkWhenNotAuthenticated()) return
        if (viewModel.shouldShowFullScreenCardOnCreate(isLandscape)) {
            tagManager.tagEvent(this, eventLabel = getString(R.string.interaction_loyalty_show_card_paysage), appellant = getString(R.string.interaction_loyalty_show_card))
            showFullScreen()
        }

        if (viewModel.emptyState.get()?.titleRes == R.string.loyalty_pro_not_available) {
            tagManager.sendLoyaltyHomeScreenWhenUserIsPro()
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        forkWhenNotAuthenticated()

    }

    override fun onStart() {
        super.onStart()
        viewModel.listener = this
        loyaltyReceiver = viewModel.loyaltyActivationReceiverRegistration {
            viewModel.refreshData(true)
        }?.also {
            registerReceiver(it, IntentFilter(LoyaltyCardActivationReceiver.ACTION_ACTIVATION_COLLAPSED))
        }
    }

    override fun onStop() {

        loyaltyReceiver?.let {
            unregisterReceiver(it)
            loyaltyReceiver = null
        }

        super.onStop()
        viewModel.listener = null
    }

    override fun onPause() {
        super.onPause()
        alertDialog?.dismiss()
        alertDialog = null
    }

    override fun onResume() {
        super.onResume()
        val orientation = resources.configuration.orientation
        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        }
    }

    override fun sendLoyaltyScreenTag() {
        screenName = viewModel.emptyState.get()?.let {
            return@let when (it.titleRes) {
                R.string.loyalty_state_waiting_association_title, R.string.loyalty_pending_title -> LOYALTY_PENDING_SCREEN_NAME
                else -> LOYALTY_EMPTY_SCREEN_NAME
            }
        } ?: LOYALTY_DETAILS_SCREEN_NAME
        tagManager.tagScreenView(this, screenName)
    }

    /* *********************************************
     * Options menu
     * *********************************************/

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        if (viewModel.hasData.get()) {
            menuInflater.inflate(R.menu.loyalty_delete_menu, menu)
            menuInflater.inflate(R.menu.loyalty_conditions_menu, menu)
            if (LocalFeatureFlipping.isFeatureLsCardEnabled()) {
                menuInflater.inflate(R.menu.loyalty_add_new_card, menu)
            }

        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem?): Boolean {
        return when (item?.itemId) {
            R.id.loyalty_delete_menu_item_delete -> {
                startActivityForResult(LoyaltyDeleteActivity.createIntent(this), DELETE_REQUEST_CODE)
                true
            }
            R.id.loyalty_menu_conditions -> {
                openCustomTab(BuildConfig.LOYALTY_TOS_URL)
                true
            }
            R.id.loyalty_activate_new_card -> {
                tagManager.tagEvent(this, getString(R.string.interaction_sscard_activate), eventLabel = null)
                startActivity(LoyaltyLinkingActivity.createIntent(this))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }


    /* *********************************************
     * ViewModel callbacks
     * *********************************************/
    override fun onShowAdvantages() = openCustomTab(urlEnvConfig.loyaltyAdvantagesUrl)

    override fun onLinkLoyalty(flowAccountCreation: Boolean, credentialsBundle: Bundle?) = goTo(LoyaltyLinkingActivity.createIntent(source = this, flowAccountCreation = flowAccountCreation, credentialsBundle = credentialsBundle))

    override fun onCreateLoyalty(credentialsBundle: Bundle?, flowAccountCreation: Boolean) {
        tagManager.tagEvent(this, getString(R.string.interaction_loyalty_has_card_association), null)
        goTo(LoyaltyStoreActivity.createIntent(source = this, flowAccountCreation = flowAccountCreation, credentialsBundle = credentialsBundle))
    }

    override fun onGotoStoreSummary(store: Store) = goTo(StoreDetailActivity.createIntent(this, store, LOYALTY))

    override fun onShowFullScreenCard() = showFullScreen()

    override fun onDataChanged(hasData: Boolean) = invalidateOptionsMenu()

    override fun onGotoVouchers(showLoadedVouchers: Boolean, isPressOnZone: Boolean) {
        if (isPressOnZone) {
            tagManager.sendLoyaltyVouchersZonePressed()
        }
        goTo(DownloadableVouchersActivity.createIntent(this, showLoadedVouchers))
    }

    override fun showAuthenticateOrSigintUp() {
        goTo(LoyaltyAuthenticationActivity.createIntent(this, viewModel.cardCreationRequestNotAuth
                ?: false), REQUEST_SIGN_IN)
    }

    override fun showCreationLoyaltyFlow() {
        goTo(LoyaltyFormActivity.createIntent(this))
    }
//================================================
    // BaseActivity
    //================================================

    override fun shouldLockOrientation() = false

    //================================================
    // Private methods
    //================================================

    private fun showFullScreen() = goTo(FullScreenLoyaltyCardActivity.createIntent(this))

    override fun sendScreenTag() {
        //Send tag manually
    }
}
