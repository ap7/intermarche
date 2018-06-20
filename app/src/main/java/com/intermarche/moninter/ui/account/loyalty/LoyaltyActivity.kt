package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.content.Intent
import android.databinding.DataBindingUtil
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.view.Menu
import android.view.MenuItem
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.LoyaltyActivityBinding
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel.Listener
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.showAlertDialog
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
        const val NEED_STORE_UPDATED_NOTIFICATION = "NEED_STORE_UPDATED_NOTIFICATION"
        fun createIntent(source: Activity, needStoreUpdatedNotification: Boolean = false) = source.intentFor<LoyaltyActivity>().apply {
            putExtra(NEED_STORE_UPDATED_NOTIFICATION, needStoreUpdatedNotification)
        }
    }

    //================================================
    // Fields
    //================================================

    @Inject override lateinit var tagManager: TagManager
    @Inject lateinit var viewModelFactory: LoyaltyViewModelFactory
    @Inject lateinit var userProfile: UserProfile
    @Inject lateinit var urlEnvConfig: UrlEnvConfig

    lateinit var viewModel: LoyaltyViewModel
    lateinit var bindings: LoyaltyActivityBinding


    //================================================
    // Lifecycle
    //================================================

    private var alertDialog: AlertDialog? = null

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == DELETE_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            viewModel.refreshData()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        viewModel = getViewModel { viewModelFactory.supply() }

        if (forkWhenNotAuthenticated()) return

        bindings = DataBindingUtil.bind(findViewById(R.id.loyalty_layout))
        bindings.model = viewModel

        val needStoreUpdatedNotification = intent.getBooleanExtra(NEED_STORE_UPDATED_NOTIFICATION, false)
        if (needStoreUpdatedNotification && savedInstanceState == null) showStoreUpdatedDialog()

        if (viewModel.shouldShowFullScreenCardOnCreate(isLandscape)) showFullScreen()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        forkWhenNotAuthenticated()
    }

    private fun forkWhenNotAuthenticated(): Boolean {
        if (!userProfile.containsAccount()) {
            // Route to authentication activity when no account exists
            startActivity(LoyaltyAuthenticationActivity.createIntent(this))
            finish()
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

    /* *********************************************
     * Options menu
     * *********************************************/

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        if (viewModel.hasData.get()) {
            menuInflater.inflate(R.menu.loyalty_delete_menu, menu)
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem?): Boolean {
        return when (item?.itemId) {
            R.id.loyalty_delete_menu_item_delete -> {
                startActivityForResult(LoyaltyDeleteActivity.createIntent(this), DELETE_REQUEST_CODE)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    /* *********************************************
     * ViewModel callbacks
     * *********************************************/
    override fun onShowAdvantages() = openCustomTab(urlEnvConfig.loyaltyAdvantagesUrl)

    override fun onLinkLoyalty() = goTo(LoyaltyLinkingActivity.createIntent(this, false))

    override fun onCreateLoyalty() = goTo(LoyaltyStoreActivity.createIntent(this))

    override fun onGotoStoreSummary(store: Store) = goTo(StoreDetailActivity.createIntent(this, store, LOYALTY))

    override fun onShowFullScreenCard() = showFullScreen()

    override fun onDataChanged(hasData: Boolean) = invalidateOptionsMenu()

    //================================================
    // BaseActivity
    //================================================

    override fun shouldLockOrientation() = false

    //================================================
    // Private methods
    //================================================

    private fun showStoreUpdatedDialog() {
        alertDialog = showAlertDialog {
            setTitle(R.string.account_profile_store_updated_dialog_title)
            setMessage(R.string.account_profile_store_updated_dialog_msg)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showFullScreen() = goTo(FullScreenLoyaltyCardActivity.createIntent(this))

}
