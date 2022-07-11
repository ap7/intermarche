package com.intermarche.moninter.ui.offers

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.GenericActivityNocartComposeBinding
import com.intermarche.moninter.domain.store.shop.PROMOTION_SHOP_ID
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesPlaceholderActivityCompose
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.intentFor

class CustomOffersPlaceholderActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<CustomOffersPlaceholderActivity>()
    }

    private val bindings by bind<GenericActivityNocartComposeBinding>(R.id.generic_layout_compose)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        bindings.genericComposeView.setContent {
            MonInterTheme {
                AccountAdvantagesPlaceholderActivityCompose {
                    goTo(
                        ShopActivity.createIntent(
                            this,
                            PROMOTION_SHOP_ID,
                            contextType = Type.ACCOUNT
                        )
                    )
                }
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}
