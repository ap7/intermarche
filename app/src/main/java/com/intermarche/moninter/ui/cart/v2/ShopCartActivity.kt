package com.intermarche.moninter.ui.cart.v2

import android.content.Context
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.RelativeSizeSpan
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
import com.intermarche.moninter.data.analytics.TagError.ERROR_CHECKOUT_MIN_CART
import com.intermarche.moninter.data.analytics.TagError.ERROR_TIME_SLOTS_REQUEST
import com.intermarche.moninter.data.analytics.TagError.ERROR_UNKOWN
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.data.network.CheckoutConflictFoundException
import com.intermarche.moninter.data.network.UnauthorizedException
import com.intermarche.moninter.domain.account.isMinimal
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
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
import com.intermarche.moninter.ui.cart.UiCart
import com.intermarche.moninter.ui.cart.UiCartBenefits
import com.intermarche.moninter.ui.cart.view.CartItemCommentActivity
import com.intermarche.moninter.ui.cart.view.EmptyCartView
import com.intermarche.moninter.ui.cart.view.FilledCartView
import com.intermarche.moninter.ui.cart.view.NoEcommerceCartView
import com.intermarche.moninter.ui.cart.view.ProductReplacementActivity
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
import com.intermarche.moninter.utils.android.withColor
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
import java.text.DecimalFormatSymbols
import java.util.Currency
import java.util.Locale
import javax.inject.Inject

class ShopCartActivity : BaseActivity(R.layout.shopping_carts_types_activity), OnDialogInteractionListener, Listener {

    companion object {
        private const val AUTH_REQUEST_CODE = 150
        private const val CHECKOUT_REQUEST_CODE = 160
        private const val REPLACE_REQUEST_CODE = 170
        private const val COMPLETE_FORM_REQUEST_CODE = 15
        private const val COMPLETE_CONFLICT_DELETION_CODE = 140
        fun createIntent(source: Context) = source.intentFor<ShopCartActivity>()
    }

    @Inject lateinit var viewModel: ShoppingCartViewModel
    @Inject lateinit var locale: Locale
    @Inject lateinit var tagManager: TagManager
    private lateinit var androidResources: AndroidResources
    private val swipeRefresh by bindView<SwipeRefreshLayout>(R.id.swipe_refresh_cart)

    private val emptyShoppingCartContainer by bindView<ConstraintLayout>(R.id.empty_layout)

    private val rcvIntermarchePanierView by bindView<RecyclerView>(R.id.intermarchePanier)
    private val rcvMarketPlace by bindView<RecyclerView>(R.id.marketPlacePanier)
    private val footerView by bindView<ViewGroup>(R.id.shopping_cart_footer)
    private val twoShopCartContainer by bindView<NestedScrollView>(R.id.twoShopCartContainer)
    private val interMarcheCardView by bindView<CardView>(R.id.intermarcheCard)
    private val partenairCardView by bindView<CardView>(R.id.MarketPlaceCard)


    private lateinit var txtTitleIntermarcheShoppCart: TextView
    lateinit var txtTitlePartenairShoppCart: TextView

    lateinit var txtNrbProductsIntermarcheShoppCart: TextView
    lateinit var txtNrbProductsPartenairShoppCart: TextView

    lateinit var txtAccessModeIntermarcheShoppCart: TextView
    lateinit var txtAccessModePartenairShoppCart: TextView

    lateinit var iconAccessModeIntermarcheShoppCart: ImageView
    lateinit var iconAccessModePartenairShoppCart: ImageView

    lateinit var txtValorisationIntermarcheShoppCart: TextView
    lateinit var txtValorisationPartenairShoppCart: TextView

    lateinit var txtPriceIntermarcheShoppCart: TextView
    lateinit var txtPricePartenairShoppCart: TextView


    private lateinit var menu: Menu
    private var isEcommerceAvailable: Boolean = false

    private var dialog: AlertDialog? = null
    private val disposables = CompositeDisposable()
    private var typeShoppingCart: ShoppingCartType? = null

