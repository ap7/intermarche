package com.intermarche.moninter.ui.product.additives

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ProductAdditivesActivityBinding
import com.intermarche.moninter.databinding.ProductAdditivesSourcesActivityBinding
import com.intermarche.moninter.domain.product.AdditiveDetail
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class ProductAdditivesExplanationSourcesActivity : BaseActivity(R.layout.product_additives_sources_activity) {

    companion object {
        const val PRODUCT_ADDITIVE_DETAIL = "product_innit_additive_detail"

        fun createIntent(source: Context, additiveDetail: AdditiveDetail) = source.intentFor<ProductAdditivesExplanationSourcesActivity>().apply {
            putExtra(PRODUCT_ADDITIVE_DETAIL, additiveDetail)
        }
    }

    val factory =  ProductAdditivesExplanationSourcesViewModelFactory()
    lateinit var viewModel: ProductAdditivesExplanationSourcesViewModel

    private val bindings by bind<ProductAdditivesSourcesActivityBinding>(R.id.additives_layout)
    private lateinit var detail: AdditiveDetail

    var overrideBack: Boolean = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        intent?.extras?.getParcelable<AdditiveDetail>(PRODUCT_ADDITIVE_DETAIL)?.apply {
            detail = this
        }
        viewModel = getViewModel { factory.supply(detail) }

        bindings.model = viewModel
        title = getString(R.string.score_additives_sources)
    }

    override fun onBackPressed() {
        finish()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
        }
        return true
    }

}
