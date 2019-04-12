package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.AccountSavThemesActivityBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.NavigableActivity.Type.ACCOUNT
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AccountSavThemesActivity : NavigableActivity(R.layout.account_sav_themes_activity, ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<AccountSavThemesActivity>()
    }

    @Inject override lateinit var tagManager: TagManager
    @Inject lateinit var factory: AccountSavThemesViewModelFactory

    lateinit var viewModel: AccountSavThemesViewModel
    private val binding by bind<AccountSavThemesActivityBinding>(R.id.account_sav_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        viewModel = getViewModel {
            factory.supply()
        }
        binding.model = viewModel
    }
}