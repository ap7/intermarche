package com.intermarche.moninter.ui.mkp.selleroffer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.SellerOfferActivityBinding
import com.intermarche.moninter.domain.product.Seller
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.mkp.sellerinfo.MkpSellerInfoActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class MkpSellerOfferActivity : BaseShoppingCartToolbarActivity(R.layout.seller_offer_activity) {
    companion object {
        const val SELLER_OFFER_SCREEN_NAME = "MkpSellerOfferActivity"

        private const val SELLER_EXTRA_KEY = "seller_key_extra"

        fun createIntent(source: Context, seller: Seller): Intent {
            return source.intentFor<MkpSellerOfferActivity>().apply {
                putExtra(SELLER_EXTRA_KEY, seller)
            }
        }
    }

    @Inject lateinit var viewModelFactoryProvider: MkpSellerOfferViewModelFactoryProvider
    private val viewModel by viewModels<MkpSellerOfferViewModel> {
        val sellerId = intent.getParcelableExtra<Seller>(SELLER_EXTRA_KEY)?.id.orEmpty()
        viewModelFactoryProvider.create(sellerId)
    }

    override val bindings by bind<SellerOfferActivityBinding>(R.id.seller_offer_activity)
    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        intent.getParcelableExtra<Seller>(SELLER_EXTRA_KEY)?.let { seller ->
            bindings.title.text = seller.name
            findViewById<ComposeView>(R.id.seller_header_info).setContent {
                val sellerScreenState = viewModel.state.collectAsState()
                MonInterTheme {
                    MkpSellerOfferScreen(
                        sellerScreenState = sellerScreenState.value,
                        onSellerOfferReviewClick = {
                            startActivity(
                                MkpSellerInfoActivity.createIntent(
                                    this,
                                    seller
                                )
                            )
                        }
                    ) { viewModel.retrySellerInfo() }
                }
            }
        } ?: finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
