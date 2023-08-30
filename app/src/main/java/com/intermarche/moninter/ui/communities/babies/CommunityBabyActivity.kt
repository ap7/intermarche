package com.intermarche.moninter.ui.communities.babies

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.SCREEN_COMMUNITIES_BABY_SUCCESS
import com.intermarche.moninter.domain.community.CommunityFamilyChild
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase
import com.intermarche.moninter.domain.community.CommunityStatus
import com.intermarche.moninter.domain.community.CommunityStatusType
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.communities.CommunityBaseActivity
import com.intermarche.moninter.ui.communities.families.attachment.SubscriptionEvent
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.showDatePicker
import kotlinx.coroutines.launch
import javax.inject.Inject

class CommunityBabyActivity : CommunityBaseActivity() {

    companion object {
        fun createIntent(
            source: Context,
            status: CommunityStatus,
            type: CommunityStatusType,
            infant: CommunityFamilyChild? = null,
        ) = source.intentFor<CommunityBabyActivity>().apply {
            putExtra(KEY_TYPE_SUBSCRIPTION, type)
            putExtra(KEY_STATUS_SUBSCRIPTION, status)
            putExtra(INTENT_KEY_CHILDREN, infant)
        }
    }

    @Inject
    lateinit var viewModelFactory: CommunityBabyViewModelFactory
    private val viewModel by viewModels<CommunityBabyViewModel> { viewModelFactory }

    private var datePickerDialog: DatePickerDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                CommunityBabyActivity(viewModel, listenerAction)
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.singleEvent.collect {
                    if (it is SubscriptionEvent.SubscriptionFailure) {
                        displaySnackbar(it.errorMessage)
                    } else {
                        setResult(COMMUNITIES_SUBSCRIPTION_SUCCESS_CODE)
                        tagManager.tagScreenView(SCREEN_COMMUNITIES_BABY_SUCCESS)
                        finish()
                    }
                }
            }
        }

        intent.getParcelableExtra<CommunityFamilyChild>(
            CommunityBaseActivity.INTENT_KEY_CHILDREN,
        )?.let {
            viewModel.updateBabyInfos(it)
        }
    }

    override fun getBaseCommunityViewModel() = viewModel

    override fun getCancelCommunityType() = CommunityFamilyUseCase.COMMUNITY_TYPE_BABY
    override fun getTrackingCommunityType() = COMMUNITIES_INTERACTION_BABY

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == android.R.id.home) {
            onBackPressed()
            true
        } else {
            super.onOptionsItemSelected(item)
        }
    }

    private val listenerAction: (action: CommunityBabyAction) -> Unit = {
        when (it) {
            CommunityBabyAction.DisplayDate -> {
                datePickerDialog = showDatePicker(
                    listener,
                    hintDate = viewModel.getHintDateForDialog(),
                    maxDate = viewModel.getMaxDateAllowed(),
                    minDate = viewModel.getMinDateAllowed(),
                )
            }
            is CommunityBabyAction.UpdateBabyName -> {
                viewModel.updateName(it.value)
            }
            is CommunityBabyAction.UpdatePregnancy -> {
                viewModel.updatePregnancy()
            }
            CommunityBabyAction.ValidBaby -> {
                if (!viewModel.hasErrors()) {
                    tagManager.tagEvent(
                        getString(R.string.interaction_communities_subscription_final),
                        getTrackingCommunityType(),
                    )
                    val type = (
                        intent.getSerializableExtra(KEY_TYPE_SUBSCRIPTION)
                            as? CommunityStatusType
                        )
                        ?: CommunityStatusType.REGISTRATION
                    viewModel.validBaby(type)
                }
            }
            CommunityBabyAction.SeeCGU -> {
                goTo(LoyaltyTosActivity.createIntent(this, true))
            }
            CommunityBabyAction.ExtendConditionsText -> viewModel.updateBabyConditionsVisibility()
            CommunityBabyAction.ClickConditionsLink -> goToPersonalData()
        }
    }

    override fun onPause() {
        super.onPause()
        datePickerDialog?.dismiss()
        datePickerDialog = null
    }

    val listener = DatePickerDialog.OnDateSetListener { _, year, monthOfYear, dayOfMonth ->
        viewModel.updateBirthDate(year, monthOfYear, dayOfMonth)
    }
}

sealed class CommunityBabyAction {
    object UpdatePregnancy : CommunityBabyAction()
    class UpdateBabyName(val value: String) : CommunityBabyAction()
    object ExtendConditionsText : CommunityBabyAction()
    object ClickConditionsLink : CommunityBabyAction()
    object DisplayDate : CommunityBabyAction()
    object ValidBaby : CommunityBabyAction()
    object SeeCGU : CommunityBabyAction()
}
