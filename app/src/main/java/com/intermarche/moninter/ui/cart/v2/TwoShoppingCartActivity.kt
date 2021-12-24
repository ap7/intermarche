package com.intermarche.moninter.ui.cart.v2

import android.annotation.SuppressLint
import android.os.Bundle
import com.criteo.storetailsdk.view.managing.StoPageType.StoCheckoutPage
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP.CART
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.cart.ShouldLogoutListener
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.toast
import javax.inject.Inject
import timber.log.Timber

class TwoShoppingCartActivity :
    BaseActivity(R.layout.shopping_carts_types_activity),
    TwoShoppingCartListener,
    ShouldLogoutListener {

    @Inject
    lateinit var viewModel: TwoShoppingCartViewModel
    var isErrorDisplayed: Boolean = false
    private val binding by bind<com.intermarche.moninter.databinding.ShoppingCartsTypesActivityBinding>(
        R.id.root
    )

    @SuppressLint("CheckResult")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        binding.model = viewModel
        viewModel.listener = this
        toolbar?.setNavigationOnClickListener { onBackPressed() }
        viewModel.shouldSendScreenTag.subscribe(
            {
                if (it) {
                    tagManager.tagScreenView(this, screenName)
                    viewModel.shouldSendScreenTag.onNext(false)
                }
            }, {
            Timber.e(it)
        }
        )
        tagManager.trackScreenCriteo(StoCheckoutPage)
    }

    override fun onResume() {
        super.onResume()
        tagContext.updateCheckoutStep(CART)
        viewModel.observeShoppingCart(true)
    }

    override fun onStoreSelectorClick() {
        goTo(StoreLocatorActivity.createIntent(this))
    }

    override fun updateScreenName(screenName: String) {
        this.screenName = screenName
    }

    override fun onPause() {
        super.onPause()
        isErrorDisplayed = false
    }

    override fun showPaymentErrorMessage() {
        if (!isErrorDisplayed) {
            intent?.getIntExtra(
                ShoppingCartActivity.EXTRA_PAYMENT_ERROR,
                ShoppingCartActivity.ERROR_RES_UNAVAILABLE
            ).let {
                if (it != ShoppingCartActivity.ERROR_RES_UNAVAILABLE) {
                    displaySnackbar(string.payment_validation_error_drop)
                    isErrorDisplayed = true
                }
            }
        }
    }

    override fun showInterMarcheShoppingCart(finish: Boolean) {
        goTo(
            ShoppingCartActivity.createIntent(
                this,
                !finish,
                ITM,
                intent?.getIntExtra(
                    ShoppingCartActivity.EXTRA_PAYMENT_ERROR,
                    ShoppingCartActivity.ERROR_RES_UNAVAILABLE
                )
            )
        )
        overridePendingTransition(0, 0)
        if (finish) {
            finish()
        }
    }

    override fun onMarketPlaceCartClick(finish: Boolean) {
        goTo(
            ShoppingCartActivity.createIntent(
                this,
                !finish,
                MKP,
                intent?.getIntExtra(
                    ShoppingCartActivity.EXTRA_PAYMENT_ERROR,
                    ShoppingCartActivity.ERROR_RES_UNAVAILABLE
                )
            )
        )
        overridePendingTransition(0, 0)
        if (finish) {
            finish()
        }
    }

    override fun onEmptyCartStateClick(isUserConnected: Boolean) {
        if (!isUserConnected) {
            goTo(ProductUniversesActivity.createIntent(this))
        } else {
            goTo(FavouriteActivity.createIntent(this))
        }
    }

    override fun onBackPressed() {
        handleBack()
    }

    override fun sendScreenTag() {
    }

    override fun onShouldLogout() {
        toast(R.string.error_not_authorized)
        finish()
    }
}
