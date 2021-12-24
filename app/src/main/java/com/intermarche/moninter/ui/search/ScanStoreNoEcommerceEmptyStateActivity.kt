package com.intermarche.moninter.ui.search

import android.content.Context
import android.os.Bundle
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ScanEmptyStateLayoutBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary.Model.UnavailableCart
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor

class ScanStoreNoEcommerceEmptyStateActivity :
    BaseActivity(layoutId = R.layout.scan_empty_state_layout) {
    companion object {
        const val BAR_CODE_EXTRA = "bar_code"
        fun createIntent(source: Context, barCode: String) =
            source.intentFor<ScanStoreNoEcommerceEmptyStateActivity>().apply {
                this.putExtra(BAR_CODE_EXTRA, barCode)
            }
    }

    val binding by bind<ScanEmptyStateLayoutBinding>(R.id.root_empty_scan)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        displayUpAsBack(true)
        binding.shoppingCartSummery = UnavailableCart
        binding.onCartClick = View.OnClickListener {
            goTo(ShoppingCartActivity.createIntent(this))
        }
        intent?.getStringExtra(BAR_CODE_EXTRA)?.let {
            binding.barCode = it
            binding.barCodeFormated = "\"$it\""
        } ?: kotlin.run {
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
