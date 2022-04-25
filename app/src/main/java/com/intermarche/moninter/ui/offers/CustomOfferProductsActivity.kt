package com.intermarche.moninter.ui.offers

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.GenericActivityNocartComposeBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.product.details.OpenedFrom
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class CustomOfferProductsActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        private const val EXTRA_CUSTOM_OFFER_ID = "offer_id"

        fun createIntent(source: Context, customOffer: CustomOfferUIData) =
            source.intentFor<CustomOfferProductsActivity>().apply {
                putExtra(EXTRA_CUSTOM_OFFER_ID, customOffer)
            }
    }

    @Inject
    lateinit var viewModelFactory: CustomOfferProductsViewModelFactory
    private val viewModel by viewModels<CustomOfferProductsViewModel> { viewModelFactory }

    private val bindings by bind<GenericActivityNocartComposeBinding>(R.id.generic_layout_compose)

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        val offer = intent.getParcelableExtra(EXTRA_CUSTOM_OFFER_ID) as? CustomOfferUIData
        viewModel.storeOfferInfos(offer)
        tagContext.updatePageBrand(offer?.title ?: "")
        setTitleInToolbar(offer?.title ?: "")
        bindings.genericComposeView.setContent {
            MonInterTheme {
                CustomOffersProductsScreen(viewModel, listenerActions, listenerCell)
            }
        }
        displaySnackbar(
            R.string.advantages_custom_offer_startup_message,
            duration = Snackbar.LENGTH_LONG
        )
    }

    override fun onResume() {
        super.onResume()
        viewModel.getCustomOffersData()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }

    private val listenerCell: (CellProductActions, CellProductModel) -> Unit =
        { action, cellProductModel ->
            when (action) {
                CellProductActions.SHOPPING_LIST -> {
                    addToShoppingCartList(cellProductModel.product)
                }
                else -> {
                    goTo(
                        ProductDetailsActivity.createIntent(
                            context = this,
                            product = cellProductModel.product,
                            from = OpenedFrom.FROM_CUSTOM_OFFERS,
                            customOffer = viewModel.customOffer.value?.data
                        )
                    )
                }
            }
        }

    private val listenerActions: (CustomOfferProductsAction) -> Unit = { action ->
        when (action) {
            CustomOfferProductsAction.SeeCGU -> {
                goTo(LoyaltyTosActivity.createIntent(this, true))
            }
            CustomOfferProductsAction.Retry -> viewModel.getCustomOffersData(true)
        }
    }
}
