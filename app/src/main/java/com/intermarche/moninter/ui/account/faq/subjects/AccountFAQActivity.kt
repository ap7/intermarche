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
        const val GO_TO_INNIT_FAQ_KEY = "go_to_innit_faq_key"
        const val FROM_RECAP_KEY = "from_recap_key"

        fun createIntent(
            source: Context,
            goToInnitFaq: Boolean = false,
            fromRecap: Boolean = false
        ) = source.intentFor<AccountFAQActivity>().apply {
            putExtra(GO_TO_INNIT_FAQ_KEY, goToInnitFaq)
            putExtra(FROM_RECAP_KEY, fromRecap)
        }
    }

    @Inject
    lateinit var factory: AccountFAQViewModelFactory
    lateinit var viewModel: AccountFAQViewModel

    private val bindings by bind<AccountFaqActivityBinding>(R.id.faq_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        val goToInnitFaq = intent?.getBooleanExtra(GO_TO_INNIT_FAQ_KEY, false) ?: false
        val fromRecap = intent?.getBooleanExtra(FROM_RECAP_KEY, false) ?: false
        viewModel = getViewModel { factory.supply() }

        bindings.model = viewModel
        viewModel.getFAQEntries(goToInnitFaq)
        viewModel.faqEntryClicked.observe(
            this,
            Observer { faqEntry ->
                faqEntry?.label?.let {
                    tagContext.updateFaqEntry(it)
                }
                goTo(
                    AccountFAQDetailActivity.createIntent(
                        this@AccountFAQActivity,
                        faqEntry,
                        fromRecap
                    )
                )
                if (goToInnitFaq) finish()
            }
        )
    }
}
