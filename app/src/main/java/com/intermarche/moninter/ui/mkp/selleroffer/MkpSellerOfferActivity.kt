package com.intermarche.moninter.ui.mkp.selleroffer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.isVisible
import androidx.fragment.app.commit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.AddToCartFrom
import com.intermarche.moninter.databinding.SellerOfferActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Seller
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.ui.State.Error
import com.intermarche.moninter.ui.State.Loading
import com.intermarche.moninter.ui.State.Success
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.mkp.sellerinfo.MkpSellerInfoActivity
import com.intermarche.moninter.ui.mkp.selleroffer.products.MkpSellerListProductFragment
import com.intermarche.moninter.ui.productList.BaseListProductFragment
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.filter.FABFiltersComponent
import com.intermarche.moninter.ui.shared.views.product.filter.showFilterFragment
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

class MkpSellerOfferActivity :
    BaseShoppingCartToolbarActivity(R.layout.seller_offer_activity),
    QuantityPickerDialog.OnDialogInteractionListener,
    BaseListProductFragment.Delegate,
    ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback {
    companion object {
        private const val SELLER_EXTRA_KEY = "seller_key_extra"

        fun createIntent(source: Context, seller: Seller): Intent {
            return source.intentFor<MkpSellerOfferActivity>().apply {
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra(SELLER_EXTRA_KEY, seller)
            }
        }
    }

    @Inject
    lateinit var viewModelFactoryProvider: MkpSellerOfferViewModelFactoryProvider
    private val viewModel by viewModels<MkpSellerOfferViewModel> {
        val sellerId = intent.getParcelableExtra<Seller>(SELLER_EXTRA_KEY)?.id.orEmpty()
        viewModelFactoryProvider.create(sellerId)
    }

    val bindings by bind<SellerOfferActivityBinding>(R.id.seller_offer_activity)
    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        intent.getParcelableExtra<Seller>(SELLER_EXTRA_KEY)?.let { seller ->
            setTitleInToolbar(seller.name.orEmpty())
            findViewById<ComposeView>(R.id.seller_header_info).setContent {
                MonInterTheme {
                    val sellerScreenState = viewModel.state.collectAsStateWithLifecycle()
                    sellerScreenState.value.let { it as? Success }?.let {
                        MkpSellerOfferHeader(
                            sellerInfo = it.data.mkpSellerInfo,
                            onSellerOfferReviewClick = {
                                goTo(
                                    MkpSellerInfoActivity.createIntent(
                                        source = this@MkpSellerOfferActivity,
                                        seller = seller,
                                    ),
                                )
                            },
                        )
                    }
                }
            }
            bindContent(seller)
        } ?: finish()
    }

    private fun bindContent(seller: Seller) {
        lifecycleScope.launch {
            val composeContent = findViewById<ComposeView>(R.id.content_state)
            viewModel.state.onEach {
                when (it) {
                    is Error, is Loading -> {
                        composeContent.apply {
                            isVisible = true
                            setContent {
                                MonInterTheme {
                                    MkpSellerOfferScreen(
                                        sellerScreenState = it,
                                        retrySellerInfo = { viewModel.retrySellerInfo() },
                                    )
                                }
                            }
                        }
                    }

                    is Success -> {
                        composeContent.isVisible = false
                        val fragment: MkpSellerListProductFragment =
                            MkpSellerListProductFragment.newInstance(seller)
                        supportFragmentManager.commit {
                            replace(R.id.fragment_container, fragment)
                        }
                        bindings.fabFilter.setContent {
                            FABFiltersComponent(state = viewModel.filtersFabState) {
                                showFilterFragment(
                                    filterUseCase = fragment.viewModel,
                                    fragmentManager = supportFragmentManager,
                                    mode = fragment.viewModel.modeFilter,
                                )
                            }
                        }
                    }
                }
            }.launchIn(lifecycleScope)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    /* ***************** */
    /*  Quantity Picker  */
    /* ***************** */

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        adTrackingMetaData: AdTrackingMetaData?,
        from: AddToCartFrom?,
    ) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
        tagManager.tagAddToCart(
            product = product,
            newQuantity = newQuantity,
            oldQuantity = oldQuantity,
            adTrackingMetaData = adTrackingMetaData,
        )
    }

    override fun showQuantityPicker(
        product: Product,
        offerId: String?,
        adTrackingMetaData: AdTrackingMetaData?,
    ) {
        QuantityPickerDialog.show(
            activity = this,
            product = product,
            quantityIncrementCount = viewModel.getShoppingCartItemQuantity(
                product,
                offerId = offerId,
            ),
            offerId = offerId,
            adTrackingMetaData = adTrackingMetaData,
        )
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }
}
