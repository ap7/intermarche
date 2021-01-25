package com.intermarche.moninter.ui.product.shelves.view

import android.app.Activity
import android.os.Bundle
import android.view.View
import androidx.databinding.ViewDataBinding
import com.criteo.storetailsdk.view.managing.StoPageType.StoProductsListPage
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ProductShelvesActivityBinding
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.product.families.view.ProductFamiliesActivity
import com.intermarche.moninter.ui.product.shelves.ProductShelvesViewModel
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject

class ProductShelvesActivity : NavigableShoppingCartToolbarActivity(R.layout.product_shelves_activity, Type.SHELVES) {

    companion object {
        private const val ARG_CATEGORY = "x-category"

        fun createIntent(source: Activity, category: ProductCategory) = source.intentFor<ProductShelvesActivity>().apply {
            putExtra(ARG_CATEGORY, category)
        }
    }

    @Inject lateinit var viewModel: ProductShelvesViewModel
    private val viewManager by unsafeLazy {
        ProductShelvesViewManager(rootView
        ) { uiCategory ->
            tagContext.updatePageSubCategory(uiCategory.name)
            tagManager.trackScreenCriteo(StoProductsListPage, 0, univers = parentCategory.name, shelf = uiCategory.name)
            tagManager.tagEvent(this, appellant = getString(R.string.interaction_show_rayon_details), eventLabel = uiCategory.name)
            goTo(ProductFamiliesActivity.createIntent(this, uiCategory.category, parentCategory))
        }
    }

    private val disposables = CompositeDisposable()
    private lateinit var parentCategory: ProductCategory
    override val bindings by bind<ProductShelvesActivityBinding>(R.id.root_shelves)


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        parentCategory = intent.extras?.getParcelable(ARG_CATEGORY)!!
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = parentCategory.name
    }

    override fun onStart() {
        super.onStart()
        tagManager.sendUniverseVisited(parentCategory.name)
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeCategories(parentCategory)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ categories -> viewManager.setData(categories) }, {
                    Timber.e(it)
                    CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeCategories()")
                })

    }

    override fun onPause() {
        disposables.clear()
        super.onPause()
    }

    override fun onBackPressed() {
        if (isTaskRoot) {
            goTo(ProductUniversesActivity.createIntent(this))
            finish()
        } else {
            super.onBackPressed()
        }
    }

    override fun onSupportNavigateUp() = onBackPressed().let { true }
}
