package com.intermarche.moninter.ui.cart.view

import android.content.Context
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP.CART
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.cart.view.v2.FilledCartViewV2
import com.intermarche.moninter.ui.cart.view.v2.ShoppingCartViewV2
import com.intermarche.moninter.ui.cart.view.v2.ShoppingCartViewV2.SellerCartViewData
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_CART
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.android.synthetic.main.shopping_cart_activity.*
import kotlinx.android.synthetic.main.shopping_cart_activity_v2.*
import timber.log.Timber

class ShoppingCartActivityV2 : ShoppingCartBaseActivity(R.layout.shopping_cart_activity_v2) {

    companion object {
        fun createIntent(source: Context, paymentError: Boolean = false) = source.intentFor<ShoppingCartActivityV2>().apply {
            putExtra(EXTRA_PAYMENT_ERROR, paymentError)
        }

    }

    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        setTitle(R.string.op_cart_screen_title)
        swipeRefresh = findViewById(R.id.swipe_refresh_cart)
        swipeRefresh.setOnRefreshListener(::refreshData)
    }

    override fun onCreateShoppingCartView(): BaseShoppingCartView {
        return rootView.let { rootView ->
            ShoppingCartViewV2(FilledCartViewV2(rootView.findViewById(R.id.filled_view),
                                                { showQuantityPicker(it) },
                                                ::onDeleteProduct,
                                                { showProductCategory(it) },
                                                ::replaceProduct,
                                                ::onSubstitutionClicked,
                                                ::onCommentClicked,
                                                deleteUnavailableItems = ::onDeleteUnavailableItems,
                                                onProductClicked = {
                                                    goTo(ProductDetailsActivity.createIntent(this, product = it, from = FROM_CART))
                                                },
                                                onClearCart = { sellerId ->
                                                    showClearCartConfirmDialog(sellerId)
                                                }),
                               EmptyCartView(viewModel.isUserSignedIn, rootView) { manageEmtyCartButtonClick() },
                               NoEcommerceCartView(rootView) { goTo(StoreLocatorActivity.createIntent(this)) },
                               shopping_cart_v2_footer.apply {
                                   setNextText(R.string.op_cart_footer_validate) {
                                       validateUserStatus()
                                   }
                               },
                               onStateChange = { invalidateOptionsMenu() })
        }
    }

    override fun getSnackBarContainer(): View {
        return shopping_cart_v2_snackbar_container
    }

    /* ******************* */
    /*        Menu         */
    /* ******************* */

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.shopping_cart_menu_v2, menu)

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
                goTo(SearchActivity.createIntent(this@ShoppingCartActivityV2))
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onResume() {
        tagContext.updateCheckoutStep(CART)
        super.onResume()

        disposables += viewModel.observeShoppingCartV2()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               val sellerCartViewData = mutableListOf<SellerCartViewData>()
                               it.second.forEach { entry ->
                                   val shoppingCart = entry.value.a
                                   val universes = entry.value.b
                                   val benefits = entry.value.c
                                   val animations = entry.value.d
                                   if (entry.key == ITM_SELLER_ID) {
                                       sellerCartViewData.add(0, SellerCartViewData(entry.key, getString(R.string.op_cart_header_title_intermarche), shoppingCart, universes, benefits, animations))
                                   } else {
                                       sellerCartViewData.add(SellerCartViewData(entry.key, shoppingCart.sellerName, shoppingCart, universes, benefits, animations))
                                   }
                               }


                               isEcommerceAvailable = it.first
                               (shoppingCartView as ShoppingCartViewV2).setData(isEcommerceAvailable, sellerCartViewData)
                           },
                           {
                               Timber.e(it.toString())
                           })
    }


    override fun onPause() {
        dialog?.dismiss()
        disposables.clear()
        viewModel.listener = null
        viewModel.updateValorizationNeeds(false)
        super.onPause()
    }

    override fun validateCart(isRetry: Boolean) {
        validate(isRetry, shoppingCartView)
    }

}
