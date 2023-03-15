package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.databinding.BilanSavingsActivityBinding
import com.intermarche.moninter.domain.store.shop.PROMOTION_SHOP_ID
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class BilanConsoSavingsActivity : NavigableActivity(R.layout.bilan_savings_activity, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<BilanConsoSavingsActivity>()
    }

    @Inject
    lateinit var factory: BilanConsoSavingsViewModelFactory
    private val viewModel by viewModels<BilanConsoSavingsViewModel> { factory }

    private val bindings by bind<BilanSavingsActivityBinding>(R.id.bilan_saved_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        bindings.model = viewModel
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel.livedataRedirection.observe(
            this,
            Observer {
                it?.let { redirection ->
                    when (redirection) {
                        SavingsRedirection.SHOPPING -> {
                            goTo(
                                ShopActivity.createIntent(
                                    this,
                                    PROMOTION_SHOP_ID,
                                    contextType = Type.ACCOUNT
                                )
                            )
                        }
                        SavingsRedirection.FID -> {
                            goTo(AccountAdvantagesActivity.createIntent(this))
                        }
                        SavingsRedirection.QUESTIONNAIRE -> Unit
                    }
                }
            }
        )
        lifecycle.addObserver(viewModel)
        viewModel.trackingScreen.observe(
            this,
            Observer {
                tagManager.tagScreenView(it)
            }
        )
        viewModel.trackingInteraction.observe(
            this,
            Observer {
                tagManager.tagEvent(getString(it.first), it.second)
            }
        )
        viewModel.shouldAlertUserAboutSavings.observe(
            this,
            Observer {
                if (it) {
                    showAlertDialog {
                        setTitle(getString(R.string.checkout_warning_title))
                        setMessage(getString(R.string.conso_mieux_savings_alert_pdv))
                        setCancelable(true)
                        setPositiveButton(getString(R.string.ok)) { dialogInterface, _ ->
                            dialogInterface.dismiss()
                        }
                    }
                }
            }
        )
        viewModel.dateSelected.observe(
            this,
            Observer {
                tagManager.tagEvent(
                    getString(R.string.interaction_details_conso_date),
                    getString(it.wording).toSlugify()
                )
                viewModel.loadInfos()
            }
        )
    }

    override fun sendScreenTag() {
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}
