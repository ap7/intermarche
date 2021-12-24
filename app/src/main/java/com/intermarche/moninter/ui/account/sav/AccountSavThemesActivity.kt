package com.intermarche.moninter.ui.account.sav

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountSavThemesActivityBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.NavigableActivity.Type.ACCOUNT
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AccountSavThemesActivity : NavigableActivity(R.layout.account_sav_themes_activity, ACCOUNT) {

    companion object {
        const val REQUEST_SHOW_SAV = 1220
        private const val OPEN_APP_SAV_EXTRA = "open_app_sav"

        fun createIntent(source: Context, openAppSav: Boolean = false) =
            source.intentFor<AccountSavThemesActivity>().apply {
                putExtra(OPEN_APP_SAV_EXTRA, openAppSav)
            }
    }

    @Inject
    lateinit var factory: AccountSavThemesViewModelFactory

    lateinit var viewModel: AccountSavThemesViewModel
    private val binding by bind<AccountSavThemesActivityBinding>(R.id.account_sav_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        val openAppSav = intent?.getBooleanExtra(OPEN_APP_SAV_EXTRA, false)
        viewModel = getViewModel {
            factory.supply(openAppSavTheme = openAppSav ?: false, onSavThemeClick = { savTheme ->
                if (savTheme.commande) {
                    goTo(
                        OrdersListSavActivity.createIntent(this, savTheme),
                        OrdersListSavActivity.REQUEST_SEND_SAV_ORDER
                    )
                } else {
                    goTo(
                        SendMessageSavActivity.createIntent(this, savTheme = savTheme),
                        SendMessageSavActivity.REQUEST_SEND_MESSAGE_SAV_WITHOUT_ORDER
                    )
                }
            })
        }
        binding.model = viewModel
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == SendMessageSavActivity.REQUEST_SEND_MESSAGE_SAV_WITHOUT_ORDER ||
            requestCode == OrdersListSavActivity.REQUEST_SEND_SAV_ORDER
        ) {
            if (resultCode == Activity.RESULT_OK) {
                setResult(Activity.RESULT_OK)
            }
            finish()
        }
    }
}
