package com.intermarche.moninter.ui.account.faq.detail

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountFaqDetailActivityBinding
import com.intermarche.moninter.domain.faq.FAQEntry
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AccountFAQDetailActivity : BaseActivity(R.layout.account_faq_detail_activity) {

    companion object {
        const val FAQ_QUESTION_KEY = "faq_question"
        const val OVERRIDE_BACK_KEY = "override_back"

        fun createIntent(source: Context, entry: FAQEntry, overrideBack: Boolean = false) =
            source.intentFor<AccountFAQDetailActivity>().apply {
                putExtra(FAQ_QUESTION_KEY, entry)
                putExtra(OVERRIDE_BACK_KEY, overrideBack)
            }
    }

    @Inject
    lateinit var factory: AccountFAQDetailViewModelFactory
    lateinit var viewModel: AccountFAQDetailViewModel

    private val bindings by bind<AccountFaqDetailActivityBinding>(R.id.faq_details_layout)
    private lateinit var faqEntry: FAQEntry

    var overrideBack: Boolean = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        intent?.extras?.getBoolean(OVERRIDE_BACK_KEY, false)?.let {
            overrideBack = it
            if (it) toolbar?.setNavigationOnClickListener { finish() }
        }

        intent?.extras?.getParcelable<FAQEntry>(FAQ_QUESTION_KEY)?.apply {
            faqEntry = this
        }
        viewModel = getViewModel { factory.supply(faqEntry.answers) }

        bindings.model = viewModel
        title = faqEntry.label

        viewModel.customTabRedirection.observe(
            this,
            Observer {
                openCustomTab(it)
            }
        )
        viewModel.emailRedirection.observe(
            this,
            Observer {
                val emailIntent = Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", it, null))
                startActivity(Intent.createChooser(emailIntent, "Email"))
            }
        )
        viewModel.usabillaRedirection.observe(
            this,
            Observer {
                    forceLoadUsabilla(it)
            }
        )
    }

    override fun onBackPressed() {
        if (overrideBack) {
            super.onBackPressed()
        } else {
            finish()
        }
    }
}
