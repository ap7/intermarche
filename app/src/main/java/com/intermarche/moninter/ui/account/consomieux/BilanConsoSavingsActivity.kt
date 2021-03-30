package com.intermarche.moninter.ui.account.consomieux

import android.animation.ValueAnimator
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.core.view.animation.PathInterpolatorCompat
import androidx.lifecycle.Observer
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.BilanSavingsActivityBinding
import com.intermarche.moninter.system.LOYALTY_PATH
import com.intermarche.moninter.system.SHOPS_PROMOS_PATH
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.PriceFormatter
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

        viewModel.getSavings()
        viewModel.livedataRedirection.observe(this, Observer {
            it?.let { redirection ->
                when (redirection) {
                    SavingsRedirection.SHOPPING -> {
                        redirectToDeeplink(SHOPS_PROMOS_PATH)
                    }
                    SavingsRedirection.FID -> {
                        redirectToDeeplink(LOYALTY_PATH)
                    }
                }
            }
        })
        viewModel.totalSavingsReceived.observe(this, Observer { amount ->
            val animator = ValueAnimator.ofFloat(0f, amount.toFloat())
            animator.duration = 1000
            animator.addUpdateListener {
                viewModel.updateTotalSavings(it.animatedValue.toString())
            }
            animator.interpolator = PathInterpolatorCompat.create(0.42f, 0f, 1f, 1f)
            animator.start()
        })
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}
