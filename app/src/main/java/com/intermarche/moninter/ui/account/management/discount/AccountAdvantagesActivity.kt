package com.intermarche.moninter.ui.account.management.discount

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.databinding.GenericActivityNocartComposeBinding
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.advantages.LoyaltyAdvantagesActivity
import com.intermarche.moninter.ui.account.loyalty.FullScreenLoyaltyCardActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyDeleteActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyLinkingActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyStoreActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.account.loyalty.voucher.DownloadableVouchersActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.communities.CommunitiesActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.offers.CustomOffersActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.stickers.StickersActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject
import timber.log.Timber

class AccountAdvantagesActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        const val CHALLENGE_REDIRECTION_KEY = "challenge_redirection_key"
        fun createIntent(source: Context, redirectChallenges: Boolean = false) =
            source.intentFor<AccountAdvantagesActivity>().apply {
                putExtra(CHALLENGE_REDIRECTION_KEY, redirectChallenges)
            }
    }

    @Inject
    lateinit var urlEnvConfig: UrlEnvConfig

    @Inject
    lateinit var viewModelFactory: AccountAdvantagesViewModelFactory
    private val viewModel by viewModels<AccountAdvantagesViewModel> { viewModelFactory }

    private val bindings by bind<GenericActivityNocartComposeBinding>(R.id.generic_layout_compose)

    private val disposable = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        bindings.genericComposeView.setContent {
            MonInterTheme {
                AccountAdvantagesActivityCompose(listenerFidelity, viewModel)
            }
        }
        viewModel.updateOptionsMenu.observe(this) { invalidateOptionsMenu() }
        viewModel.signedOutRedirection.observe(this) { onBackPressed() }
        viewModel.redirectToUrl.observe(this) { openCustomTab(it) }
        viewModel.getWinningChallenges(intent.getBooleanExtra(CHALLENGE_REDIRECTION_KEY, false))
    }

    override fun onResume() {
        super.onResume()
        viewModel.prepareAccountAdvantagesInfos()
    }

    private val listenerFidelity: (FidelityActions) -> Unit = {
        if (it.trackingNeeded) {
            it.tracking(this, tagManager)
        }
        when (it) {
            FidelityActions.Retry -> {
                viewModel.prepareAccountAdvantagesInfos()
            }
            FidelityActions.SeeFidelityAdvantagesLink -> {
                openCustomTab(urlEnvConfig.loyaltyAdvantagesUrl)
            }
            FidelityActions.WinningChallengesLink -> {
                if (viewModel.loyaltyStatus.value is LoyaltyStatus.None) {
                    goTo(LoyaltyAdvantagesActivity.createIntent(this))
                } else {
                    openCustomTab(viewModel.winningChallengesUrl)
                }
            }
            else -> {
                it.action(this)
            }
        }
    }

    override fun onDestroy() {
        disposable.clear()
        super.onDestroy()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (viewModel.loyaltyStatus.value is LoyaltyStatus.Card) {
            menuInflater.inflate(R.menu.advantages_connected_menu, menu)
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
                    LoyaltyActivity.DELETE_REQUEST_CODE
                )
                true
            }
            R.id.loyalty_menu_conditions -> {
                goTo(LoyaltyTosActivity.createIntent(this, true))
                true
            }
            R.id.loyalty_activate_new_card -> {
                tagManager.tagEvent(
                    getString(R.string.interaction_loyalty_keep_card),
                    getString(R.string.op_card),
                    eventPageName = getString(R.string.screen_sscard_has_card_choice)
                )
                startActivity(LoyaltyLinkingActivity.createIntent(this))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onBackPressed() {
        handleBack(AccountActivity.createIntent(this))
    }
}

sealed class FidelityActions(val trackingNeeded: Boolean = false) {

    abstract fun action(activity: Activity)
    abstract fun tracking(activity: Activity, tagManager: TagManager)

    object CardRedirect : FidelityActions() {
        override fun action(activity: Activity) {
            activity.goTo(
                FullScreenLoyaltyCardActivity.createIntent(activity)
            )
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            // Nothing to track
        }
    }

