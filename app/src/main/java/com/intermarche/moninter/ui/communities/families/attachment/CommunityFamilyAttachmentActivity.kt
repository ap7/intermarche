package com.intermarche.moninter.ui.communities.families.attachment

import android.content.Context
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_COMMUNITIES_FAM_SUCCESS
import com.intermarche.moninter.domain.community.CommunityFamilyChild
import com.intermarche.moninter.domain.community.CommunityStatusType
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.communities.CommunityBaseActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.openFileFromUri
import javax.inject.Inject

class CommunityFamilyAttachmentActivity : CommunityBaseActivity() {

    companion object {
        fun createIntent(
            source: Context,
            children: List<CommunityFamilyChild>,
            type: CommunityStatusType
        ) =
            source.intentFor<CommunityFamilyAttachmentActivity>().apply {
                putExtra(KEY_TYPE_SUBSCRIPTION, type)
                putParcelableArrayListExtra(INTENT_KEY_CHILDREN, ArrayList(children))
            }
    }

    @Inject
    lateinit var viewModelFactory: CommunityFamilyAttachmentViewModelFactory
    private val viewModel by viewModels<CommunityFamilyAttachmentViewModel> { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                CommunityFamilyAttachmentActivity(viewModel, listenerAction)
            }
        }
        viewModel.storeChildren(
            intent.getParcelableArrayListExtra<CommunityFamilyChild>(
                INTENT_KEY_CHILDREN
            )
        )

        lifecycleScope.launchWhenStarted {
            viewModel.singleEvent.collect {
                if (it is SubscriptionEvent.SubscriptionFailure) {
                    displaySnackbar(it.errorMessage)
                } else {
                    setResult(COMMUNITIES_SUBSCRIPTION_SUCCESS_CODE)
                    tagManager.tagScreenView(SCREEN_COMMUNITIES_FAM_SUCCESS)
                    finish()
                }
            }
        }
        viewModel.infosUrl.observe(this) {
            it?.let { safeUrl ->
                openCustomTab(safeUrl)
            }
        }
    }

    private val listenerAction: (action: CommunityFamilyAttachmentAction) -> Unit = {
        when (it) {
            CommunityFamilyAttachmentAction.AddAttachment -> {
                addAttachment()
            }
            is CommunityFamilyAttachmentAction.DeleteAttachment -> {
                viewModel.deleteAttachment(it.pos)
            }
            is CommunityFamilyAttachmentAction.SeeAttachment -> {
                openFileFromUri(viewModel.getAttachment(it.pos))
            }
            CommunityFamilyAttachmentAction.ValidateAttachments -> {
                tagManager.tagEvent(
                    getString(R.string.interaction_communities_subscription_final),
                    getTrackingCommunityType()
                )
                viewModel.validateSubscription(
                    (
                        intent.getSerializableExtra(KEY_TYPE_SUBSCRIPTION) as CommunityStatusType?
                        ) ?: CommunityStatusType.REGISTRATION
                )
            }
            CommunityFamilyAttachmentAction.DownloadExample -> {
                viewModel.getFamilyAttachmentUrl()
            }
            CommunityFamilyAttachmentAction.SeeCGU -> {
                goTo(LoyaltyTosActivity.createIntent(this, true))
            }
            CommunityFamilyAttachmentAction.ExtendConditionsText -> viewModel.updateTextConditionsVisibility()
            CommunityFamilyAttachmentAction.SeeConditionsLink -> goToPersonalData()
        }
    }

    override fun getBaseCommunityViewModel() = viewModel
}

sealed class CommunityFamilyAttachmentAction {
    object AddAttachment : CommunityFamilyAttachmentAction()
    object ValidateAttachments : CommunityFamilyAttachmentAction()
    object DownloadExample : CommunityFamilyAttachmentAction()
    object SeeCGU : CommunityFamilyAttachmentAction()
    class DeleteAttachment(val pos: Int) : CommunityFamilyAttachmentAction()
    class SeeAttachment(val pos: Int) : CommunityFamilyAttachmentAction()
    object ExtendConditionsText : CommunityFamilyAttachmentAction()
    object SeeConditionsLink : CommunityFamilyAttachmentAction()
}
