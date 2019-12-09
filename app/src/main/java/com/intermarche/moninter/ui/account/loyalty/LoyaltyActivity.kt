package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout.Tab
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.LoyaltyActivityBinding
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.NavigableActivity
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
        private const val DELETE_REQUEST_CODE = 1
        private const val REQUEST_SIGN_IN = 2
        fun createIntent(source: Context) = source.intentFor<LoyaltyActivity>()
    }

    //================================================
    // Fields
    //================================================

    @Inject lateinit var viewModelFactory: LoyaltyViewModelFactory
    @Inject lateinit var userSession: UserSession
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
        }
        if (requestCode == REQUEST_SIGN_IN) {
            forkWhenNotAuthenticated()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        viewModel = getViewModel { viewModelFactory.supply() }
        bindings.model = viewModel

        if (forkWhenNotAuthenticated()) return

        if (viewModel.shouldShowFullScreenCardOnCreate(isLandscape)) {
            tagManager.tagEvent(this,eventLabel = getString(R.string.interaction_loyalty_show_card_paysage),appellant = getString(R.string.interaction_loyalty_show_card))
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

    private fun forkWhenNotAuthenticated(): Boolean {
        if (!userSession.isSignedIn()) {
            // Route to authentication activity when no account exists
            startActivityForResult(LoyaltyAuthenticationActivity.createIntent(this), REQUEST_SIGN_IN)
            return true
        }
        return false
    }


    override fun onStart() {
        super.onStart()
        viewModel.listener = this
    }

    override fun onStop() {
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

    /* *********************************************
     * Special tags
     * *********************************************/
    override fun onTabSelected(tab: Tab) {
        super.onTabSelected(tab)
        tagManager.sendLeaveLoyalty()
    }

    override fun finish() {
        super.finish()
        tagManager.sendLeaveLoyalty()
    }

    /* *********************************************
     * Options menu
     * *********************************************/

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        if (viewModel.hasData.get()) {
            menuInflater.inflate(R.menu.loyalty_delete_menu, menu)
            menuInflater.inflate(R.menu.loyalty_conditions_menu, menu)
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
            else -> super.onOptionsItemSelected(item)
        }
    }


    /* *********************************************
     * ViewModel callbacks
     * *********************************************/
    override fun onShowAdvantages() = openCustomTab(urlEnvConfig.loyaltyAdvantagesUrl)

    override fun onLinkLoyalty() = goTo(LoyaltyLinkingActivity.createIntent(this))

    override fun onCreateLoyalty() = goTo(LoyaltyStoreActivity.createIntent(this))

    override fun onGotoStoreSummary(store: Store) = goTo(StoreDetailActivity.createIntent(this, store, LOYALTY))

    override fun onShowFullScreenCard() = showFullScreen()

    override fun onDataChanged(hasData: Boolean) = invalidateOptionsMenu()

    override fun onGotoVouchers(showLoadedVouchers: Boolean, isPressOnZone: Boolean) {
        if (isPressOnZone) {
            tagManager.sendLoyaltyVouchersZonePressed()
        }
        goTo(DownloadableVouchersActivity.createIntent(this, showLoadedVouchers))
    }

    override fun showErrorToastLogout() {
        Toast.makeText(this, R.string.error_no_network, Snackbar.LENGTH_LONG).show()
    }

    //================================================
    // BaseActivity
    //================================================

    override fun shouldLockOrientation() = false

    //================================================
    // Private methods
    //================================================

    private fun showFullScreen() = goTo(FullScreenLoyaltyCardActivity.createIntent(this))

}
