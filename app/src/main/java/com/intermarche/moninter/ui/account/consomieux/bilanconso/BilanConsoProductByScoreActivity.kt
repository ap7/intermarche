package com.intermarche.moninter.ui.account.consomieux.bilanconso

import android.app.Activity
import android.os.Bundle
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.BilanConsoProductsScoreActivityBinding
import com.intermarche.moninter.domain.bilanconso.AlternativesProductSource
import com.intermarche.moninter.domain.bilanconso.BilanConsoReportEntry
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.consomieux.BilanConsoDateSelected
import com.intermarche.moninter.ui.compose.CellProductActions
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import java.util.*
import javax.inject.Inject

class BilanConsoProductByScoreActivity : NavigableActivity(R.layout.bilan_conso_products_score_activity, Type.ACCOUNT) {

    companion object {
        const val SCORE_KEY_PARAM = "score_param"
        const val DATE_KEY_PARAM = "date_param"
        const val PRODUCTS_KEY_PARAM = "products_param"

        fun createIntent(source: Activity, score: ScoreLevel, dateSelected: BilanConsoDateSelected, reportEntry: BilanConsoReportEntry?) = source.intentFor<BilanConsoProductByScoreActivity>().apply {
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

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        bindings.model = viewModel

        viewModel.listCellProductsByScore.observe(this, { listProducts ->
            intent.getParcelableExtra<ScoreLevel>(SCORE_KEY_PARAM)?.let {
                setTitleInToolbar(it.labelHeader + " (${listProducts.size})")
            }
        })

        startRequest()
    }

    private fun startRequest() {
        intent.getParcelableExtra<ScoreLevel>(SCORE_KEY_PARAM)?.let {
            val reportEntry = intent.getParcelableExtra(PRODUCTS_KEY_PARAM) as BilanConsoReportEntry?
            setTitleInToolbar("${it.labelHeader} (${reportEntry?.totalQuantity})")
            bindings.composeProductsScore.setContent {
                ProductsByScoreActivityList(viewModel, listenerDeleteAll, listenerCellActions)
            }
            viewModel.getProductsByScore(it, (intent.getSerializableExtra(DATE_KEY_PARAM) as BilanConsoDateSelected), reportEntry)
        }
    }

    private val listenerDeleteAll: () -> Unit = {
        viewModel.updateExplanationState()
    }

    private val listenerCellActions: (actions: CellProductActions, cellProductModel: CellProductModel) -> Unit = { action, cellProductModel ->
        when (action) {
            CellProductActions.PRODUCT -> {
                startActivity(
                        ProductDetailsActivity.createIntent(
                                this,
                                cellProductModel.product,
                                null, null,
                                null, null,
                                "", null
                        )
                )
            }
            CellProductActions.SHOPPING_LIST -> {
                tagManager.sendAddToSHoppingListInteractionEvent(
                        this@BilanConsoProductByScoreActivity,
                        cellProductModel.product.idProduit
                )
                ChooseBetweenShoppingListsDialogFragment.newInstance(
                        product = cellProductModel.product,
                        fragmentManager = supportFragmentManager
                )
            }
            CellProductActions.ALTERNATIVES -> {
                goTo(AlternativesProductActivity.createIntent(this, AlternativesProductSource.INNIT, cellProductModel.product))
            }
            else -> {
            }
        }
    }
}
