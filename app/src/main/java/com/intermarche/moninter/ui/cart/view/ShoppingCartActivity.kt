package com.intermarche.moninter.ui.cart.view

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP.CART
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.cart.v2.TwoShoppingCartActivity
import com.intermarche.moninter.ui.cart.view.BaseShoppingCartView.State.FILLED
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_CART
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.android.synthetic.main.shopping_cart_activity.*
import kotlinx.android.synthetic.main.shopping_cart_activity_v2.*
import timber.log.Timber

class ShoppingCartActivity : ShoppingCartBaseActivity(R.layout.shopping_cart_activity) {


    override fun onShouldLogout() {
        tokenRefreshFailedLogOutUser()
    }

    companion object {
        private const val CART_TYPE_EXTRA_KEY = "cart_type"
        private const val CART_ITM_SCREEN_NAME = "commandes_mon_panier"
        private const val CART_MKP_SCREEN_NAME = "commandes_mon_panier_mkp"
        private const val CAME_FROM_DOUBLE_CART = "come_from_double_cart"
        const val EXTRA_PAYMENT_ERROR = "extra-payment-error"
        const val ERROR_RES_UNAVAILABLE = -1

        fun createIntent(source: Context, paymentErrorMsgRes: Int? = null) = if (FeatureFlippingConfig.isMkpV2Enabled()) {
            source.intentFor<ShoppingCartActivityV2>().apply {
                putExtra(EXTRA_PAYMENT_ERROR, paymentErrorMsgRes)
            }
        } else {
            (if (FeatureFlippingConfig.isMarketplaceEnabled()) source.intentFor<TwoShoppingCartActivity>() else source.intentFor<ShoppingCartActivity>()).apply {
                putExtra(EXTRA_PAYMENT_ERROR, paymentErrorMsgRes)
            }
        }

        fun createIntent(source: Context, doubleCart: Boolean, cartType: CartType, paymentErrorMsgRes: Int? = null) =
                source.intentFor<ShoppingCartActivity>().apply {
                    putExtra(CAME_FROM_DOUBLE_CART, doubleCart)
                    putExtra(CART_TYPE_EXTRA_KEY, cartType)
                    putExtra(EXTRA_PAYMENT_ERROR, paymentErrorMsgRes)
                }

    }

    private lateinit var menu: Menu
    private var cameFromDoubleCart = false

    private var cartType = ITM

    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        intent?.getSerializableExtra(CART_TYPE_EXTRA_KEY)?.let {
            if (it is CartType) {
                cartType = it
            }
        }
        super.onCreate(savedInstanceState)

        intent?.getBooleanExtra(CAME_FROM_DOUBLE_CART, false)?.let {
            cameFromDoubleCart = it
        }
        if (!cameFromDoubleCart) {
            toolbar?.setNavigationIcon(R.drawable.ic_close)
        }

