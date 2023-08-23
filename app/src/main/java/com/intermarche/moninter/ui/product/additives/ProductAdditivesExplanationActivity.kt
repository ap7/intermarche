package com.intermarche.moninter.ui.product.additives

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ProductAdditivesActivityBinding
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class ProductAdditivesExplanationActivity : BaseActivity(R.layout.product_additives_activity) {

    companion object {
        const val PRODUCT_INNIT = "product_innit"

        fun createIntent(source: Context, product: ProductScoreInnit) =
            source.intentFor<ProductAdditivesExplanationActivity>().apply {
                putExtra(PRODUCT_INNIT, product)
            }
    }

    @Inject
    lateinit var factory: ProductAdditivesExplanationViewModelFactory
    lateinit var viewModel: ProductAdditivesExplanationViewModel

    private val bindings by bind<ProductAdditivesActivityBinding>(R.id.additives_layout)
    private lateinit var product: ProductScoreInnit

    var overrideBack: Boolean = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        intent?.extras?.getParcelable<ProductScoreInnit>(PRODUCT_INNIT)?.apply {
            product = this
        }
        viewModel = getViewModel { factory.supply(product.additives) }

        bindings.model = viewModel
        title = getString(R.string.score_additives_title)

        viewModel.getAllAdditivesDetails()

        viewModel.seeSourcesLiveData.observe(
            this,
            Observer { detail ->
                goTo(ProductAdditivesExplanationSourcesActivity.createIntent(this, detail))
            },
        )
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
