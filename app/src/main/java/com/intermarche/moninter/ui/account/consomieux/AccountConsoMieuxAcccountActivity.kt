package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountConsomieuxAccountActivityBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoPrefencesRecapActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AccountConsoMieuxAcccountActivity : NavigableActivity(R.layout.account_consomieux_account_activity, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<AccountConsoMieuxAcccountActivity>()
    }

    @Inject
    lateinit var factory: ConsoMieuxAccountViewModelFactory
    private val viewModel by viewModels<ConsoMieuxAccountViewModel> { factory }

    private val bindings by bind<AccountConsomieuxAccountActivityBinding>(R.id.conso_mieux_account_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        bindings.model = viewModel
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel.redirectionLiveData.observe(this, Observer {
            it?.let { redirection ->
                when (redirection) {
                    ConsoMieuxRedirection.PREFERENCES -> startActivity(SmartConsoPrefencesRecapActivity.createIntent(this))
                    ConsoMieuxRedirection.SAVED_MONEY -> startActivity(BilanSavedMoneyActivity.createIntent(this))
                }
            }
        })
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}
