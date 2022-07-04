package com.intermarche.moninter.ui.account.management.discount

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.GenericActivityNocartComposeBinding
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.NavigableActivity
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
import com.intermarche.moninter.ui.offers.CustomOffersPlaceholderActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.splash.view.SplashFidHelperActivity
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
        fun createIntent(source: Context) = source.intentFor<AccountAdvantagesActivity>()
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
        viewModel.signedOutRedirection.observe(this) { goToAccount() }
    }

    override fun onResume() {
        super.onResume()
        viewModel.prepareAccountAdvantagesInfos()
    }

    private val listenerFidelity: (FidelityActions) -> Unit = {
        tagManager.tagEvent(
            appellant = getString(R.string.interaction_sous_rubrique_mon_compte),
            eventLabel = it.eventLabel
        )
        when (it) {
            FidelityActions.Retry -> {
                viewModel.prepareAccountAdvantagesInfos()
            }
            FidelityActions.SeeFidelityAdvantagesLink -> {
                openCustomTab(urlEnvConfig.loyaltyAdvantagesUrl)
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
                if (isTaskRoot) {
                    goToAccount()
                } else {
                    super.onBackPressed()
                }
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
                    getString(R.string.interaction_sscard_activate),
                    eventLabel = null
                )
                startActivity(LoyaltyLinkingActivity.createIntent(this))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun goToAccount() {
        goTo(AccountActivity.createIntent(this))
        finish()
    }
}

sealed class FidelityActions(val eventLabel: String = "") {

    abstract fun action(activity: Activity)

    object CardRedirect : FidelityActions() {
        override fun action(activity: Activity) {
            activity.goTo(
                FullScreenLoyaltyCardActivity.createIntent(activity),
                SplashFidHelperActivity.LOYALTY_CLOSED
            )
        }
    }

    object CardCreate : FidelityActions() {
        override fun action(activity: Activity) {
            activity.goTo(LoyaltyStoreActivity.createIntent(activity))
        }
    }

    object CardLink : FidelityActions() {
        override fun action(activity: Activity) {
            activity.goTo(LoyaltyLinkingActivity.createIntent(activity))
        }
    }

    object StickersLink : FidelityActions("mes_avantages::mes_vignettes") {
        override fun action(activity: Activity) {
            activity.goTo(StickersActivity.createIntent(activity))
        }
    }

    object VouchersLink : FidelityActions("mes_avantages::mes_bons_d_achat") {
        override fun action(activity: Activity) {
            activity.goTo(
                AccountDiscountsActivityLegacy.createIntent(
                    activity,
                    DiscountLegacyFragmentDisplay.Coupons
                )
            )
        }
    }

    object DiscountLink : FidelityActions("mes_avantages::mes_codes_de_reduction") {
        override fun action(activity: Activity) {
            activity.goTo(
                AccountDiscountsActivityLegacy.createIntent(
                    activity,
                    DiscountLegacyFragmentDisplay.Codes
                )
            )
        }
    }

    object CustomOffersLink : FidelityActions("mes_avantages::mes_offres_personnalisees") {
        override fun action(activity: Activity) {
            if (FeatureFlippingConfig.isOffresPersonnaliseesEnabled()) {
                activity.goTo(CustomOffersActivity.createIntent(activity))
            } else {
                activity.goTo(DownloadableVouchersActivity.createIntent(activity, false))
            }
        }
    }
    object CustomOffersPlaceholderLink : FidelityActions("mes_avantages::mes_offres_personnalisees") {
        override fun action(activity: Activity) {
            if (FeatureFlippingConfig.isMatEnVacancesEnabled()) {
                activity.goTo(CustomOffersPlaceholderActivity.createIntent(activity))
            }
        }
    }

    object SeeFidelityAdvantagesLink : FidelityActions() {
        override fun action(activity: Activity) {
            Timber.d("Custom tabs for fidelity explanations opening")
        }
    }

    object SeeCommunityLowBudgetLink : FidelityActions("mes_avantages::l_avantage_petits_budgets") {
        override fun action(activity: Activity) {
            activity.openCustomTab(
                Uri.parse(activity.getString(R.string.loyalty_low_budget_url))
            )
        }
    }

    object SeeCommunitiesLink : FidelityActions() {
        override fun action(activity: Activity) {
            activity.goTo(CommunitiesActivity.createIntent(activity))
        }
    }

    object Retry : FidelityActions() {
        override fun action(activity: Activity) {
            Timber.d("Retry network calls")
        }
    }
}
