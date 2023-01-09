package com.intermarche.moninter.ui.communities

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_COMMUNITIES_CGU
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase.Companion.COMMUNITY_TYPE_BABY
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase.Companion.COMMUNITY_TYPE_BUDGET
import com.intermarche.moninter.domain.community.CommunityStatus
import com.intermarche.moninter.domain.community.CommunityStatusType
import com.intermarche.moninter.domain.community.CommunityType
import com.intermarche.moninter.domain.store.shop.COMMUNITY_BABY_SHOP_ID
import com.intermarche.moninter.domain.store.shop.COMMUNITY_FAMILY_SHOP_ID
import com.intermarche.moninter.domain.store.shop.PROMOTION_SHOP_ID
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesActivity
import com.intermarche.moninter.ui.communities.CommunityBaseActivity.Companion.COMMUNITIES_CANCELLATION_SUCCESS_CODE
import com.intermarche.moninter.ui.communities.CommunityBaseActivity.Companion.KEY_TYPE_SUBSCRIPTION
import com.intermarche.moninter.ui.communities.babies.CommunityBabyActivity
import com.intermarche.moninter.ui.communities.budget.CommunityBudgetActivity
import com.intermarche.moninter.ui.communities.budget.CommunityBudgetHubScreen
import com.intermarche.moninter.ui.communities.families.CommunityFamilyActivity
import com.intermarche.moninter.ui.communities.families.attachment.CommunityFamilyAttachmentActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class CommunitiesActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        const val BUDGET_ONLY_COMMUNITY = "budget_community"

        fun createIntent(
            source: Context,
            budget: Boolean
        ) = source.intentFor<CommunitiesActivity>().apply {
            putExtra(BUDGET_ONLY_COMMUNITY, budget)
        }
    }

    @Inject
    lateinit var viewModelFactory: CommunitiesViewModelFactory
    private val viewModel by viewModels<CommunitiesViewModel> { viewModelFactory }

    private val startForResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == COMMUNITIES_CANCELLATION_SUCCESS_CODE) {
            val wording = when (result.data?.getStringExtra(KEY_TYPE_SUBSCRIPTION)) {
                COMMUNITY_TYPE_BABY -> R.string.community_status_unsubscribe_baby
                COMMUNITY_TYPE_BUDGET -> R.string.community_status_unsubscribe_budget
                else -> R.string.community_status_unsubscribe_family
            }
            displaySnackbar(wording)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        val budgetOnly = intent.getBooleanExtra(BUDGET_ONLY_COMMUNITY, false)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                if (budgetOnly) {
                    CommunityBudgetHubScreen(viewModel, listenerCommunitiesAction)
                } else {
                    CommunitiesScreen(viewModel, listenerCommunitiesAction)
                }
            }
        }
        if (budgetOnly) setTitle(R.string.communities_budget_title)
    }

    override fun onResume() {
        super.onResume()
        viewModel.getStatus()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }

    override fun onBackPressed() {
        handleBack(AccountAdvantagesActivity.createIntent(this))
    }

    private val listenerCommunitiesAction: (action: CommunitiesAction) -> Unit = {
        when (it) {
            CommunitiesAction.SeeConditions -> {
                tagManager.tagScreenView(SCREEN_COMMUNITIES_CGU)
                goTo(LoyaltyTosActivity.createIntent(this, true))
            }
            is CommunitiesAction.Update,
            is CommunitiesAction.Extend,
            is CommunitiesAction.ExtendAttachment -> {
                val intent = when (it.type) {
                    CommunityType.BIG_FAMILY -> {
                        val status = viewModel.getCommunityStatus(CommunityType.BIG_FAMILY)
                        if (status == CommunityStatus.REFUSE) {
                            CommunityFamilyAttachmentActivity.createIntent(
                                this,
                                viewModel.getFamilyChildren(),
                                viewModel.getApiTypeFromCommunityType(CommunityType.BIG_FAMILY)
                            )
                        } else {
                            CommunityFamilyActivity.createIntent(
                                this,
                                viewModel.getCommunityStatus(CommunityType.BIG_FAMILY),
                                viewModel.getApiTypeFromCommunityType(CommunityType.BIG_FAMILY),
                                viewModel.getFamilyChildren()
                            )
                        }
                    }
                    CommunityType.BABY -> {
                        val babyInfos = if (it is CommunitiesAction.Update)
                            viewModel.getBabyInfos() else null
                        CommunityBabyActivity.createIntent(
                            this,
                            viewModel.getCommunityStatus(CommunityType.BABY),
                            viewModel.getApiTypeFromCommunityType(CommunityType.BABY),
                            babyInfos
                        )
                    }
                    CommunityType.LIMITED_BUDGET -> CommunityBudgetActivity.createIntent(
                        this,
                        viewModel.getCommunityStatus(CommunityType.LIMITED_BUDGET),
                        viewModel.getApiTypeFromCommunityType(CommunityType.LIMITED_BUDGET),
                    )
                }
                startForResult.launch(intent)
            }
            is CommunitiesAction.Products -> {
                val idShop = when (it.type) {
                    CommunityType.BIG_FAMILY -> COMMUNITY_FAMILY_SHOP_ID
                    CommunityType.BABY -> COMMUNITY_BABY_SHOP_ID
                    CommunityType.LIMITED_BUDGET -> PROMOTION_SHOP_ID
                }
                goTo(
                    ShopActivity.createIntent(
                        this,
                        idShop,
                        contextType = Type.ACCOUNT
                    )
                )
            }
            is CommunitiesAction.Subscribe -> {
                val intent = when (it.type) {
                    CommunityType.BIG_FAMILY -> {
                        tagManager.tagEvent(
                            getString(R.string.interaction_community_subscribe),
                            getString(R.string.community_family_signup_title_screen).toSlugify()
                        )
                        CommunityFamilyActivity.createIntent(
                            this,
                            CommunityStatus.INCONNU,
                            CommunityStatusType.REGISTRATION
                        )
                    }
                    CommunityType.BABY -> {
                        tagManager.tagEvent(
                            getString(R.string.interaction_community_subscribe),
                            getString(R.string.community_baby_activity_title).toSlugify()
                        )
                        CommunityBabyActivity.createIntent(
                            this,
                            CommunityStatus.INCONNU,
                            CommunityStatusType.REGISTRATION
                        )
                    }
                    CommunityType.LIMITED_BUDGET -> {
                        CommunityBudgetActivity.createIntent(
                            this,
                            CommunityStatus.INCONNU,
                            CommunityStatusType.REGISTRATION
                        )
                    }
                }
                startForResult.launch(intent)
            }
            CommunitiesAction.Retry -> viewModel.getStatus()
        }
    }
}

sealed class CommunitiesAction(val type: CommunityType = CommunityType.BIG_FAMILY) {
    object SeeConditions : CommunitiesAction()
    object Retry : CommunitiesAction()
    class Subscribe(type: CommunityType) : CommunitiesAction(type)
    class Products(type: CommunityType) : CommunitiesAction(type)
    class Extend(type: CommunityType) : CommunitiesAction(type)
    class ExtendAttachment(type: CommunityType) : CommunitiesAction(type)
    class Update(type: CommunityType) : CommunitiesAction(type)
}
