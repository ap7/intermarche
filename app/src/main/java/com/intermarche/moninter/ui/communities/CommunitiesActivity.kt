package com.intermarche.moninter.ui.communities

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.domain.community.CommunityStatusType
import com.intermarche.moninter.domain.store.shop.COMMUNITY_FAMILY_SHOP_ID
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.communities.babies.CommunityBabyActivity
import com.intermarche.moninter.ui.communities.families.CommunityFamilyActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject
import timber.log.Timber

class CommunitiesActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<CommunitiesActivity>()
    }

    @Inject
    lateinit var viewModelFactory: CommunitiesViewModelFactory
    private val viewModel by viewModels<CommunitiesViewModel> { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                CommunitiesScreen(viewModel, listenerCommunitiesAction)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.getStatus()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }

    private val listenerCommunitiesAction: (action: CommunitiesAction) -> Unit = {
        when (it) {
            CommunitiesAction.SeeConditions -> {
                goTo(LoyaltyTosActivity.createIntent(this, true))
            }
            CommunitiesAction.UpdateFamily -> {
                goTo(
                    CommunityFamilyActivity.createIntent(
                        this, CommunityStatusType.UPDATE,
                        viewModel.getFamilyChildren()
                    )
                )
            }
            CommunitiesAction.ExtendFamily -> {
                goTo(
                    CommunityFamilyActivity.createIntent(
                        this,
                        CommunityStatusType.EXTENSION,
                        viewModel.getFamilyChildren()
                    )
                )
            }
            CommunitiesAction.SubscribeFamily -> {
                goTo(CommunityFamilyActivity.createIntent(this, CommunityStatusType.REGISTRATION))
                tagManager.tagEvent(
                    getString(R.string.interaction_community_subscribe),
                    getString(R.string.community_family_signup_title_screen).toSlugify()
                )
            }
            CommunitiesAction.ExtendBaby,
            CommunitiesAction.SubscribeBaby -> {
                goTo(CommunityBabyActivity.createIntent(this))
                tagManager.tagEvent(
                    getString(R.string.interaction_community_subscribe),
                    getString(R.string.community_baby_activity_title).toSlugify()
                )
            }
            CommunitiesAction.ProductsBaby -> {
                Timber.d("Not implemented for now")
            }
            CommunitiesAction.ProductsFamily -> {
                goTo(
                    ShopActivity.createIntent(
                        this,
                        COMMUNITY_FAMILY_SHOP_ID,
                        contextType = Type.ACCOUNT
                    )
                )
            }
            else -> {
            }
        }
    }
}

sealed class CommunitiesAction {
    object SeeConditions : CommunitiesAction()
    object SubscribeFamily : CommunitiesAction()
    object ProductsFamily : CommunitiesAction()
    object ExtendFamily : CommunitiesAction()
    object UpdateFamily : CommunitiesAction()
    object SubscribeBaby : CommunitiesAction()
    object ProductsBaby : CommunitiesAction()
    object ExtendBaby : CommunitiesAction()
    object SubscribeBudget : CommunitiesAction()
    object ProductBudget : CommunitiesAction()
    object ExtendBudget : CommunitiesAction()
}