        resolveTitle()
        swipeRefresh = findViewById(R.id.swipe_refresh_cart)
        swipeRefresh.setOnRefreshListener(::refreshData)
    }

    fun resolveTitle() {
        contentSquareScreenName = when (cartType) {
            ITM -> {
                setTitle(R.string.shopping_cart_intermarche_title)
                CART_ITM_SCREEN_NAME
            }
            MKP -> {
                setTitle(R.string.shopping_cart_partenair_title)
                CART_MKP_SCREEN_NAME
            }
            else -> return
        }

    }

    override fun onCreateShoppingCartView(): BaseShoppingCartView {
        return rootView.let { rootView ->
            ShoppingCartView(FilledCartView(rootView.findViewById(R.id.filled_view),
                                            { showQuantityPicker(it) },
                                            ::onDeleteProduct,
                                            { showProductCategory(it) },
                                            ::replaceProduct,
                                            ::onSubstitutionClicked,
                                            ::onCommentClicked,
                                            deleteUnavailableItems = ::onDeleteUnavailableItems,
                                            onProductClicked = {
                                                //In case of the user add the product from product details
                                                if (recommendationsSet){
                                                    reCallStep1AfterRecommendation = true
                                                }
                                                goTo(ProductDetailsActivity.createIntent(this, product = it, from = FROM_CART))
                                            },
                                            typeCart = cartType),
                             EmptyCartView(viewModel.isUserSignedIn, rootView) { manageEmptyCartButtonClick() },
                             NoEcommerceCartView(rootView) { goTo(StoreLocatorActivity.createIntent(this)) },
                             FooterCartView(rootView.findViewById(R.id.shopping_cart_footer),
                                            actionNameResource = R.string.shopping_cart_footer_validate_action,
                                            actionCart = {
                                                if (recommendationsSet) {
                                                    nextStepAfterRecommendation()
                                                } else {
                                                    validateUserStatus()
                                                }
                                            }),
                             onStateChange = { invalidateOptionsMenu() })
        }
    }

    override fun getSnackBarContainer(): View {
        return shopping_cart_snackbar_container
    }

    override fun onResume() {
        tagContext.updateCheckoutStep(CART)
        tagManager.sendShoppingCartDisplay(cartType)
        super.onResume()
        var sendBeginChekout = true
        disposables += viewModel.observeShoppingCart(cartType)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ (shoppingCart, universes, eCommerceAvailable, benefits, animations, isAlcoholPresent) ->
                               (shoppingCartView as ShoppingCartView).setData(shoppingCart,
                                                                              universes,
                                                                              eCommerceAvailable,
                                                                              benefits,
                                                                              animations,
                                                                              shoppingCart.price,
                                                                              isAlcoholPresent)

                               if (shoppingCart.items.isEmpty())
                                   tagManager.sendEmptyCartViewTag()
                               else
                                   tagManager.sendCartViewTag()
                               if (sendBeginChekout) {
                                   tagManager.sendDisplayCartECom(this, shoppingCart.items.map { it.cartItem })
                                   sendBeginChekout = false
                               }
                               isEcommerceAvailable = eCommerceAvailable

                           },
                           {
                               Timber.e(it.toString())
                               sendBeginChekout = true
                           }, {
                               sendBeginChekout = true
                           })
    }


/* ******************* */
/*        Menu         */
/* ******************* */

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        if (!recommendationsSet) {
            resolveTitle()
            menuInflater.inflate(R.menu.shopping_cart_menu, menu)
            menu?.let {
                this.menu = it
            }
        }
        return super.onCreateOptionsMenu(menu)
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.empty_shop_cart)?.isEnabled = shoppingCartView.state == FILLED

        isEcommerceAvailable.let {
            menu.findItem(R.id.empty_shop_cart)?.setVisible(it)
            menu.findItem(R.id.shop_cart_search)?.setVisible(it)
        }

        return super.onPrepareOptionsMenu(menu)
    }


    override fun onOptionsItemSelected(item: MenuItem?): Boolean {
        when (item?.itemId) {
            R.id.empty_shop_cart -> {
                showClearCartConfirmDialog(cartType)
                return true
            }
            R.id.shop_cart_search -> {
                goTo(SearchActivity.createIntent(this@ShoppingCartActivity))
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onBackPressed() {
        if (isTaskRoot) {
            goTo(AccountActivity.createIntent(this))
            finish()
        } else {
            super.onBackPressed()
        }

    }

    override fun finish() {
        super.finish()
        if (cameFromDoubleCart) {
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }

    override fun validateCart(isRetry: Boolean) {
        tagManager.sendClickOnValidateCart()
        tagManager.tagEvent(this, appellant = getString(R.string.interaction_cart_validate), eventLabel = "validation::${tagContext.cartId}")
        if (cartType == MKP) {
            tagManager.sendMarkerPlaceTunnelDisplayTag()
            tagManager.tagEvent(this, appellant = getString(R.string.interaction_cart_validate_mkp), eventLabel = null)
            openCustomTab(uri = Uri.parse(urlEnvConfig.mkpStep1Cart))
        } else {
            validate(isRetry)
        }
    }

}
