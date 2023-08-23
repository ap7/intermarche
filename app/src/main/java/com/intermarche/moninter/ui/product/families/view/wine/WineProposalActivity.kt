package com.intermarche.moninter.ui.product.families.view.wine

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.OnBackPressedCallback
import androidx.compose.ui.platform.ComposeView
import androidx.core.content.IntentCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.ui.wine.WinePartnerProvider
import com.intermarche.moninter.ui.wine.WineShelfItem
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import javax.inject.Inject

class WineProposalActivity :
    BaseShoppingCartToolbarActivity(layoutId = R.layout.product_wine_proposal_activity) {

    companion object {
        private const val WINE_CONFIG_NAME_EXTRA_KEY = "WINE_CONFIG_NAME_EXTRA_KEY"
        fun createIntent(source: Context, configuration: WineShelfItem): Intent =
            source.intentFor<WineProposalActivity>().apply {
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra(WINE_CONFIG_NAME_EXTRA_KEY, configuration)
            }
    }

    @Inject
    lateinit var wineProvider: WinePartnerProvider
    private val wineContent: ComposeView by lazy {
        findViewById(R.id.wine_container_view)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        displayUpAsBack(true)
        showTitle(true)
        val config: WineShelfItem? = if (intent.hasExtra(WINE_CONFIG_NAME_EXTRA_KEY)) {
            IntentCompat.getParcelableExtra(
                intent,
                WINE_CONFIG_NAME_EXTRA_KEY,
                WineShelfItem::class.java,
            )
        } else {
            null
        }
        config?.let { currentWineConfig ->
            wineProvider.updateCurrentItem(currentWineConfig, wineContent)
        } ?: kotlin.run {
            finish()
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    handleBackPressed()
                }
            },
        )

        lifecycleScope.launch(Dispatchers.IO) {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                wineProvider.backNavigationResultFlow.filter { it }.collectLatest {
                    finish()
                }
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == android.R.id.home) {
            handleBackPressed()
        } else {
            super.onOptionsItemSelected(item)
        }
    }

    private fun handleBackPressed(): Boolean {
        return if (FeatureFlippingConfig.isMatchaWineEnabled()) {
            wineProvider.navigateBack()
            true
        } else {
            // in the case of a user is already in the match widget
            // and the ff turn off , we let the user to kill of the widget cause
            // in wineProvider the navigate back is conditioned with the ff
            finish()
            false
        }
    }
}