    object CardCreate : FidelityActions(true) {
        override fun action(activity: Activity) {
            activity.goTo(LoyaltyStoreActivity.createIntent(activity, flowExpress = true))
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            tagManager.tagEvent(
                activity.getString(R.string.interaction_loyalty_new_card),
                activity.getString(R.string.op_card),
                eventPageName = activity.getString(R.string.screen_sscard_has_card_choice)
            )
        }
    }

    object CardLink : FidelityActions(true) {
        override fun action(activity: Activity) {
            activity.goTo(LoyaltyLinkingActivity.createIntent(activity))
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            tagManager.tagEvent(
                activity.getString(R.string.interaction_loyalty_keep_card),
                activity.getString(R.string.op_card),
                eventPageName = activity.getString(R.string.screen_sscard_has_card_choice)
            )
        }
    }

    object StickersLink : FidelityActions(true) {
        override fun action(activity: Activity) {
            activity.goTo(StickersActivity.createIntent(activity))
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            tagManager.tagEvent(
                appellant = activity.getString(R.string.interaction_sous_rubrique_mon_compte),
                eventLabel = "mes_avantages::mes_vignettes"
            )
        }
    }

    object VouchersLink : FidelityActions(true) {
        override fun action(activity: Activity) {
            activity.goTo(
                AccountDiscountsActivityLegacy.createIntent(
                    activity,
                    DiscountLegacyFragmentDisplay.Coupons
                )
            )
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            tagManager.tagEvent(
                appellant = activity.getString(R.string.interaction_sous_rubrique_mon_compte),
                eventLabel = "mes_avantages::mes_bons_d_achat"
            )
        }
    }

    object WinningChallengesLink : FidelityActions(true) {
        override fun action(activity: Activity) {
            Timber.d("Custom tabs for winning challenges")
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            // Nothing to track
        }
    }

    object DiscountLink : FidelityActions(true) {
        override fun action(activity: Activity) {
            activity.goTo(
                AccountDiscountsActivityLegacy.createIntent(
                    activity,
                    DiscountLegacyFragmentDisplay.Codes
                )
            )
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            tagManager.tagEvent(
                appellant = activity.getString(R.string.interaction_sous_rubrique_mon_compte),
                eventLabel = "mes_avantages::mes_codes_de_reduction"
            )
        }
    }

    object CustomOffersLink : FidelityActions(true) {
        override fun action(activity: Activity) {
            if (FeatureFlippingConfig.isOffresPersonnaliseesEnabled()) {
                activity.goTo(CustomOffersActivity.createIntent(activity))
            } else {
                activity.goTo(DownloadableVouchersActivity.createIntent(activity, false))
            }
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            tagManager.tagEvent(
                appellant = activity.getString(R.string.interaction_sous_rubrique_mon_compte),
                eventLabel = "mes_avantages::mes_offres_personnalisees"
            )
        }
    }

    object SeeFidelityAdvantagesLink : FidelityActions() {
        override fun action(activity: Activity) {
            Timber.d("Custom tabs for fidelity explanations opening")
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            // Nothing to track
        }
    }

    object SeeCommunityLowBudgetLink : FidelityActions(true) {
        override fun action(activity: Activity) {
            if (FeatureFlippingConfig.isCommunautePetitsBudgetsEnabled()) {
                activity.goTo(CommunitiesActivity.createIntent(activity, true))
            } else {
                activity.openCustomTab(
                    Uri.parse(activity.getString(R.string.loyalty_low_budget_url))
                )
            }
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            tagManager.tagEvent(
                appellant = activity.getString(R.string.interaction_sous_rubrique_mon_compte),
                eventLabel = "mes_avantages::l_avantage_petits_budgets"
            )
        }
    }

    object SeeCommunitiesLink : FidelityActions() {
        override fun action(activity: Activity) {
            activity.goTo(CommunitiesActivity.createIntent(activity, false))
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            // Nothing to track
        }
    }

    object Retry : FidelityActions() {
        override fun action(activity: Activity) {
            Timber.d("Retry network calls")
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            // Nothing to track
        }
    }
}
