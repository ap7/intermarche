package com.intermarche.moninter.ui.home.v2

import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.livedata.observeAsState
import androidx.core.app.ActivityCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.batch.android.Batch
import com.bumptech.glide.Glide
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager.GALLERIES_FROM_CALLED.HOME
import com.intermarche.moninter.data.tag.BatchTagSender
import com.intermarche.moninter.data.tag.BatchTagSender.Companion.BATCH_ECOM_ATTRIBUTE_NAME
import com.intermarche.moninter.databinding.HomeActivityBinding
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.ShortcutFactory
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.LuckyCartBannerCompose
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyDownloadableVouchersViewModel.Listener
import com.intermarche.moninter.ui.account.loyalty.voucher.DownloadableVouchersActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.signout.SocialAccountSignoutDelegate
import com.intermarche.moninter.ui.account.signout.SocialAccountSignoutDelegateImpl
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.goToScanActivity
import com.intermarche.moninter.ui.home.HomeViewModel
import com.intermarche.moninter.ui.home.v3.homepromotion.HomePromotionSliderComposable
import com.intermarche.moninter.ui.home.v3.homepromotion.HomeTileProspectusComposable
import com.intermarche.moninter.ui.home.view.StoreAndLastOrderCompose
import com.intermarche.moninter.ui.order.itm.OrderDetailActivity
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_FLAGSHIP
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.prospectus.prosprectusList.ProspectusListActivity
import com.intermarche.moninter.ui.quickShopping.QuickShoppingActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.delivery.TimeSlotsActivity
import com.intermarche.moninter.ui.store.details.StoreDetailsActivityResultContract
import com.intermarche.moninter.ui.store.details.StoreDetailsLauncherParams
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorLauncherParams
import com.intermarche.moninter.ui.utils.clickhandler.handleLuckyCartClick
import com.intermarche.moninter.ui.utils.clickhandler.onGallerieSelected
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.util.Calendar
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import timber.log.Timber

