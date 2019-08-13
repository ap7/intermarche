package com.intermarche.moninter.ui.cart.v2

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.decorateTotalCartPrice
import com.intermarche.moninter.data.analytics.TagError.ERROR_CHECKOUT_MIN_CART
import com.intermarche.moninter.data.analytics.TagError.ERROR_TIME_SLOTS_REQUEST
import com.intermarche.moninter.data.analytics.TagError.ERROR_UNKOWN
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.data.network.CheckoutConflictFoundException
import com.intermarche.moninter.data.network.UnauthorizedException
import com.intermarche.moninter.domain.account.isMinimal
import com.intermarche.moninter.domain.cart.CART_TYPE.ITM
import com.intermarche.moninter.domain.cart.CART_TYPE.MKP
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.AccountCompletionActivity
import com.intermarche.moninter.ui.cart.ShoppingCartAnimationsViewModel
import com.intermarche.moninter.ui.cart.ShoppingCartType
import com.intermarche.moninter.ui.cart.ShoppingCartType.EMPTY
import com.intermarche.moninter.ui.cart.ShoppingCartType.INTERMARCHE
import com.intermarche.moninter.ui.cart.ShoppingCartType.PARTENAIRES
import com.intermarche.moninter.ui.cart.ShoppingCartType.TWO_PANIER
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.Listener
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.MinimumOrderAmountNotReachedException
import com.intermarche.moninter.ui.cart.ShouldLogoutListener
import com.intermarche.moninter.ui.cart.UiCart
import com.intermarche.moninter.ui.cart.UiCartBenefits
import com.intermarche.moninter.ui.cart.view.CartItemCommentActivity
import com.intermarche.moninter.ui.cart.view.EmptyCartView
import com.intermarche.moninter.ui.cart.view.FilledCartView
import com.intermarche.moninter.ui.cart.view.NoEcommerceCartView
import com.intermarche.moninter.ui.cart.view.ProductReplacementActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartView
import com.intermarche.moninter.ui.cart.view.ShoppingCartView.State.FILLED
import com.intermarche.moninter.ui.checkout.DeliveryMethodsActivity
import com.intermarche.moninter.ui.checkout.auth.CheckoutAuthenticationActivity
import com.intermarche.moninter.ui.checkout.conflicts.CheckoutConflictActivity
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.substitution.SubstitutionActivity
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.toast
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import kotlinx.android.synthetic.main.shopping_cart_activity.*
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject

class TwoShoppingCartActivity : BaseActivity(R.layout.shopping_carts_types_activity), TwoShoppingCartListener, ShouldLogoutListener {


    @Inject lateinit var viewModel: TwoShoppingCartViewModel
    private val binding by bind<com.intermarche.moninter.databinding.ShoppingCartsTypesActivityBinding>(R.id.root)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        binding.model = viewModel
        viewModel.listener = this
        toolbar?.setNavigationOnClickListener { finish() }

    }

    override fun onResume() {
        super.onResume()
        viewModel.observeShoppingCart(true)

    }


    override fun showInterMarcheShoppingCart(finish: Boolean) {
        goTo(ShoppingCartActivity.createIntent(this, !finish, ITM))
        overridePendingTransition(0, 0)
        if (finish) {
            finish()
        }
    }

    override fun onMarketPlaceCartClick(finish: Boolean) {
        goTo(ShoppingCartActivity.createIntent(this, !finish, MKP))
        overridePendingTransition(0, 0)
        if (finish) {
            finish()
        }
    }

    override fun onShouldLogout() {
        toast(R.string.error_not_authorized)
        finish()
    }

}