package com.intermarche.moninter.ui.favourite.memo.search

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.viewpager.widget.ViewPager
import androidx.viewpager2.widget.ViewPager2
import com.criteo.storetailsdk.view.models.StoFormat
import com.google.android.material.tabs.TabLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ActivityMemoSearchBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.product.details.OpenedFrom
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.families.view.BaseProductFamilies
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class MemoSearchActivity : BaseProductFamilies(layoutId = R.layout.activity_memo_search, type = Type.FAVOURITES) {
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

    override fun onShowDetails(product: Product, view: ProductCellLayout, stoFormat: StoFormat?) {
        val activityOptions = ProductDetailsActivity.makeTransitionAnimations(this, view, toolbar!!,product.isAvailable)
        this.window.applyDefaultTransitions()
        tagManager.sendProductClickECom(this, product, viewModel.getShoppingCartItem(product.getIdProduct(product.marketPlace?.offerId), product.marketPlace?.offerId)?.quantityIncrementCount
                ?: 0)
        startActivity(ProductDetailsActivity.createIntent(this, product, OpenedFrom.FROM_SEARCH, quantityTextInitial = if (view.quantityTextView.visibility == View.VISIBLE) view.quantityTextView.text.toString() else "", stoFormat = stoFormat), activityOptions.toBundle())

    }


    override fun getCurrentFragment(): BaseListProductFragment<*>? {
        return if (::viewPager.isInitialized && ::adapter.isInitialized) {
             supportFragmentManager.findFragmentByTag("android:switcher:" + R.id.pager + ":" + viewPager.currentItem) as? MemoSearchFragment
        } else {
            null
        }

    }

    override fun handelBack() {
        finish()
    }


}


