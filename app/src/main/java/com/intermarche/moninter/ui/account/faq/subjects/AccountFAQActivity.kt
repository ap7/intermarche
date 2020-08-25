package com.intermarche.moninter.ui.account.faq.subjects

import android.content.Context
import android.os.Bundle
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountFaqActivityBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.faq.detail.AccountFAQDetailActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AccountFAQActivity : NavigableActivity(R.layout.account_faq_activity, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<AccountFAQActivity>()
    }

    @Inject
    lateinit var factory: AccountFAQViewModelFactory
    lateinit var viewModel: AccountFAQViewModel

    private val bindings by bind<AccountFaqActivityBinding>(R.id.faq_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel = getViewModel { factory.supply() }

        bindings.model = viewModel
        viewModel.getFAQEntries()
        viewModel.faqEntryClicked.observe(this, Observer {
            goTo(AccountFAQDetailActivity.createIntent(this@AccountFAQActivity, it))
        })
    }
}
