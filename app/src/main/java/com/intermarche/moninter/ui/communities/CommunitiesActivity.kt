package com.intermarche.moninter.ui.communities

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.domain.community.CommunityStatusType
import com.intermarche.moninter.domain.community.CommunityType
import com.intermarche.moninter.domain.store.shop.COMMUNITY_BABY_SHOP_ID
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
            is CommunitiesAction.Update -> {
                val intent = if (it.type == CommunityType.BIG_FAMILY) {
                    CommunityFamilyActivity.createIntent(
                        this,
                        viewModel.getApiTypeFromCommunityType(CommunityType.BIG_FAMILY),
                        viewModel.getFamilyChildren()
                    )
                } else {
                    CommunityBabyActivity.createIntent(
                        this,
                        viewModel.getApiTypeFromCommunityType(CommunityType.BABY),
                        viewModel.getBabyInfos()
                    )
                }
                goTo(intent)
            }
            is CommunitiesAction.Extend,
            is CommunitiesAction.ExtendAttachment -> {
                val intent = if (it.type == CommunityType.BIG_FAMILY) {
                    CommunityFamilyActivity.createIntent(
                        this,
                        viewModel.getApiTypeFromCommunityType(CommunityType.BIG_FAMILY),
                        viewModel.getFamilyChildren()
                    )
                } else {
                    CommunityBabyActivity.createIntent(
                        this,
                        viewModel.getApiTypeFromCommunityType(CommunityType.BABY)
                    )
                }
                goTo(intent)
            }
            is CommunitiesAction.Products -> {
                val idShop = if (it.type == CommunityType.BIG_FAMILY) COMMUNITY_FAMILY_SHOP_ID
                else COMMUNITY_BABY_SHOP_ID
                goTo(
                    ShopActivity.createIntent(
                        this,
                        idShop,
                        contextType = Type.ACCOUNT
                    )
                )
            }
            is CommunitiesAction.Subscribe -> {
                if (it.type == CommunityType.BIG_FAMILY) {
                    goTo(
                        CommunityFamilyActivity.createIntent(
                            this,
                            CommunityStatusType.REGISTRATION
                        )
                    )
                    tagManager.tagEvent(
                        getString(R.string.interaction_community_subscribe),
                        getString(R.string.community_family_signup_title_screen).toSlugify()
                    )
                } else {
                    goTo(
                        CommunityBabyActivity.createIntent(
                            this, CommunityStatusType.REGISTRATION
                        )
                    )
                    tagManager.tagEvent(
                        getString(R.string.interaction_community_subscribe),
                        getString(R.string.community_baby_activity_title).toSlugify()
                    )
                }
            }
        }
    }
}

sealed class CommunitiesAction(val type: CommunityType = CommunityType.BIG_FAMILY) {
    object SeeConditions : CommunitiesAction()
    class Subscribe(type: CommunityType) : CommunitiesAction(type)
    class Products(type: CommunityType) : CommunitiesAction(type)
    class Extend(type: CommunityType) : CommunitiesAction(type)
    class ExtendAttachment(type: CommunityType) : CommunitiesAction(type)
    class Update(type: CommunityType) : CommunitiesAction(type)
}
