package com.intermarche.moninter.ui.favourite.memo.search

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.viewpager.widget.ViewPager
import com.google.android.material.tabs.TabLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ActivityMemoSearchBinding
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.product.details.OpenedFrom
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.families.view.BaseProductFamiliesActivity
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.filter.FiltersFragmentListener
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class MemoSearchActivity :
    BaseProductFamiliesActivity(
        layoutId = R.layout.activity_memo_search,
        type = Type.QUICK_SHOPPING
    ),
    FiltersFragmentListener {
    companion object {
        const val MEMO_LIST_EXTRA_KEY = "memo_key"
        fun createIntent(source: Context, memos: List<String>): Intent {
            return source.intentFor<MemoSearchActivity>().apply {
                putExtra(MEMO_LIST_EXTRA_KEY, memos.toTypedArray())
            }
        }
    }

    override val bindings: ActivityMemoSearchBinding by bind(R.id.memo_search_activity)
    lateinit var adapter: MemoSearchAdapter
    lateinit var viewPager: ViewPager

    @Inject
    lateinit var viewModelFactory: MemoSearchViewModelFactory
    override val viewModel: MemoSearchViewModel by viewModels<MemoSearchViewModel> {
        viewModelFactory
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        initToolbar()
        showTitle(true)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        viewPager = findViewById<ViewPager>(R.id.pager)
        intent?.extras?.getStringArray(MEMO_LIST_EXTRA_KEY)?.let { memos ->
            adapter = MemoSearchAdapter(memos.toList(), supportFragmentManager)
            viewPager.adapter = adapter
            findViewById<TabLayout>(R.id.memos_tabs)?.setupWithViewPager(viewPager)
        } ?: finish()
    }

    override fun onShowDetails(
        productItemViewModel: ProductItemViewModel,
        view: ViewGroup
    ) {
        val product = productItemViewModel.cellModel.product
        val activityOptions = ProductDetailsActivity.makeTransitionAnimations(this, view)
        this.window.applyDefaultTransitions()
        tagManager.sendProductClickECom(
            product,
            viewModel.getShoppingCartItem(
                product.getIdProduct(product.marketPlace?.offerId),
                product.marketPlace?.offerId
            )?.quantityIncrementCount
                ?: 0
        )
        startActivity(
            ProductDetailsActivity.createIntent(
                this,
                product,
                OpenedFrom.FROM_SEARCH,

                quantityTextInitial = if (productItemViewModel.isProductInCart.get())
                    productItemViewModel.quantityLabel.get() else ""
            ),
            activityOptions.toBundle()
        )
    }

    override fun getCurrentFragment(): BaseListProductFragment<*>? {
        return if (::viewPager.isInitialized && ::adapter.isInitialized) {
            supportFragmentManager.findFragmentByTag("android:switcher:" + R.id.pager + ":" + viewPager.currentItem) as? MemoSearchFragment
        } else {
            null
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == android.R.id.home) {
            onBackPressed()
            true
        } else super.onOptionsItemSelected(item)
    }

    override fun handelBack() {
        finish()
    }

    override fun onDismiss() {
        getCurrentFragment()?.initDisposables()
    }
}
