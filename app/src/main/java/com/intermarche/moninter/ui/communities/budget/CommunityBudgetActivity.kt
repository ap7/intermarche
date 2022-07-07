package com.intermarche.moninter.ui.communities.budget

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.communities.families.attachment.SubscriptionEvent
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class CommunityBudgetActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<CommunityBudgetActivity>()
    }

    @Inject
    lateinit var viewModelFactory: CommunityBudgetViewModelFactory
    private val viewModel by viewModels<CommunityBudgetViewModel> { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                CommunityBudgetActivity(viewModel, listenerAction)
            }
        }
        lifecycleScope.launchWhenStarted {
            viewModel.singleEvent.collect {
                if (it is SubscriptionEvent.SubscriptionFailure) {
                    displaySnackbar(it.errorMessage)
                }
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == android.R.id.home) {
            onBackPressed()
            true
        } else super.onOptionsItemSelected(item)
    }

    private val listenerAction: (action: CommunityBudgetAction) -> Unit = {
        when (it) {
            CommunityBudgetAction.ValidConditions -> {
                viewModel.goToNextStep()
            }
            CommunityBudgetAction.UpdateConditionCheckbox -> {
                viewModel.updateConditions()
            }
        }
    }
}

sealed class CommunityBudgetAction {
    object UpdateConditionCheckbox : CommunityBudgetAction()
    object ValidConditions : CommunityBudgetAction()
}
