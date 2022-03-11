package com.intermarche.moninter.ui.cart.view

import android.content.Context
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP.CART
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import com.intermarche.moninter.ui.cart.exceededitems.ShoppingCartScreen
import com.intermarche.moninter.ui.cart.view.ShoppingCartView.SellerCartViewData
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_CART
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.shopping_cart_activity_v2.shopping_cart_v2_snackbar_container
import kotlinx.coroutines.flow.collect
import timber.log.Timber

class ShoppingCartActivity : ShoppingCartBaseActivity(R.layout.shopping_cart_activity_v2) {

    companion object {
        const val EXTRA_PAYMENT_ERROR = "extra-payment-error"
        const val ERROR_RES_UNAVAILABLE = -1

        fun createIntent(source: Context, paymentErrorMsgRes: Int? = null) =
            source.intentFor<ShoppingCartActivity>().apply {
                putExtra(EXTRA_PAYMENT_ERROR, paymentErrorMsgRes)
            }
    }

    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        swipeRefresh = findViewById(R.id.swipe_refresh_cart)
        swipeRefresh.setOnRefreshListener(::refreshData)

        lifecycleScope.launchWhenStarted {
            viewModel.singleEvent.collect {
                when (it) {
                    ShoppingCartViewModel.SingleEvent.ToastOnlinePaymentOnly ->
                        displaySnackbar(
                            message = R.string.shopping_cart_payment_online_message,
                            actionLabel = R.string.ok,
                            duration = Snackbar.LENGTH_INDEFINITE,
                            snackbarType = SnackbarType.NORMAL,
                            view = getSnackBarContainer()
                        ) {}
                    ShoppingCartViewModel.SingleEvent.ToastSubstitutionEnabled ->
                        displaySnackbar(
                            message = R.string.shopping_cart_substion_enable_message,
                            actionLabel = R.string.modify,
                            duration = 3000,
                            snackbarType = SnackbarType.ERROR,
                            view = getSnackBarContainer()
                        ) { viewModel.updateCartItmSubstition(false) }
                    is ShoppingCartViewModel.SingleEvent.ToastAlmostFreeShipping ->
                        displaySnackbar(
                            message = getStringI18N(
                                R.string.shopping_cart_freeshipping_message,
                                PriceFormatter.itmPriceFormat(price = it.remainingAmount)
                            ),
                            duration = Snackbar.LENGTH_LONG,
                            view = getSnackBarContainer()
                        )
                }
            }
        }

        findViewById<ComposeView>(R.id.shopping_cart_v2_footer).setContent {
            MonInterTheme {
                val state = viewModel.state.collectAsState()
                ShoppingCartScreen(
                    state = state.value,
                    footerAction = {
                        if (!viewModel.state.value.loading) {
                            tagManager.sendCheckoutNext(this::class.java.simpleName)
                            if (recommendationsSet) nextStepAfterRecommendation()
                            else validateUserStatus()
                        }
                    },
                    onExceededItemsViewed = viewModel::onExceededItemsViewed,
                    onContinueWithoutServicePromo = {
                        viewModel.onUnavailableServicePromoItemsViewed()
                        viewModel.deliveries?.let { resolveNextStep(it, emptyList()) }
                    },
                    onUnavailableServicePromoItemsViewed =
                    viewModel::onUnavailableServicePromoItemsViewed
                )
            }
        }
    }

    override fun onCreateShoppingCartView(): BaseShoppingCartView {
        return rootView.let { rootView ->
            ShoppingCartView(
                FilledCartView(
                    rootView.findViewById(R.id.filled_view),
                    { showQuantityPicker(it) },
                    ::onDeleteProduct,
                    { showProductCategory(it) },
                    ::replaceProduct,
                    ::onSubstitutionClicked,
                    ::onCommentClicked,
                    deleteUnavailableItems = ::onDeleteUnavailableItems,
                    onProductClicked = {
                        // In the case where the user add the product from product details
                        if (recommendationsSet) {
                            reCallStep1AfterRecommendation = true
                        }
                        goTo(
                            ProductDetailsActivity.createIntent(
                                this,
                                product = it,
                                from = FROM_CART
                            )
                        )
                    },
                    ::showFidelityIncentiveDialog,
                    onClearCart = { sellerId, sellerName ->
                        showClearCartConfirmDialog(sellerId, sellerName)
                    }
                ),
                EmptyCartView(viewModel.isUserSignedIn, rootView) { manageEmptyCartButtonClick() },
                NoEcommerceCartView(rootView) { goTo(StoreLocatorActivity.createIntent(this)) },
                findViewById(R.id.shopping_cart_v2_footer),
                onStateChange = {
                    invalidateOptionsMenu()
                }
            )
        }
    }

    override fun getSnackBarContainer(): View {
        return shopping_cart_v2_snackbar_container
    }

    /* ******************* */
    /*        Menu         */
    /* ******************* */

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (!recommendationsSet) {
            menuInflater.inflate(R.menu.shopping_cart_menu_v2, menu)
        }
        return super.onCreateOptionsMenu(menu)
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {

        isEcommerceAvailable.let {
            menu.findItem(R.id.shop_cart_search)?.setVisible(it)
        }

        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.shop_cart_search -> {
                goTo(SearchActivity.createIntent(this@ShoppingCartActivity))
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onResume() {
        tagContext.updateCheckoutStep(CART)
        super.onResume()

        disposables += viewModel.observeShoppingCart()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                {
                    val sellerCartViewData = mutableListOf<SellerCartViewData>()
                    it.third.forEach { entry ->
                        val shoppingCart = entry.value.a
                        val universes = entry.value.b
                        val benefits = entry.value.c
                        val animations = entry.value.d
                        if (entry.key == ITM_SELLER_ID) {
                            sellerCartViewData.add(
                                0,
                                SellerCartViewData(
                                    entry.key,
                                    ITM_SELLER_NAME,
                                    shoppingCart,
                                    universes,
                                    benefits,
                                    animations
                                )
                            )
                        } else {
                            sellerCartViewData.add(
                                SellerCartViewData(
                                    entry.key,
                                    shoppingCart.sellerName,
                                    shoppingCart,
                                    universes,
                                    benefits,
                                    animations
                                )
                            )
                        }
                    }

                    isEcommerceAvailable = it.first
                    (shoppingCartView as ShoppingCartView).setData(
                        isEcommerceAvailable,
                        it.second,
                        sellerCartViewData
                    )

                    disposables += viewModel.observeSnackBarState()
                },
                {
                    Timber.e(it.toString())
                }
            )
    }

    override fun onPause() {
        dialog?.dismiss()
        disposables.clear()
        viewModel.listener = null
        viewModel.updateValorizationNeeds(false)
        super.onPause()
    }
}