@Suppress("TooManyFunctions")
class HomeActivity :
    NavigableShoppingCartToolbarActivity(
        R.layout.home_activity,
        Type.HOME,
        true
    ),
    Listener,
    QuantityPickerDialog.OnDialogInteractionListener,
    ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback,
    SocialAccountSignoutDelegate by SocialAccountSignoutDelegateImpl() {

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        auctionId: String?
    ) {
        tagManager.tagAddToCart(
            product,
            newQuantity = newQuantity,
            oldQuantity = oldQuantity,
            auctionId = auctionId
        )
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
    }

    companion object {
        private const val Home_SCREEN_NAME_TAG_NOT_ECOM = "home_magasin_non_ecommerce"
        private const val Home_SCREEN_NAME_TAG_ECOM = "home_magasin_ecommerce"
        private const val SHOW_POP_UP_LOGOUT_EXTRA = "show_pop_up_extra"
        private const val SHOW_ACCOUNT_CREATION_SNACKBAR = "SHOW_ACCOUNT_CREATION_SNACKBAR"
        var redirectionNeeded: String? = null
        fun createIntent(
            source: Context,
            showLogoutPopup: Boolean = false,
            showAccountCreationConfirmation: Boolean = false
        ) =
            source.intentFor<HomeActivity>().apply {
                if (showLogoutPopup) {
                    putExtra(SHOW_POP_UP_LOGOUT_EXTRA, true)
                }
                if (showAccountCreationConfirmation) {
                    putExtra(SHOW_ACCOUNT_CREATION_SNACKBAR, true)
                }
            }

        fun createIntentNewTask(source: Context): Intent = source.intentFor<HomeActivity>().apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
    }

    private val swipeRefresh by bindView<SwipeRefreshLayout>(R.id.swipe_refresh_home)

    private var pdvId: String? = null

    val disposables = CompositeDisposable()
    private val storeDisposable = CompositeDisposable()
    private val lifeTimeDisposables = CompositeDisposable()

    @Inject
    lateinit var viewModel: HomeViewModel

    @Inject
    lateinit var syncAccountInteractor: SyncAccountInteractor

    @Inject
    lateinit var homeCustomisationViewModelFactory: HomeCustomisationViewModelFactory
    private lateinit var homeCustomisationViewModel: HomeCustomisationViewModel
    override val bindings by bind<HomeActivityBinding>(R.id.cl_root_content)
    private val storeLocatorActivityResultLauncher =
        registerForActivityResult(StoreLocatorActivityResultContract()) { result ->
            result?.let {
                tagManager.sendUserChoseAStore()
                viewModel.onStoreChanged()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                remoteConfigContract.onFetchFinished.filter { it.isSuccess }.collectLatest {
                    syncWithRemoteConfig()
                }
            }
        }
        redirectionNeeded?.let {
            redirect(Uri.parse(it))
            redirectionNeeded = null
        }
        injector.appComponent().inject(this)
        ShortcutFactory().createShortcuts(this)
        setSupportActionBar(findViewById(R.id.home_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(false)
        swipeRefresh.setOnRefreshListener(::onRefreshAll)
        manageExtras()
        lifecycle.addObserver(viewModel)
        bindings.model = viewModel
        bindings.lifecycleOwner = this
        viewModel.goToUrl.observe(
            this
        ) { pair ->
            pair?.let {
                it.second?.let {
                    trackRemoteRowClick(it)
                }
                redirect(it.first)
            }
        }
        viewModel.homeGalleries.onHomeGalleryLoaded.observe(this) { list ->
            tagManager.sendGalleriesECom(homeShop = list, from = HOME)
        }

        viewModel.onAddToShoppingList.observe(this) { product ->
            addToShoppingCartList(product)
        }

        viewModel.onAddToShoppingCart.observe(this) {
            val model = it.first
            val isInCart = it.second
            addToShoppingCart(model.product, isInCart, it.third)
        }
        viewModel.onShowProductDetails.observe(
            this,
            Observer {
                showDetailsProduct(it)
            }
        )

        viewModel.goToShop.observe(this) {
            redirectToShop(it)
        }

        viewModel.onProspectusItemTitleClicked.observe(this) {
            redirectToProspectus()
        }

        bindings.btnConfigureHome.setOnClickListener {
            goTo(Intent(this, HomeCustomisationActivity::class.java))
        }
        bindings.searchContainer.setOnClickListener {
            goTo(SearchActivity.createIntent(this@HomeActivity))
        }
        bindings.toolbarSearchContainer.toolbarSearchContainerView.setOnClickListener {
            if (bindings.toolbarSearchContainer.toolbarSearchContainerView.visibility == View.VISIBLE) {
                goTo(SearchActivity.createIntent(this@HomeActivity))
            }
        }
        bindings.homeScanToolbar.setOnClickListener { scanIcon ->
            scanIcon?.visibility.let {
                if (it == View.VISIBLE) {
                    goToScanActivity()
                }
            }
        }

        handleScanProduct()
        homeCustomisationViewModel = getViewModel { homeCustomisationViewModelFactory.supply() }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.homeGalleries.onShopSelected.collectLatest {
                    this@HomeActivity.onGallerieSelected(it, from = HOME, tagManager)
                }
            }
        }
        lifeTimeDisposables += viewModel.observeSearchType()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .distinctUntilChanged()
            .subscribe(
                {
                    bindings.stuffContainer.searchType = it
                    viewModel.searchAvailable.set(it.isTextAvailable || it.isScanAvailable)
                    viewModel.scanOnly.set(!it.isTextAvailable && it.isScanAvailable)
                    viewModel.searchTextMode.set(it.isTextAvailable && it.isScanAvailable)
                },
                { error -> Timber.w(error) }
            )

        lifecycleScope.launchWhenStarted {
            viewModel.singleEvent.collect {
                when (it) {
                    is HomeViewModel.SingleEvent.TagStickersBalance ->
                        tagManager.sendStickersBalances(it.sitckersBalance)
                }
            }
        }

        bindings.homeStoreAndLastOrderCompose.setContent {
            StoreAndLastOrderCompose(
                viewModel.state,
                onRedoOrderClick = { goTo(QuickShoppingActivity.createIntent(this)) },
                onOrderClick = { orderPlaced ->
                    goTo(OrderDetailActivity.createIntent(this, orderPlaced.orderNumber))
                },

                onClickStoreDetails = {
                    val storeItm = tagContext.screensVariables[TagContext.STORE_ID_ITM_KEY]
                    val storeCity = tagContext.screensVariables[TagContext.STORE_ID_ITM_KEY]
                    tagManager.tagEvent(
                        appellant = getString(R.string.interaction_home_show_shop_details),
                        eventLabel = "$storeItm::$storeCity"
                    )
                    viewModel.state.value.store?.let {
                        goTo(
                            StoreDetailsActivityResultContract().createIntent(
                                this,
                                StoreDetailsLauncherParams(StoreType.DRIVE, it)
                            )
                        )
                    }
                },

                onClickChangeStore = {
                    storeLocatorActivityResultLauncher.launch(
                        StoreLocatorLauncherParams(
                            StoreType.DRIVE
                        )
                    )
                },
                onClickTimeSlots = { goTo(TimeSlotsActivity.createIntent(this)) },
                onClickNoLoyalty = {
                    goTo(AccountActivity.createIntent(this@HomeActivity))
                },
                onClickLoyatyOk = {
                    goTo(LoyaltyActivity.createIntent(this@HomeActivity))
                }
            )
        }

        bindings.luckyCartBanner.setContent {
            val luckyCartAdState = viewModel.luckyCartAd.observeAsState()
            LuckyCartBannerCompose(luckyCartAdState.value, false, onLuckyCartAdCLick = {
                viewModel.luckyCartUseCase.trackClick(it)
                this.handleLuckyCartClick(it)
            })
        }

        viewModel.homePromotionSliderState.map { it.isVisible }.distinctUntilChanged().onEach {
            bindings.homePromotionSlider.isVisible = it
        }.launchIn(lifecycleScope)

        bindings.homePromotionSlider.apply {
            setContent {
                val homePromotionSliderState =
                    viewModel.homePromotionSliderState.collectAsState()
                MonInterTheme {
                    HomePromotionSliderComposable(
                        shopsState = homePromotionSliderState.value,
                        onHomeShopRedirection = {
                            redirectToShop(it)
                        },
                        onHomeShopSelected = { shopSelected ->
                            viewModel.onHomeShopSelected(shopSelected)
                        },
                        retryFetch = {
                            viewModel.retryFetchHomeShopProductList()
                        },
                        listenerCellProduct = { action: CellProductActions,
                            cell: CellProductModel ->
                            when (action) {
                                CellProductActions.PRODUCT -> {
                                    showDetailsProduct(cell.product)
                                    tagManager.tagInteractionOnHomeSliderProduct(
                                        cell.product.idProduit
                                    )
                                }
                                CellProductActions.SHOPPING_LIST -> {
                                    addToShoppingCartList(cell.product)
                                }
                                CellProductActions.ADD_CART -> {
                                    addToShoppingCart(cell.product, false, null)
                                }
                                CellProductActions.ADD_CART_QUANTITY -> {
                                    addToShoppingCart(cell.product, true, null)
                                }
                                CellProductActions.ALTERNATIVES -> {
                                    // Nothing to do
                                }
                                CellProductActions.DELETE -> {
                                    // Nothing to do
                                }
                                CellProductActions.COMMENT -> {
                                    // Nothing to do
                                }
                            }
                        }
                    )
                }
            }
        }
        if (FeatureFlippingConfig.isAbTestSliderHomePageEnabled()) {
            viewModel.homePromotionSliderState.map { it.isVisible }.distinctUntilChanged().onEach {
                bindings.homeTileProspectus.isVisible = it
            }.launchIn(lifecycleScope)
            bindings.homeTileProspectus.setContent {
                MonInterTheme {
                    HomeTileProspectusComposable(
                        onProspectusRedirection = {
                            redirectToProspectus()
                        }
                    )
                }
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.showAccountIncompleteFlow.collectLatest {
                    if (it) {
                        handleSocialAccountSignOutPopup(this@HomeActivity, false)
                    }
                }
            }
        }
    }

    private fun manageExtras() {
        if (intent.getBooleanExtra(SHOW_ACCOUNT_CREATION_SNACKBAR, false)) {
            displaySnackbar(messageRes = R.string.home_social_account_creation_success)
            intent.removeExtra(SHOW_ACCOUNT_CREATION_SNACKBAR)
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleScanProduct()
        intent?.let {
            if (it.getBooleanExtra(SHOW_POP_UP_LOGOUT_EXTRA, false)) {
                showLogoutPopup()
                intent.removeExtra(SHOW_POP_UP_LOGOUT_EXTRA)
            }
        }
    }

    private fun manageInAppBatch() {
        tagManager.setBatchDoNotDisturbMode(false)
        val message = Batch.Messaging.popPendingMessage()
        message?.let {
            Batch.Messaging.show(this, it)
        }
    }

    private fun showLogoutPopup() {
        showAlertDialog {
            setTitle(R.string.home_logout_popup_title)
            setMessage(R.string.home_logout_popup_message)
            setPositiveButton(R.string.home_logout_popup_positve_action) { dialogInterface, _ ->
                dialogInterface.dismiss()
                launchSignInFragment()
            }
            setNegativeButton(R.string.home_logout_popup_negative_action) { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
        }
    }

    private fun handleScanProduct() {
        bindings.icnSearchWithScan.setOnClickListener {
            goToScanActivity()
        }
        bindings.scanOnlyContainer.setOnClickListener {
            goToScanActivity(false)
        }
    }

    override fun onResume() {
        super.onResume()
        if (ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                android.Manifest.permission.POST_NOTIFICATIONS
            )
        ) {
            Batch.Push.requestNotificationPermission(this)
        }
        manageInAppBatch()
        loadHeaderRemoteImage()
        storeDisposable += viewModel.observeStore()
            .distinctUntilChanged()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                bindStore(it)
            }, {
                if (it is StoreStatusException) {
                    handleStoreStatus(it.storeStatus)
                }
                Timber.e(it)
            })

        disposables += viewModel.requestAccountSync()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                {
                    val welcomeMsg = viewModel.getWelcomeMsg(
                        viewModel.userFirstName,
                        this.applicationContext,
                        Calendar.getInstance()
                    )
                    bindings.txtUserName.wording = welcomeMsg
                },
                { Timber.e(it, "Account sync failed") }
            )

        val welcomeMsg = viewModel.getWelcomeMsg(
            viewModel.userFirstName,
            this.applicationContext,
            Calendar.getInstance()
        )

        bindings.txtUserName.wording = welcomeMsg
    }

    private fun syncWithRemoteConfig() {
        viewModel.onRemoteConfigSynced()
        lifeTimeDisposables += viewModel.observeIncidentPelClosed()
            .subscribe({
                showBusinessExceptionDialog(
                    getString(R.string.incidents_pel_title_closed),
                    getString(R.string.incidents_pel_end),
                    cta = getString(R.string.close_dialog)
                )
            }, {
            })
        lifeTimeDisposables += viewModel.observeRemoteActions()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                val remoteAction = it.first
                val storeName = it.second
                val isUserLogin = it.third
                showAlertDialog {
                    setTitle(
                        getString(
                            R.string.title_change_pdv_force,
                            storeName.uppercase(
                                countryLocale
                            )
                        )
                    )
                    setMessage(getString(R.string.message_change_pdv_force))
                    setCancelable(false)
                    setPositiveButton(getString(R.string.cta_change_pdv_force)) { _, _ ->
                        if (isUserLogin) {
                            if (remoteAction.restData && remoteAction.logout) {
                                logoutSessionEnded(true)
                                finish()
                            } else {
                                logoutSessionEnded(false)
                            }
                        }
                    }
                }
            }, {
            })
    }

    private fun loadHeaderRemoteImage() {
        disposables += viewModel.loadHomeHeaderImage()
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                Glide.with(this@HomeActivity)
                    .load(it)
                    .centerCrop()
                    .error(R.drawable.ic_home_background_image)
                    .into(bindings.placeholderParallax)
            }, {
                Timber.e(it)
                bindings.placeholderParallax.setImageResource(R.drawable.ic_home_background_image)
            })
    }

    private fun trackRemoteRowClick(eventName: String) {
        tagManager.tagEvent(
            appellant = eventName,
            eventLabel = getString(R.string.interaction_score_innit_perso_score_home)
        )
    }

    private fun bindStore(storeStatus: StoreStatus) {
        handleStoreStatus(storeStatus)
        when (storeStatus) {
            is StorePresent -> {
                pdvId = storeStatus.store.id

                val isStoreEcom = storeStatus.store.eCommerceIsAvailable()
                if (isStoreEcom) {
                    contentSquareScreenName = Home_SCREEN_NAME_TAG_ECOM
                    //   manageNextTimeSlot()
                } else {
                    contentSquareScreenName = Home_SCREEN_NAME_TAG_NOT_ECOM
                    // homeStoreLayout.hideNextTimeSlot()
                }
                BatchTagSender.saveAttribute(BATCH_ECOM_ATTRIBUTE_NAME, isStoreEcom)
                tagManager.tagScreenView(screenName, contentSquareScreenName)
            }
            else -> {
            }
        }
    }

    override fun onPause() {
        super.onPause()
        disposables.clear()
        storeDisposable.clear()
    }

    override fun onDestroy() {
        lifeTimeDisposables.clear()
        disposables.clear()
        super.onDestroy()
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        // if the viewId is not null, "click" event outside of this view will call onTouchOutside
        viewModel.gasPricesViewModel.touchOutsideViewId?.let { viewId ->

            // Prevent global actions, that could be triggered through the view.
            bindings.swipeRefreshHome.isEnabled = false

            val viewRect = Rect()
            findViewById<View>(viewId)?.getGlobalVisibleRect(viewRect)
            if (!viewRect.contains(ev.rawX.toInt(), ev.rawY.toInt())) {
                if (ev.action == MotionEvent.ACTION_UP) {
                    // User finalise a touch action, outside of the view -->
                    viewModel.gasPricesViewModel.onTouchOutside(ev)
                }
                return true
            }
        } ?: run {
            // Restore global actions.
            if (!bindings.swipeRefreshHome.isEnabled) {
                bindings.swipeRefreshHome.isEnabled = true
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    /* *********************************************
     * ViewModel listener
     * *********************************************/
    override fun onShowMore(isMaximumReached: Boolean, isPressOnZone: Boolean) {
        goTo(
            DownloadableVouchersActivity.createIntent(
                context = this,
                showLoadedVouchers = isMaximumReached
            )
        )
    }

// ================================================
// Private methods
// ================================================

    private fun onRefreshAll() {
        viewModel.apply {
            retryLoyalty()
            retryPendingOrders()
            retryShopAnimationsLoad()
            retryGalleries()
            retryNextSlot()
            storeDisposable += forceRefreshStore()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    bindStore(StorePresent(it))
                }, {
                    Timber.e(it)
                })
        }
        loadHeaderRemoteImage()
        swipeRefresh.isRefreshing = false
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }

    private fun addToShoppingCart(product: Product, isInCart: Boolean, auctionId: String?) {
        if (!isInCart) {
            addToShoppingCart(
                product,
                tagManager = tagManager,
                action = { quantity ->
                    viewModel.updateItemQuantity(product, quantity)
                },
                isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(
                    product
                ),
                auctionId = auctionId
            )?.show()
        } else {
            QuantityPickerDialog.show(
                this@HomeActivity,
                product,
                viewModel.shoppingCart[product.getIdProduct()]?.quantityIncrementCount,
                offerId = null,
                auctionId = auctionId
            )
        }
    }

    private fun showDetailsProduct(product: Product) {
        goTo(
            ProductDetailsActivity.createIntent(
                this@HomeActivity,
                product,
                FROM_FLAGSHIP
            )
        )
    }

    private fun redirectToShop(shopId: String) {
        startActivity(ShopActivity.createIntent(this, shopId))
        tagManager.tagInteractionOnHomeSliderShop(shopId)
    }

    private fun redirectToProspectus() {
        goTo(ProspectusListActivity.createIntent(this@HomeActivity))
        tagManager.tagInteractionProspectusCardClick()
    }
}
