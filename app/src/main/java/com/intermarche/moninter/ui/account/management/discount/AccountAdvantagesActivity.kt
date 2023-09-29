package com.intermarche.moninter.ui.account.management.discount

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.INTERACTION_ADVANTAGES
import com.intermarche.moninter.core.analytics.SCREEN_WINNING_CHALLENGES
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.databinding.GenericActivityNocartComposeBinding
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.advantages.LoyaltyAdvantagesActivity
import com.intermarche.moninter.ui.account.loyalty.FullScreenLoyaltyCardActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyDeleteActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyLinkingActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.savings.SavingsActivity
import com.intermarche.moninter.ui.communities.CommunitiesActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.offers.CustomOffersActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.stickers.StickersActivity
import com.intermarche.moninter.utils.getInstallTime
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.openWebView
import io.reactivex.disposables.CompositeDisposable
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

class AccountAdvantagesActivity :
    BaseActivity(R.layout.generic_activity_nocart_compose) {

    companion object {
        const val DELETE_REQUEST_CODE = 1
        const val ADVANTAGES_REDIRECT_KEY = "advantages_redirection_key"
        const val INSTALL_TIME_KEY = "install_time_key"
        fun createIntent(
            source: Context,
            redirection: AccountAdvantagesRedirection? = null,
        ) = source.intentFor<AccountAdvantagesActivity>().apply {
            putExtra(ADVANTAGES_REDIRECT_KEY, redirection)
            putExtra(INSTALL_TIME_KEY, source.getInstallTime().toString())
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
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.event.collect {
                    when (it) {
                        AdvantagesEvent.ForceSignOut -> {
                            onBackPressed()
                        }

                        AdvantagesEvent.RedirectToIncentive -> {
                            goTo(
                                LoyaltyAdvantagesActivity.createIntent(
                                    this@AccountAdvantagesActivity,
                                ),
                            )
                        }

                        AdvantagesEvent.UpdateOptionsMenu -> {
                            invalidateOptionsMenu()
                        }

                        is AdvantagesEvent.RedirectionData -> {
                            it.redirection.screenView?.let { tag ->
                                tagManager.tagScreenView(tag)
                            }
                            openWebView(it.redirection.url, it.redirection.titleId)
                        }
                    }
                }
            }
        }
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
                viewModel.openExternalUrl(AccountAdvantagesRedirection.WINNING_CHALLENGES)
            }

            FidelityActions.EvouchersLink -> {
                viewModel.openExternalUrl(AccountAdvantagesRedirection.EVOUCHER)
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
        if (viewModel.advantageUiState.value.loyaltyStatus is LoyaltyStatus.Card) {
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
                    DELETE_REQUEST_CODE,
                )
                true
            }

            R.id.loyalty_menu_conditions -> {
                goTo(LoyaltyTosActivity.createIntent(this, true))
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
                FullScreenLoyaltyCardActivity.createIntent(activity),
            )
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            // Nothing to track
        }
    }

    object CardCreate : FidelityActions(true) {
        override fun action(activity: Activity) {
            activity.goTo(LoyaltyTosActivity.createIntent(activity))
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            tagManager.tagEvent(
                activity.getString(R.string.interaction_loyalty_new_card),
                activity.getString(R.string.op_card),
                eventPageName = activity.getString(R.string.screen_sscard_has_card_choice),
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
                eventPageName = activity.getString(R.string.screen_sscard_has_card_choice),
            )
        }
    }

    object StickersLink : FidelityActions(true) {
        override fun action(activity: Activity) {
            activity.goTo(StickersActivity.createIntent(activity))
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            tagManager.tagEvent(
                appellant = INTERACTION_ADVANTAGES,
                eventLabel = "les_operations_vignettes",
            )
        }
    }

    object VouchersLink : FidelityActions(true) {
        override fun action(activity: Activity) {
            activity.goTo(
                AccountDiscountsActivityLegacy.createIntent(
                    activity,
                    DiscountLegacyFragmentDisplay.Coupons,
                ),
            )
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            tagManager.tagEvent(
                appellant = INTERACTION_ADVANTAGES,
                eventLabel = "mes_bons_d_achat",
            )
        }
    }

    object EvouchersLink : FidelityActions(true) {
        override fun action(activity: Activity) {
            Timber.d("Custom tabs for winning challenges")
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            // No tracking
        }
    }

    object WinningChallengesLink : FidelityActions(true) {
        override fun action(activity: Activity) {
            Timber.d("Custom tabs for winning challenges")
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            tagManager.tagWinningChallenges()
            tagManager.tagScreenView(appellant = SCREEN_WINNING_CHALLENGES)
        }
    }

    object SavingsLink : FidelityActions(true) {
        override fun action(activity: Activity) {
            activity.goTo(SavingsActivity.createIntent(activity))
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            tagManager.tagEvent(
                appellant = activity.getString(R.string.interaction_sous_rubrique_mon_compte),
                eventLabel = "consomieux::mes_euros_economises",
            )
        }
    }

    object DiscountLink : FidelityActions(true) {
        override fun action(activity: Activity) {
            activity.goTo(
                AccountDiscountsActivityLegacy.createIntent(
                    activity,
                    DiscountLegacyFragmentDisplay.Codes,
                ),
            )
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            tagManager.tagEvent(
                appellant = INTERACTION_ADVANTAGES,
                eventLabel = "mes_codes_de_reduction",
            )
        }
    }

    object CustomOffersLink : FidelityActions(true) {
        override fun action(activity: Activity) {
            activity.goTo(CustomOffersActivity.createIntent(activity))
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            tagManager.tagEvent(
                appellant = INTERACTION_ADVANTAGES,
                eventLabel = "mes_offres_personnalisees",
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
                    Uri.parse(activity.getString(R.string.loyalty_low_budget_url)),
                )
            }
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            tagManager.tagEvent(
                appellant = INTERACTION_ADVANTAGES,
                eventLabel = "l_avantage_petits_budgets",
            )
        }
    }

    object SeeCommunitiesLink : FidelityActions(true) {
        override fun action(activity: Activity) {
            activity.goTo(CommunitiesActivity.createIntent(activity, false))
        }

        override fun tracking(activity: Activity, tagManager: TagManager) {
            tagManager.tagEvent(
                appellant = INTERACTION_ADVANTAGES,
                eventLabel = "les_communautes",
            )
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
