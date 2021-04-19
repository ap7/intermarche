package com.intermarche.moninter.ui.account.consomieux

import android.animation.ValueAnimator
import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.core.view.animation.PathInterpolatorCompat
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.BilanSpendableActivityBinding
import com.intermarche.moninter.domain.store.shop.PROMOTION_SHOP_ID
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class BilanConsoSpendableActivity : NavigableActivity(R.layout.bilan_spendable_activity, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<BilanConsoSpendableActivity>()
    }

    @Inject
    lateinit var factory: BilanConsoSpendableViewModelFactory
    private val viewModel by viewModels<BilanConsoSpendableViewModel> { factory }


    private val bindings by bind<BilanSpendableActivityBinding>(R.id.bilan_spendable_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        bindings.model = viewModel
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel.livedataRedirection.observe(this, Observer {
            it?.let { redirection ->
                when (redirection) {
                    SavingsRedirection.SHOPPING -> {
                        goTo(ShopActivity.createIntent(this, PROMOTION_SHOP_ID, contextType = Type.ACCOUNT))
                    }
                    SavingsRedirection.FID -> {
                        goTo(LoyaltyActivity.createIntent(this, Type.ACCOUNT))
                    }
                }
            }
        })

        viewModel.totalSpendableReceived.observe(this, Observer { amount ->
            val animator = ValueAnimator.ofFloat(0f, amount.toFloat())
            animator.duration = 1000
            animator.addUpdateListener {
                viewModel.updateTotalSavings(it.animatedValue.toString())
            }
            animator.interpolator = PathInterpolatorCompat.create(0.42f, 0f, 1f, 1f)
            animator.start()
        })
        lifecycle.addObserver(viewModel)
        viewModel.trackingScreen.observe(this, Observer {
            tagManager.tagScreenView(this, it)
        })
        viewModel.trackingInteraction.observe(this, Observer {
            tagManager.tagEvent(this, getString(it.first), it.second)
        })

    }

    override fun sendScreenTag() {
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}