    private val intermarchePanierView by unsafeLazy {
        rootView.let { rootView ->
            ShoppingCartView(FilledCartView(rootView.findViewById(R.id.intermarchePanier),
                                            { showQuantityPicker(it) },
                                            ::onDeleteProduct,
                                            { showProductCategory(it) },
                                            ::replaceProduct,
                                            ::onSubstitutionClicked,
                                            ::onCommentClicked,
                                            deleteUnavailableItems = ::onDeleteUnavailableItems),
                             EmptyCartView(rootView) { goTo(FavouriteActivity.createIntent(this)) },
                             NoEcommerceCartView(rootView) { goTo(StoreLocatorActivity.createIntent(this)) },
                             FooterCartView(rootView.findViewById(R.id.shopping_cart_footer),
                                            actionNameResource = R.string.shopping_cart_footer_validate_action)
                             { validateUserStatus() },
                             onStateChange = { invalidateOptionsMenu() })
        }
    }


    private val marketPlacePanierView by unsafeLazy {
        rootView.let { rootView ->
            ShoppingCartView(FilledCartView(rootView.findViewById(R.id.marketPlacePanier),
                                            { showQuantityPicker(it) },
                                            ::onDeleteProduct,
                                            { showProductCategory(it) },
                                            ::replaceProduct,
                                            ::onSubstitutionClicked,
                                            ::onCommentClicked,
                                            deleteUnavailableItems = ::onDeleteUnavailableItems),
                             EmptyCartView(rootView) { goTo(FavouriteActivity.createIntent(this)) },
                             NoEcommerceCartView(rootView) { goTo(StoreLocatorActivity.createIntent(this)) },
                             FooterCartView(rootView.findViewById(R.id.shopping_cart_footer),
                                            actionNameResource = R.string.shopping_cart_footer_validate_action)
                             { validateUserStatus() },
                             onStateChange = { invalidateOptionsMenu() })
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        toolbar?.setNavigationOnClickListener { finish() }
        androidResources = AndroidResources(this)

        initViews()
        swipeRefresh.setOnRefreshListener(::refreshData)
    }

    override fun onResume() {
        super.onResume()

        disposables += viewModel.observeStore()
                .observeOn(ItmSchedulers.mainThread())
                .subscribeOn(ItmSchedulers.io())
                .subscribe { storeStatus ->
                    when (storeStatus) {
                        is StorePresent -> {
                            initViewAccessModeStore(storeStatus.store)
                        }
                        else -> handleStoreStatus(storeStatus)
                    }
                }

        disposables += viewModel.observeShoppingCart()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { (shoppingCart, universes, eCommerceAvailable, benefits, animations) ->

                    typeShoppingCart = viewModel.getShopCartType()

                    initShoppingCartView(shoppingCart,
                                         universes,
                                         eCommerceAvailable,
                                         benefits,
                                         animations,
                                         PriceFormatter.format(locale, currency, viewModel.shoppingCart.totalPrice, round = true))

                    if (shoppingCart.items.isEmpty())
                        tagManager.sendEmptyCartViewTag()
                    else
                        tagManager.sendCartViewTag()

                    isEcommerceAvailable = eCommerceAvailable

                }

        viewModel.updateValorizationNeeds(true)
        refreshData()

        viewModel.listener = this
    }


    override fun onPause() {
        dialog?.dismiss()
        disposables.clear()
        viewModel.listener = null
        viewModel.updateValorizationNeeds(false)
        super.onPause()
    }


    fun initViews() {

        txtTitleIntermarcheShoppCart = interMarcheCardView.findViewById(R.id.txt_type_panier)
        txtTitlePartenairShoppCart = partenairCardView.findViewById(R.id.txt_type_panier)

        txtNrbProductsIntermarcheShoppCart = interMarcheCardView.findViewById(R.id.txt_number_products)
        txtNrbProductsPartenairShoppCart = partenairCardView.findViewById(R.id.txt_number_products)

        txtAccessModeIntermarcheShoppCart = interMarcheCardView.findViewById(R.id.txt_access_mode)
        txtAccessModePartenairShoppCart = partenairCardView.findViewById(R.id.txt_access_mode)

        iconAccessModeIntermarcheShoppCart = interMarcheCardView.findViewById(R.id.iconAccessMode)
        iconAccessModePartenairShoppCart = partenairCardView.findViewById(R.id.iconAccessMode)

        txtValorisationIntermarcheShoppCart = interMarcheCardView.findViewById(R.id.txt_valorisation_value)
        txtValorisationPartenairShoppCart = partenairCardView.findViewById(R.id.txt_valorisation_value)

        txtPriceIntermarcheShoppCart = interMarcheCardView.findViewById(R.id.txt_price)
        txtPricePartenairShoppCart = partenairCardView.findViewById(R.id.txt_price)

        interMarcheCardView.go(true)
        partenairCardView.go(true)

    }


    fun initViewAccessModeStore(store: Store) {
        txtAccessModeIntermarcheShoppCart.text = viewModel.getStoreModeAccessLabel(store, applicationContext)
        txtAccessModePartenairShoppCart.text = viewModel.getStoreModeAccessLabel(store, applicationContext)

        iconAccessModeIntermarcheShoppCart.setBackgroundResource(viewModel.getStoreModeAccessDrawable(store))
        iconAccessModePartenairShoppCart.setBackgroundResource(viewModel.getStoreModeAccessDrawable(store))
    }

    fun initShoppingCartView(shoppingCart: UiCart,
                             universes: List<ProductCategory>,
                             eCommerceAvailable: Boolean,
                             benefits: UiCartBenefits?,
                             animations: ShoppingCartAnimationsViewModel?,
                             totalPrice: String) {

        if (typeShoppingCart == TWO_PANIER) {
            initTwoPanier()
        } else if (typeShoppingCart == INTERMARCHE) {
            initPanierIntermarche(shoppingCart, universes, eCommerceAvailable,
                                  benefits, animations, totalPrice)
        } else if (typeShoppingCart == PARTENAIRES) {
            initPanierPartenaire(shoppingCart,
                                 universes,
                                 eCommerceAvailable,
                                 benefits,
                                 animations,
                                 totalPrice)
        } else if (typeShoppingCart == EMPTY) {
            initEmptyView()
        }

        interMarcheCardView.setOnClickListener(
                { view ->
                    initPanierIntermarche(shoppingCart, universes, eCommerceAvailable,
                                          benefits, animations, totalPrice)
                })

        partenairCardView.setOnClickListener(
                { view ->
                    initPanierPartenaire(shoppingCart, universes, eCommerceAvailable,
                                         benefits, animations, totalPrice)
                })

    }

    fun initEmptyView() {
        toolbar?.setNavigationOnClickListener { finish() }
        toolbar?.setTitle(R.string.shopping_cart_title)
        toolbar?.setNavigationIcon(R.drawable.ic_close)

        invalidateOptionsMenu()
        rcvIntermarchePanierView.hide(true)
        rcvMarketPlace.hide(true)
        footerView.go(true)
        twoShopCartContainer.hide(true)
        emptyShoppingCartContainer.show(true)

    }

    fun initTwoPanier(forceLoadContent : Boolean = false) {

        if ((rcvIntermarchePanierView.visibility != View.VISIBLE && rcvMarketPlace.visibility != View.VISIBLE) || forceLoadContent) {

            toolbar?.setNavigationOnClickListener { finish() }
            toolbar?.setTitle(R.string.shopping_cart_title)
            toolbar?.setNavigationIcon(R.drawable.ic_close)

            typeShoppingCart = TWO_PANIER
            invalidateOptionsMenu()

            txtTitleIntermarcheShoppCart.text = getString(R.string.shopping_cart_intermarche_title)
            txtTitlePartenairShoppCart.text = getString(R.string.shopping_cart_partenair_title)

            txtNrbProductsIntermarcheShoppCart.text = viewModel.detailsPaniers?.pdvCartJson?.nombreArticles.toString() + " " + getString(R.string.label_produits)
            txtNrbProductsPartenairShoppCart.text = viewModel.detailsPaniers?.markertPlaceCart?.nombreArticles.toString() + " " + getString(R.string.label_produits)




            viewModel.detailsPaniers?.pdvCartJson?.valorisation?.let {

                if (it.statutCalculBRI.equals("SUCCESS")) {
                    txtValorisationIntermarcheShoppCart.text = it.montantTotalBRI.toString() + getString(R.string.label_economits)
                    txtValorisationIntermarcheShoppCart.show(true)
                } else
                    txtValorisationIntermarcheShoppCart.go(true)

            }


            viewModel.detailsPaniers?.markertPlaceCart?.valorisation?.let {

                if (it.statutCalculBRI.equals("SUCCESS")) {
                    txtValorisationPartenairShoppCart.text = it.montantTotalBRI.toString() + getString(R.string.label_economits)
                    txtValorisationPartenairShoppCart.show(true)
                } else
                    txtValorisationPartenairShoppCart.go(true)

            }



            txtPriceIntermarcheShoppCart.text = decoratePrice(viewModel.detailsPaniers?.pdvCartJson?.montantTotalPanier, locale)
            txtPricePartenairShoppCart.text = decoratePrice(viewModel.detailsPaniers?.markertPlaceCart?.montantTotalPanier, locale)

            rcvIntermarchePanierView.hide(true)
            rcvMarketPlace.hide(true)
            footerView.go(true)
            twoShopCartContainer.show(true)

            interMarcheCardView.show(true)
            partenairCardView.show(true)
        }

    }


    fun initPanierIntermarche(shoppingCart: UiCart,
                              universes: List<ProductCategory>,
                              eCommerceAvailable: Boolean,
                              benefits: UiCartBenefits?,
                              animations: ShoppingCartAnimationsViewModel?,
                              totalPrice: String) {
        toolbar?.setNavigationOnClickListener { onBackPressed() }
        toolbar?.setTitle(R.string.shopping_cart_intermarche_title_view)
        toolbar?.setNavigationIcon(R.drawable.ic_arrow_back)

        typeShoppingCart = INTERMARCHE
        invalidateOptionsMenu()
        intermarchePanierView.setData(shoppingCart,
                                      universes,
                                      eCommerceAvailable,
                                      benefits,
                                      animations,
                                      PriceFormatter.format(locale, currency, viewModel.shoppingCart.totalPrice, round = true))
        twoShopCartContainer.hide(true)
        rcvIntermarchePanierView.show(true)
        rcvIntermarchePanierView.visibility = View.VISIBLE
        rcvMarketPlace.hide(true)
        footerView.show(true)

        interMarcheCardView.show(true)
    }

    fun initPanierPartenaire(shoppingCart: UiCart,
                             universes: List<ProductCategory>,
                             eCommerceAvailable: Boolean,
                             benefits: UiCartBenefits?,
                             animations: ShoppingCartAnimationsViewModel?,
                             totalPrice: String) {
        toolbar?.setNavigationOnClickListener { onBackPressed() }
        toolbar?.setTitle(R.string.shopping_cart_partenair_title_view)
        toolbar?.setNavigationIcon(R.drawable.ic_arrow_back)

        typeShoppingCart = PARTENAIRES
        invalidateOptionsMenu()

        marketPlacePanierView.setData(shoppingCart,
                                      universes,
                                      eCommerceAvailable,
                                      benefits,
                                      animations,
                                      PriceFormatter.format(locale, currency, viewModel.shoppingCart.totalPrice, round = true))

        twoShopCartContainer.hide(true)
        rcvIntermarchePanierView.hide(true)
        rcvMarketPlace.show(true)
        footerView.show(true)

        partenairCardView.show(true)
    }

    fun decoratePrice(price: Double?, locale: Locale, currency: Currency = com.intermarche.moninter.core.currency): Spannable? {
        return price?.let {
            PriceFormatter.format(locale, currency, it).let {
                val floatIndex = it.indexOf(DecimalFormatSymbols(locale).decimalSeparator)
                SpannableStringBuilder(it).apply {
                    setSpan(RelativeSizeSpan(1.55f), 0, if (floatIndex != -1) floatIndex else 0, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                }
            }
        }
    }


    override fun onBackPressed() {
        if (rcvIntermarchePanierView.visibility == View.VISIBLE || rcvMarketPlace.visibility == View.VISIBLE) {
            initTwoPanier(true)
        }
        else
        {
            finish()
        }
    }

    /* ******************* */
    /*        Menu         */
    /* ******************* */

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.shopping_cart_menu, menu)
        menu?.let {
            this.menu = it
        }

        return super.onCreateOptionsMenu(menu)
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        if (typeShoppingCart != null && typeShoppingCart == TWO_PANIER) {
            menu.findItem(R.id.empty_shop_cart)?.setVisible(false)
            menu.findItem(R.id.shop_cart_search)?.setVisible(false)
            menu.findItem(R.id.empty_shop_cart)?.isEnabled = false

        } else {
            menu.findItem(R.id.empty_shop_cart)?.isEnabled = intermarchePanierView.state == FILLED

            isEcommerceAvailable?.let {
                menu.findItem(R.id.empty_shop_cart)?.setVisible(it)
                menu.findItem(R.id.shop_cart_search)?.setVisible(it)
            }

        }

        return super.onPrepareOptionsMenu(menu)
    }


