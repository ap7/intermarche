package com.intermarche.moninter.ui.communities.budget

import android.content.Context
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.SCREEN_COMMUNITIES_BUDGET_SUCCESS
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase
import com.intermarche.moninter.domain.community.CommunityStatus
import com.intermarche.moninter.domain.community.CommunityStatusType
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.communities.CommunityBaseActivity
import com.intermarche.moninter.ui.communities.families.attachment.SubscriptionEvent
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.openFileFromUri
import javax.inject.Inject

class CommunityBudgetActivity : CommunityBaseActivity() {

    companion object {
        fun createIntent(
            source: Context,
            status: CommunityStatus,
            type: CommunityStatusType,
        ) = source.intentFor<CommunityBudgetActivity>().apply {
            putExtra(KEY_TYPE_SUBSCRIPTION, type)
            putExtra(KEY_STATUS_SUBSCRIPTION, status)
        }
    }

    @Inject
    lateinit var viewModelFactory: CommunityBudgetViewModelFactory
    private val viewModel by viewModels<CommunityBudgetViewModel> { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                CommunityBudgetActivity(viewModel, listenerAction)
            }
        }
        lifecycleScope.launchWhenStarted {
            viewModel.singleEvent.collect {
                if (it is SubscriptionEvent.SubscriptionFailure) {
                    displaySnackbar(it.errorMessage)
                } else {
                    setResult(COMMUNITIES_SUBSCRIPTION_SUCCESS_CODE)
                    tagManager.tagScreenView(SCREEN_COMMUNITIES_BUDGET_SUCCESS)
                    finish()
                }
            }
        }
        viewModel.pageChanged.observe(this) {
            setTitle(it.pageName)
            tagManager.tagScreenView(it.trackingValue)
        }
        viewModel.infosUrl.observe(this) {
            it?.let { safeUrl ->
                openCustomTab(safeUrl)
            }
        }
        viewModel.setEditModeIfNeeded((intent.getSerializableExtra(KEY_STATUS_SUBSCRIPTION) as? CommunityStatus?))
    }

    override fun onBackPressed() {
        if (viewModel.goToPreviousStepOrBack()) {
            super.onBackPressed()
        } else {
            setTitle(R.string.communities_budget_title)
        }
    }

    private val listenerAction: (action: CommunityBudgetAction) -> Unit = {

        when (it) {
            CommunityBudgetAction.SubscribeBudget -> {
                tagManager.tagEvent(
                    getString(R.string.interaction_communities_subscription_final),
                    getTrackingCommunityType(),
                )
                goToNextStep()
            }
            CommunityBudgetAction.ValidConditions -> {
                goToNextStep()
            }
            CommunityBudgetAction.UpdateConditionCheckbox -> viewModel.updateConditions()
            CommunityBudgetAction.CGU -> {
                goTo(LoyaltyTosActivity.createIntent(this, true))
            }
            is CommunityBudgetAction.DeleteFile -> viewModel.deleteAttachment(it.pos)
            CommunityBudgetAction.HelpRatio -> {
                viewModel.getBudgetAttachmentUrl()
            }
            is CommunityBudgetAction.SeeFile -> openFileFromUri(viewModel.getAttachment(it.pos))
            CommunityBudgetAction.UploadFile -> addAttachment()
            CommunityBudgetAction.ExtendConditionsText -> viewModel.updateTextConditionsVisibility()
            CommunityBudgetAction.ClickConditionsLink -> goToPersonalData()
        }
    }

    private fun goToNextStep() {
        val type = (intent.getSerializableExtra(KEY_TYPE_SUBSCRIPTION) as CommunityStatusType?)
            ?: CommunityStatusType.REGISTRATION
        viewModel.goToNextStep(type)
    }

    override fun getBaseCommunityViewModel() = viewModel

    override fun getCancelCommunityType() = CommunityFamilyUseCase.COMMUNITY_TYPE_BUDGET
    override fun getTrackingCommunityType() = COMMUNITIES_INTERACTION_BUDGET
}

sealed class CommunityBudgetAction {
    object UpdateConditionCheckbox : CommunityBudgetAction()
    object ValidConditions : CommunityBudgetAction()
    object HelpRatio : CommunityBudgetAction()
    object ExtendConditionsText : CommunityBudgetAction()
    object ClickConditionsLink : CommunityBudgetAction()
    object UploadFile : CommunityBudgetAction()
    class SeeFile(val pos: Int) : CommunityBudgetAction()
    class DeleteFile(val pos: Int) : CommunityBudgetAction()
    object SubscribeBudget : CommunityBudgetAction()
    object CGU : CommunityBudgetAction()
}
