package com.intermarche.moninter.ui.communities.budget

import android.content.Context
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.shop.PROMOTION_SHOP_ID
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.communities.BaseCommunityAttachmentActivity
import com.intermarche.moninter.ui.communities.CommunitiesAction
import com.intermarche.moninter.ui.communities.families.attachment.SubscriptionEvent
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.openFileFromUri
import javax.inject.Inject

class CommunityBudgetActivity : BaseCommunityAttachmentActivity() {

    companion object {
        fun createIntent(source: Context) = source.intentFor<CommunityBudgetActivity>()
    }

    @Inject
    lateinit var viewModelFactory: CommunityBudgetViewModelFactory
    private val viewModel by viewModels<CommunityBudgetViewModel> { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                CommunityBudgetActivity(viewModel, listenerStatus, listenerAction)
            }
        }
        lifecycleScope.launchWhenStarted {
            viewModel.singleEvent.collect {
                if (it is SubscriptionEvent.SubscriptionFailure) {
                    displaySnackbar(it.errorMessage)
                }
            }
        }
        viewModel.activityNameId.observe(this) {
            setTitle(it)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.getStatus()
    }

    override fun onBackPressed() {
        if (viewModel.goToPreviousStepOrBack()) super.onBackPressed()
        else {
            setTitle(R.string.communities_budget_title)
        }
    }

    private val listenerAction: (action: CommunityBudgetAction) -> Unit = {
        when (it) {
            CommunityBudgetAction.ValidConditions -> viewModel.goToNextStep()
            CommunityBudgetAction.UpdateConditionCheckbox -> viewModel.updateConditions()
            CommunityBudgetAction.CGU -> {
                goTo(LoyaltyTosActivity.createIntent(this, true))
            }
            is CommunityBudgetAction.DeleteFile -> viewModel.deleteAttachment(it.pos)
            CommunityBudgetAction.HelpRatio -> {}
            is CommunityBudgetAction.SeeFile -> openFileFromUri(viewModel.getAttachment(it.pos))
            CommunityBudgetAction.SubscribeBudget -> viewModel.goToNextStep()
            CommunityBudgetAction.UploadFile -> addAttachment()
        }
    }

    private val listenerStatus: (action: CommunitiesAction) -> Unit = {
        when (it) {
            is CommunitiesAction.Extend,
            is CommunitiesAction.ExtendAttachment,
            is CommunitiesAction.Update,
            is CommunitiesAction.Subscribe -> viewModel.goToNextStep()
            is CommunitiesAction.Products -> goTo(
                ShopActivity.createIntent(
                    this,
                    PROMOTION_SHOP_ID,
                    contextType = Type.ACCOUNT
                )
            )
            CommunitiesAction.SeeConditions -> goTo(LoyaltyTosActivity.createIntent(this, true))
        }
    }

    override fun getBaseCommunityAttachmentViewModel() = viewModel
}

sealed class CommunityBudgetAction {
    object UpdateConditionCheckbox : CommunityBudgetAction()
    object ValidConditions : CommunityBudgetAction()
    object HelpRatio : CommunityBudgetAction()
    object UploadFile : CommunityBudgetAction()
    class SeeFile(val pos: Int) : CommunityBudgetAction()
    class DeleteFile(val pos: Int) : CommunityBudgetAction()
    object SubscribeBudget : CommunityBudgetAction()
    object CGU : CommunityBudgetAction()
}
