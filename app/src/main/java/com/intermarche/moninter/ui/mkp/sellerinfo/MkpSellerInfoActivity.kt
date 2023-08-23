package com.intermarche.moninter.ui.mkp.sellerinfo

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Seller
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.mkp.selleroffer.MkpSellerOfferActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class MkpSellerInfoActivity : BaseActivity(R.layout.generic_activity_nocart_compose) {
    companion object {
        private const val SELLER_EXTRA_KEY = "seller_key_extra"
        fun createIntent(source: Context, seller: Seller): Intent {
            return source.intentFor<MkpSellerInfoActivity>().apply {
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra(SELLER_EXTRA_KEY, seller)
            }
        }
    }

    @Inject
    lateinit var viewModelFactoryProvider: MkpSellerInfoViewModelFactoryProvider
    lateinit var sellerId: String
    val viewModel by viewModels<MkpSellerInfoViewModel> {
        viewModelFactoryProvider.create(sellerId = sellerId)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        intent.getParcelableExtra<Seller>(SELLER_EXTRA_KEY)?.let { seller ->
            val name = seller.name
            val id = seller.id
            if (name != null && id != null) {
                sellerId = id
                supportActionBar?.title = name
                findViewById<ComposeView>(R.id.generic_compose_view).setContent {
                    MonInterTheme {
                        val mkpSellerInfoState = viewModel.state.collectAsStateWithLifecycle()
                        MkpSellerInfoScreen(
                            sellerInfoContentState = mkpSellerInfoState.value,
                            onRetry = {
                                viewModel.refreshScreen()
                            },
                            seeAllReviews = {
                                startActivity(
                                    MkpSellerEvaluationsListActivity.createIntent(
                                        this,
                                        id,
                                        it?.toFloat() ?: seller.ratings?.rate,
                                    ),
                                )
                            },
                            seeSellerShop = {
                                goTo(MkpSellerOfferActivity.createIntent(this, seller))
                                tagManager.tagInteractionSellerOfferClick(sellerName = name)
                            },
                        )
                    }
                }
            } else {
                finish()
            }
        } ?: finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