    override fun onOptionsItemSelected(item: MenuItem?): Boolean {
        when (item?.itemId) {
            R.id.empty_shop_cart -> {
                showClearCartConfirmDialog()
                true
            }
            R.id.shop_cart_search -> {
                goTo(SearchActivity.createIntent(this@ShopCartActivity))
            }
        }
        return super.onOptionsItemSelected(item)
    }


    private fun refreshData() {
        disposables += viewModel.syncCart()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { swipeRefresh.isRefreshing = true }
                .doFinally { swipeRefresh.isRefreshing = false }
                .subscribe({}, {
                    Timber.e(it)
                    if (typeShoppingCart == INTERMARCHE || typeShoppingCart == PARTENAIRES)
                        displaySnackbar(it.toCommonErrorStringRes())
                })
    }


    /* ********************** */
    /*  Dialogs & SnackBars  */
    /* ********************* */

    private fun showClearCartConfirmDialog() {
        tagManager.sendClickOnCTAClearCart()
        dialog = showAlertDialog {
            setIcon(R.drawable.img_delete)
            setTitle(R.string.shopping_cart_dialog_empty_title)
            setMessage(R.string.shopping_cart_dialog_empty_message)
            setPositiveButton(R.string.shopping_cart_dialog_empty_action_delete) { dialog, _ ->
                viewModel.clearShoppingCart()
                dialog.dismiss()
            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showBusinessExceptionDialog(message: String) {
        dialog = showAlertDialog {
            setTitle(R.string.shopping_cart_validation_warning_dialog_title)
            setIcon(R.drawable.img_warning)
            setMessage(message)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showAccountCompletionDialog() {
        dialog = showAlertDialog {
            setTitle(R.string.shopping_cart_account_completion_title)
            setMessage(R.string.shopping_cart_account_completion_message)
            setPositiveButton(R.string.ok) { dialog, _ ->
                startAccountCompletionFlow()
                dialog.dismiss()
            }
        }
    }

    private fun showProductCategory(productCategory: ProductCategory) {
        goTo(ProductShelvesActivity.createIntent(this, productCategory))

    }
    /* ******************* */
    /*   Quantity Picker   */
    /* ******************* */

    private fun showQuantityPicker(item: Item) = QuantityPickerDialog.show(this, item.product, item.quantityIncrementCount)

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int) {
        tagManager.sendUsedQuantityPickerOnShoppingCart()
        if (newQuantity == 0) {
            cancellableRemoveFromShoppingCart(product, oldQuantity)
        } else viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
    }

    private fun cancellableRemoveFromShoppingCart(product: Product, oldQuantity: Int) {
        viewModel.updateItemQuantity(product, 0, oldQuantity)
        displaySnackbar(view = shopping_cart_snackbar_container,
                        messageResId = R.string.shopping_cart_cancel_deletion_message,
                        actionResId = R.string.shopping_cart_cancel_deletion_action,
                        duration = Snackbar.LENGTH_LONG) {
            viewModel.updateItemQuantity(product, oldQuantity)
        }
    }


    /* *********************************************
     * Callbacks on delete
     * *********************************************/

    private fun onDeleteProduct(shoppingCartItem: ShoppingCart.Item) {
        tagManager.sendSwipeDeleteProductOnShoppingCart()
        cancellableRemoveFromShoppingCart(shoppingCartItem.product, shoppingCartItem.quantityIncrementCount)
    }

    private fun replaceProduct(shoppingCartItem: ShoppingCart.Item) {
        goTo(ProductReplacementActivity.createIntent(this, shoppingCartItem.product), REPLACE_REQUEST_CODE)
    }

    /* ******************* */
    /*       Validate      */
    /* ******************* */

    private fun validateUserStatus() {
        if (viewModel.isUserSignedIn) {

            disposables += viewModel.observeAccount()
                    .subscribe { account ->
                        if (account.isMinimal) showAccountCompletionDialog() else validateCart()
                    }
        } else {
            attemptLogin()
        }
    }

    private fun validateCart() {
        tagManager.sendClickOnValidateCart()
        disposables += viewModel.observeDeliverySlots()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .flatMap {
                    if (viewModel.shouldShowCheckoutConflictScreen()) {
                        return@flatMap Single.error<DeliveryMethods>(CheckoutConflictFoundException(viewModel.buildFilledSynchronizedItems(), null, Throwable()))
                    } else {
                        return@flatMap Single.just(it)
                    }
                }
                .doOnSubscribe { intermarchePanierView.startLoading() }
                .doFinally { intermarchePanierView.stopLoading() }
                .subscribe(
                        {
                            goTo(DeliveryMethodsActivity.createIntent(source = this,
                                                                      deliveryMethods = it,
                                                                      cartSummary = viewModel.getCartSummary()), CHECKOUT_REQUEST_CODE)
                        },
                        { throwable ->

                            handleError(throwable)
                        }
                )
    }

    private fun onSubstitutionClicked() {
        goTo(SubstitutionActivity.createIntent(this))
    }

    private fun onCommentClicked(shoppingCartItem: Item) {
        startActivity(CartItemCommentActivity.createIntent(this, shoppingCartItem))
    }

    private fun onDeleteUnavailableItems() {
        val undoRemove = viewModel.deleteUnavailableItems()
        displaySnackbar(view = shopping_cart_snackbar_container,
                        messageResId = if (undoRemove.size > 1) R.string.shopping_cart_cancel_deletion_message_list else R.string.shopping_cart_cancel_deletion_message,
                        actionResId = R.string.shopping_cart_cancel_deletion_action,
                        duration = Snackbar.LENGTH_LONG) {
            viewModel.addListOfProductToCart(undoRemove)
        }
    }

    private fun startAccountCompletionFlow() {
        goTo(AccountCompletionActivity.createIntent(this), COMPLETE_FORM_REQUEST_CODE)
    }

    private fun handleError(throwable: Throwable) {
        if (throwable is UnauthorizedException) {
            Timber.d("Token initialize failed, user will be logged out")
            tokenRefreshFailedLogOutUser()
            return
        }
        when (throwable) {
            is BusinessException -> {
                val message: String = when (throwable) {
                    is MinimumOrderAmountNotReachedException -> {
                        tagManager.sendErrorLaunchCheckout(ERROR_CHECKOUT_MIN_CART, throwable)
                        getString(R.string.shopping_cart_validation_warning_dialog_msg, throwable.message)
                    }
                    is ShoppingCartViewModel.NoDeliveryOptionsException -> {
                        tagManager.sendErrorLaunchCheckout(ERROR_TIME_SLOTS_REQUEST, throwable)
                        getString(R.string.shopping_cart_no_options_warning_dialog_msg)
                    }
                    else -> {
                        tagManager.sendErrorLaunchCheckout(ERROR_UNKOWN, throwable)
                        getString(R.string.error_operation_failed)
                    }
                }
                showBusinessExceptionDialog(message)
            }
            is CheckoutConflictFoundException -> {
                goTo(CheckoutConflictActivity.createIntent(this@ShopCartActivity, throwable.synchronizedItems), COMPLETE_CONFLICT_DELETION_CODE)
            }

            else -> {
                val message = throwable.toCommonErrorStringRes()
                displaySnackbar(view = shopping_cart_snackbar_container,
                                messageResId = message,
                                duration = Snackbar.LENGTH_SHORT)
            }
        }
    }

    private fun tokenRefreshFailedLogOutUser() {
        toast(R.string.error_not_authorized)
        viewModel.signOut()
    }

    private fun attemptLogin() {
        goTo(CheckoutAuthenticationActivity.createIntent(this), AUTH_REQUEST_CODE)
    }


    /* *********************************************
     * Interactions with viewModel
     * *********************************************/
    override fun onGotoShop(shopId: String) {
        startActivity(ShopActivity.createIntent(this, shopId, null))
    }

    override fun onGotoUrl(url: String) {
        openCustomTab(url)
    }

}