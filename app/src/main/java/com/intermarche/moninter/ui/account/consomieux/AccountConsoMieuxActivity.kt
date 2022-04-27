package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.core.view.doOnLayout
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountConsomieuxActivityBinding
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.USABILLA_FORM_ID_BILANCONSO
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoPrefencesRecapActivity
import com.intermarche.moninter.ui.usabilla.UsabillaViewWrapper
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.usabilla.sdk.ubform.sdk.entity.FeedbackResult
import javax.inject.Inject
import kotlin.math.abs

class AccountConsoMieuxActivity :
    NavigableActivity(R.layout.account_consomieux_activity, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<AccountConsoMieuxActivity>()
    }

    @Inject
    lateinit var factory: AccountConsoMieuxViewModelFactory
    private val viewModel by viewModels<AccountConsoMieuxViewModel> { factory }

    private val bindings by bind<AccountConsomieuxActivityBinding>(R.id.conso_mieux_account_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        bindings.model = viewModel
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar?.setNavigationOnClickListener { finish() }

        viewModel.redirectionLiveData.observe(
            this,
            Observer {
                it?.let { redirection ->
                    tagManager.tagEvent(
                        appellant = getString(R.string.interaction_sous_rubrique_mon_compte),
                        eventLabel = redirection.eventName
                    )
                    when (redirection) {
                        ConsoMieuxRedirection.PREFERENCES -> startActivity(
                            SmartConsoPrefencesRecapActivity.createIntent(this)
                        )
                        ConsoMieuxRedirection.SAVINGS -> startActivity(
                            BilanConsoSavingsActivity.createIntent(
                                this
                            )
                        )
                        ConsoMieuxRedirection.SPENDABLE -> startActivity(
                            BilanConsoSpendableActivity.createIntent(
                                this
                            )
                        )
                        ConsoMieuxRedirection.PRODUCTS -> startActivity(
                            BilanConsoReportsActivity.createIntent(
                                this
                            )
                        )
                        ConsoMieuxRedirection.LOYALTY -> goTo(
                            LoyaltyActivity.createIntent(
                                this,
                                Type.ACCOUNT
                            )
                        )
                    }
                }
            }
        )
        bindings.usabillaCta.doOnLayout {
            it.apply {
                rotation = 270.toFloat()
                translationX = ((abs(width - height) / 2)).toFloat()
                if (visibility != View.VISIBLE) {
                    visibility = View.GONE
                }
            }
        }
        usabillaCta = UsabillaViewWrapper(bindings.usabillaCta)
        loadUsabillaConsomieux()
    }

    override fun onUsabillaFormClosed(feedbackResult: FeedbackResult?) {
        super.onUsabillaFormClosed(feedbackResult)
        loadUsabillaConsomieux()
    }

    private fun loadUsabillaConsomieux() {
        if (FeatureFlippingConfig.isIntercalaireConsomieuxEnabled()) {
            loadUsabilla(USABILLA_FORM_ID_BILANCONSO)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }

    override fun onBackPressed() {
        handleBack(AccountActivity.createIntent(this))
    }
}
