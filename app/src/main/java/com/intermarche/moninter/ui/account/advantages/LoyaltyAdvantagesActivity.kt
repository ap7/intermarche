package com.intermarche.moninter.ui.account.advantages

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFormActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyLinkingActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.loyalty.GenericAdvantagesScreen
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class LoyaltyAdvantagesActivity : BaseActivity(R.layout.generic_activity_nocart_compose) {

    @Inject
    lateinit var urlEnvConfig: UrlEnvConfig

    companion object {
        fun createIntent(source: Context) =
            source.intentFor<LoyaltyAdvantagesActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                GenericAdvantagesScreen({
                    tagManager.tagEvent(
                        getString(R.string.interaction_loyalty_new_card),
                        getString(R.string.op_card),
                        eventPageName = getString(R.string.screen_sscard_has_card_choice)
                    )
                    goTo(LoyaltyFormActivity.createIntent(this, flowExpress = true))
                }, {
                    tagManager.tagEvent(
                        getString(R.string.interaction_loyalty_keep_card),
                        getString(R.string.op_card),
                        eventPageName = getString(R.string.screen_sscard_has_card_choice)
                    )
                    goTo(LoyaltyLinkingActivity.createIntent(this))
                }, {
                    openCustomTab(urlEnvConfig.loyaltyAdvantagesUrl)
                })
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}
