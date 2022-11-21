package com.intermarche.moninter.ui.mkp.selleroffer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.SellerOfferActivityBinding
import com.intermarche.moninter.domain.product.Seller
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor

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

    override val bindings by bind<SellerOfferActivityBinding>(R.id.seller_offer_activity)
    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        intent.getParcelableExtra<Seller>(SELLER_EXTRA_KEY)?.let { seller ->
            bindings.title.text = seller.name
        } ?: finish()

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
