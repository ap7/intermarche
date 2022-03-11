package com.intermarche.moninter.ui.account.legal.notice

import android.content.Context
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.legal.notice.ui.LegalNoticeAction
import com.intermarche.moninter.ui.account.legal.notice.ui.LegalNoticeCompose
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AccountLegalNoticeActivity :
    NavigableActivity(R.layout.account_legal_notice_activity, Type.ACCOUNT) {

    companion object {
        const val SCREEN_NAME_LEGAL_NOTICE_ITM = "screen_legal_notice_itm"
        const val SCREEN_NAME_LEGAL_NOTICE_MKP = "screen_legal_notice_mkp"
        fun createIntent(source: Context) = source.intentFor<AccountLegalNoticeActivity>()
    }

    @Inject
    lateinit var viewModelFactory: AccountLegalNoticeViewModelFactory
    private val viewModel by viewModels<AccountLegalNoticeViewModel> { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signUpComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.account_legal_notice_layout).setContent {
            LegalNoticeCompose(viewModel.uiState) { action ->
                when (action) {
                    is LegalNoticeAction.NavigateToWebTab -> {
                        openCustomTab(action.url)
                    }
                    is LegalNoticeAction.NavigateToCguFid -> goTo(
                        LoyaltyTosActivity.createIntent(this, true)
                    )
                }
                tagManager.tagEvent(
                    appellant = getString(R.string.interaction_sous_rubrique_mon_compte),
                    eventLabel = action.type.interactionTag
                )
                action.type.screenName?.let {
                    tagManager.tagScreenView(it)
                }
            }
        }
    }
}
