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
import com.intermarche.moninter.domain.community.CommunityFamilyChild
import com.intermarche.moninter.domain.community.CommunityStatusType
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.communities.BaseCommunityAttachmentActivity
import com.intermarche.moninter.ui.communities.CommunitiesActivity
import com.intermarche.moninter.ui.communities.families.CommunityFamilyActivity
import com.intermarche.moninter.ui.communities.families.attachment.SubscriptionEvent
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.showDatePicker
import javax.inject.Inject
import kotlinx.coroutines.launch

class CommunityBabyActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        fun createIntent(
            source: Context,
            type: CommunityStatusType,
            infant: CommunityFamilyChild? = null
        ) = source.intentFor<CommunityBabyActivity>().apply {
            putExtra(CommunityFamilyActivity.KEY_TYPE_SUBSCRIPTION, type)
            putExtra(BaseCommunityAttachmentActivity.INTENT_KEY_CHILDREN, infant)
        }
    }

    @Inject
    lateinit var viewModelFactory: CommunityBabyViewModelFactory
    private val viewModel by viewModels<CommunityBabyViewModel> { viewModelFactory }

    private var datePickerDialog: DatePickerDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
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
                        goTo(CommunitiesActivity.createIntent(this@CommunityBabyActivity))
                    }
                }
            }
        }

        intent.getParcelableExtra<CommunityFamilyChild>(
            BaseCommunityAttachmentActivity.INTENT_KEY_CHILDREN
        )?.let {
            viewModel.updateBabyInfos(it)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == android.R.id.home) {
            onBackPressed()
            true
        } else super.onOptionsItemSelected(item)
    }

    private val listenerAction: (action: CommunityBabyAction) -> Unit = {
        when (it) {
            CommunityBabyAction.DisplayDate -> {
                datePickerDialog = showDatePicker(
                    listener,
                    hintDate = viewModel.getHintDateForDialog(),
                    maxDate = viewModel.getMaxDateAllowed(),
                    minDate = viewModel.getMinDateAllowed()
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
                    val type = (
                        intent.getSerializableExtra(CommunityFamilyActivity.KEY_TYPE_SUBSCRIPTION)
                            as CommunityStatusType?
                        )
                        ?: CommunityStatusType.REGISTRATION
                    viewModel.validBaby(type)
                }
            }
            CommunityBabyAction.SeeCGU -> {
                goTo(LoyaltyTosActivity.createIntent(this, true))
            }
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
    object DisplayDate : CommunityBabyAction()
    object ValidBaby : CommunityBabyAction()
    object SeeCGU : CommunityBabyAction()
}
