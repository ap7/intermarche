package com.intermarche.moninter.ui.galleries

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.GALLERIES_FROM_CALLED.RAYON
import com.intermarche.moninter.databinding.GenericRootActivityComposeBinding
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity.Type.PROMO
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.galleries.GalleriesViewModel.GalleriesViewModelFactory
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class GalleriesActivity : NavigableShoppingCartToolbarActivity(
    layoutId = R.layout.generic_root_activity_compose,
    type = Type.SHELVES,
    isRootActivity = true
) {

    @Inject
    lateinit var viewModelFactory: GalleriesViewModelFactory
    lateinit var viewModel: GalleriesViewModel

    override val bindings by bind<GenericRootActivityComposeBinding>(R.id.root_compose_activity)

    companion object {
        fun createIntent(context: Context): Intent =
            context.intentFor<GalleriesActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)

        viewModel = getViewModel { viewModelFactory.supply() }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        bindings.genericComposeView.setContent {
            MonInterTheme {
                ShopListScreen(viewModel, onItemShopClicked = { shopItemClicked: HomeShop ->
                    tagManager.sendGallerieClickECom(shopItemClicked, RAYON)
                    goTo(
                        ShopActivity.createIntent(
                            this@GalleriesActivity,
                            shopItemClicked.shopId,
                            shopItemClicked.images.headerImageUrl,
                            contextType = PROMO
                        )
                    )
                }, onRetry = {
                    viewModel.refreshData()
                })
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.listener = listener
    }

    override fun onPause() {
        viewModel.listener = null
        super.onPause()
    }

    val listener = object : GalleriesViewModel.Listener {
        override fun onLoadFinished(shops: List<HomeShop>) {
            tagManager.sendGalleriesECom(shops, RAYON)
        }
    }
}
