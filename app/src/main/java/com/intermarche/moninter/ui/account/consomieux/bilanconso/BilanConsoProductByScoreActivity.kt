package com.intermarche.moninter.ui.account.consomieux.bilanconso

import android.app.Activity
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.BilanConsoProductsScoreActivityBinding
import com.intermarche.moninter.domain.bilanconso.AlternativesProductSource
import com.intermarche.moninter.domain.bilanconso.BilanConsoReportEntry
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.consomieux.BilanConsoDateSelected
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class BilanConsoProductByScoreActivity :
    BaseActivity(R.layout.bilan_conso_products_score_activity) {

    companion object {
        const val SCORE_KEY_PARAM = "score_param"
        const val DATE_KEY_PARAM = "date_param"
        const val PRODUCTS_KEY_PARAM = "products_param"

        fun createIntent(
            source: Activity,
            score: ScoreLevel,
            dateSelected: BilanConsoDateSelected,
            reportEntry: BilanConsoReportEntry?,
        ) = source.intentFor<BilanConsoProductByScoreActivity>().apply {
            putExtra(SCORE_KEY_PARAM, score)
            putExtra(DATE_KEY_PARAM, dateSelected)
            reportEntry?.let {
                putExtra(PRODUCTS_KEY_PARAM, reportEntry)
            }
        }
    }

    @Inject
    lateinit var factory: BilanConsoProductByScoreViewModelFactory
    private val viewModel by viewModels<BilanConsoProductByScoreViewModel> { factory }

    val bindings by bind<BilanConsoProductsScoreActivityBinding>(R.id.bilan_conso_products_score_layout)
    var scoreTitle: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        bindings.model = viewModel
        bindings.composeProductsScore.setContent {
            ProductsByScoreActivityList(
                viewModel,
                listenerDeleteAll,
                listenerRetry,
                listenerCellActions,
            )
        }
        viewModel.trackingScreen.observe(this) {
            tagManager.tagScreenView(it)
        }
        startRequest()
    }

    override fun sendScreenTag() {
        // Let the viewModel handles the screen view logic
    }

    private fun startRequest() {
        intent.getParcelableExtra<ScoreLevel>(SCORE_KEY_PARAM)?.let {
            val reportEntry =
                intent.getParcelableExtra(PRODUCTS_KEY_PARAM) as? BilanConsoReportEntry
            scoreTitle = it.labelHeader ?: ""
            val totalSizeProducts = reportEntry?.products?.sumOf { it.quantity } ?: 0
            setTitleInToolbar("${it.labelHeader} ($totalSizeProducts)")
            viewModel.getProductsByScore(
                it,
                (intent.getSerializableExtra(DATE_KEY_PARAM) as BilanConsoDateSelected),
                reportEntry,
            )
        }
    }

    private val listenerRetry: () -> Unit = {
        startRequest()
    }

    private val listenerDeleteAll: () -> Unit = {

        viewModel.updateExplanationState()
    }

    private val listenerCellActions: (
        actions: CellProductActions,
        cellProductModel: CellProductModel,
    ) -> Unit =
        { action, cellProductModel ->
            when (action) {
                CellProductActions.PRODUCT -> {
                    startActivity(
                        ProductDetailsActivity.createIntent(
                            this,
                            cellProductModel.product,
                            null,
                            null,
                            null,
                            null,
                            "",
                        ),
                    )
                }
                CellProductActions.SHOPPING_LIST -> {
                    addToShoppingCartList(cellProductModel.product)
                }
                CellProductActions.ALTERNATIVES -> {
                    goTo(
                        AlternativesProductActivity.createIntent(
                            this,
                            AlternativesProductSource.INNIT,
                            cellProductModel.product,
                            scoreTitle,
                        ),
                    )
                }
                else -> {
                }
            }
        }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == android.R.id.home) {
            finish()
            true
        } else {
            super.onOptionsItemSelected(item)
        }
    }
}
