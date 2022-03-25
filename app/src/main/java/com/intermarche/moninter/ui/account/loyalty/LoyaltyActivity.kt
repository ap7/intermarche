package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import androidx.compose.material.ExperimentalMaterialApi
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.LoyaltyActivityBinding
import com.intermarche.moninter.domain.store.shop.PROMOTION_SHOP_ID
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.BottomNavBarHelper
import com.intermarche.moninter.ui.CUSTOM_CONTEXT
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyAuthenticationActivity.Companion.USER_SINGIN_SUCCESS_CODE
import com.intermarche.moninter.ui.account.loyalty.voucher.DownloadableVouchersActivity
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.stickers.StickersActivity
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.isLandscape
import javax.inject.Inject

class LoyaltyActivity : NavigableActivity(R.layout.loyalty_activity, Type.LOYALTY, true) {
    // ================================================
    // Companion object
    // ================================================

    companion object {
        private const val LOYALTY_PENDING_SCREEN_NAME = "screen_loyalty_pending"
        private const val LOYALTY_DETAILS_SCREEN_NAME = "screen_loyalty_detail"
        private const val LOYALTY_EMPTY_SCREEN_NAME = "screen_loyalty_empty"
        const val DELETE_REQUEST_CODE = 1
        private const val REQUEST_SIGN_IN = 2
        fun createIntent(
            source: Context,
            customContext: Type? = null,
            clearTop: Boolean = false
        ): Intent {
            val intentLoyalty = if (BottomNavBarHelper.isRubricageCompteEnabled) {
                source.intentFor<AccountAdvantagesActivity>().apply {
                    if (clearTop) addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
            } else {
                source.intentFor<LoyaltyActivity>().apply {
                    customContext?.let {
                        putExtra(CUSTOM_CONTEXT, it)
                    }
                }
            }
            return intentLoyalty
        }
    }

    // ================================================
    // Fields
    // ================================================

    private var loyaltyReceiver: LoyaltyCardActivationReceiver? = null

    @Inject
    lateinit var viewModelFactory: LoyaltyViewModelFactory

    @Inject
    lateinit var urlEnvConfig: UrlEnvConfig

    private lateinit var viewModel: LoyaltyViewModel
    private val bindings by bind<LoyaltyActivityBinding>(R.id.loyalty_layout)

    // ================================================
    // Lifecycle
    // ================================================

    private var alertDialog: AlertDialog? = null

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == DELETE_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            viewModel.refreshData(force = true)
            return
        }
        if (requestCode == REQUEST_SIGN_IN) {
            when (resultCode) {
                Activity.RESULT_OK -> {
                    data?.let {
                        if (it.extras != null) {
                            if (viewModel.cardCreationRequestNotAuth == true) {
                                onCreateLoyalty(true, data.extras)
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
        }
    }

    @ExperimentalMaterialApi
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        viewModel = getViewModel { viewModelFactory.supply() }
        bindings.model = viewModel
        bindings.lifecycleOwner = this
        if (FeatureFlippingConfig.isOptimFidEnabled()) {
            bindings.composeLoyalty.setContent {
                LoyaltyInfo(
                    viewModel,
                    onClickDiscount = { showAdvantages() },
                    onLowBudgetClicked = { openCustomTab(Uri.parse(getString(R.string.loyalty_low_budget_url))) }
                )
            }
        }
        if (viewModel.shouldShowFullScreenCardOnCreate(isLandscape)) {
            tagManager.tagEvent(
                appellant = getString(R.string.interaction_loyalty_show_card),
                eventLabel = getString(R.string.interaction_loyalty_show_card_paysage)
            )
            showFullScreen()
        }

        if (viewModel.emptyState.value?.titleRes == R.string.loyalty_pro_not_available) {
            tagManager.sendLoyaltyHomeScreenWhenUserIsPro()
        }

        viewModel.actionGoToStickersActivity.observe(this) {
            goTo(
                StickersActivity.createIntent(
                    this,
                    filterOperationCode = it,
                    navTabType = type
                )
            )
        }
        viewModel.actionShowAdvantages.observe(this) {
            showAdvantages()
        }
        viewModel.actionGoPromotions.observe(this) {
            (intent.extras?.getSerializable(CUSTOM_CONTEXT) as? Type)?.let {
                goTo(ShopActivity.createIntent(this, PROMOTION_SHOP_ID, contextType = it))
            } ?: kotlin.run {
                goTo(ShopActivity.createIntent(this, PROMOTION_SHOP_ID))
            }
        }
        viewModel.actionGoToLinkLoyalty.observe(this) {
            onLinkLoyalty(false, null)
        }
        viewModel.actionGoToCreateLoyalty.observe(this) {
            tagManager.tagEvent(
                getString(R.string.interaction_loyalty_has_card_association),
                null
            )
            onCreateLoyalty(false, null)
        }
        viewModel.actionShowFullScreenCard.observe(this, ::showFullScreen)

        viewModel.actionDataChanged.observe(this) { invalidateOptionsMenu() }

        viewModel.actionGotoVouchers.observe(this) { (showLoadedVouchers: Boolean, isPressOnZone: Boolean) ->
            if (isPressOnZone) {
                tagManager.sendLoyaltyVouchersZonePressed()
            }
            goTo(DownloadableVouchersActivity.createIntent(this, showLoadedVouchers))
        }

        viewModel.actionShowAuthenticateOrSigintUp.observe(this) {
            goTo(
                LoyaltyAuthenticationActivity.createIntent(
                    this,
                    viewModel.cardCreationRequestNotAuth ?: false
                ),
                REQUEST_SIGN_IN
            )
        }
        viewModel.actionSendLoyaltyScreenTag.observe(this) {
            screenName = viewModel.emptyState.value?.let {
                return@let when (it.titleRes) {
                    R.string.loyalty_state_waiting_association_title, R.string.loyalty_pending_title -> LOYALTY_PENDING_SCREEN_NAME
                    else -> LOYALTY_EMPTY_SCREEN_NAME
                }
            } ?: LOYALTY_DETAILS_SCREEN_NAME
            tagManager.tagScreenView(screenName)
        }
    }

    fun showAdvantages() {
        openCustomTab(urlEnvConfig.loyaltyAdvantagesUrl)
    }

    override fun onNewIntent(intent: Intent?) {
        // Since Activity is single task, we check onNewIntent bundle to detect changes when task is already initialised
        intent?.extras?.let {
            if (it.containsKey(CUSTOM_CONTEXT)) {
                // Custom context is detected, but bottom bar is already setup. We refresh it with the new arguments
                handleCustomContext(intent)
            } else {
                resetAsRoot(Type.LOYALTY)
            }
        } ?: kotlin.run {
            resetAsRoot(Type.LOYALTY)
        }
        super.onNewIntent(intent)
    }

    override fun onStart() {
        super.onStart()
        loyaltyReceiver = viewModel.loyaltyActivationReceiverRegistration {
            viewModel.refreshData(true)
        }?.also {
            registerReceiver(
                it,
                IntentFilter(LoyaltyCardActivationReceiver.ACTION_ACTIVATION_COLLAPSED)
            )
        }
    }

    override fun onStop() {
        loyaltyReceiver?.let {
            unregisterReceiver(it)
            loyaltyReceiver = null
        }

        super.onStop()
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
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    /* *********************************************
     * Options menu
     * *********************************************/

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (viewModel.hasData.get()) {
            menuInflater.inflate(R.menu.loyalty_delete_menu, menu)
            menuInflater.inflate(R.menu.loyalty_conditions_menu, menu)
            menuInflater.inflate(R.menu.loyalty_add_new_card, menu)
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            R.id.loyalty_delete_menu_item_delete -> {
                startActivityForResult(
                    LoyaltyDeleteActivity.createIntent(this),
                    DELETE_REQUEST_CODE
                )
                true
            }
            R.id.loyalty_menu_conditions -> {
                goTo(LoyaltyTosActivity.createIntent(this, true))
                true
            }
            R.id.loyalty_activate_new_card -> {
                tagManager.tagEvent(
                    getString(R.string.interaction_sscard_activate),
                    eventLabel = null
                )
                startActivity(LoyaltyLinkingActivity.createIntent(this))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

// ================================================
    // BaseActivity
    // ================================================

    override fun shouldLockOrientation() = false

    // ================================================
    // Private methods
    // ================================================

    private fun showFullScreen() = goTo(FullScreenLoyaltyCardActivity.createIntent(this))

    override fun sendScreenTag() {
        // Send tag manually
    }

    fun onLinkLoyalty(flowAccountCreation: Boolean, credentialsBundle: Bundle?) = goTo(
        LoyaltyLinkingActivity.createIntent(
            source = this,
            flowAccountCreation = flowAccountCreation,
            credentialsBundle = credentialsBundle,
            customContext = intent.extras?.getSerializable(CUSTOM_CONTEXT) as? Type
        )
    )

    fun onCreateLoyalty(flowAccountCreation: Boolean, credentialsBundle: Bundle?) {
        tagManager.tagEvent(
            getString(R.string.interaction_loyalty_has_card_association),
            null
        )
        goTo(
            LoyaltyStoreActivity.createIntent(
                source = this,
                flowAccountCreation = flowAccountCreation,
                credentialsBundle = credentialsBundle
            )
        )
    }
}
