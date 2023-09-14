package com.intermarche.moninter.ui.home.v2

import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.batch.android.Batch
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.AddToCartFrom
import com.intermarche.moninter.core.analytics.AddToCartFrom.CONSUMER_PROMOTION_PRODUCT
import com.intermarche.moninter.core.analytics.ConsumerLoyaltyCardType
import com.intermarche.moninter.core.analytics.ConsumerPromotionType
import com.intermarche.moninter.core.analytics.GalleriesFromCalled.HOME
import com.intermarche.moninter.core.analytics.HOME_PROMOTION_LIST_SCREEN
import com.intermarche.moninter.core.analytics.HomeSliderBlocType
import com.intermarche.moninter.core.analytics.INTERACTION_BLOC_HOME_RECEIPT
import com.intermarche.moninter.core.analytics.INTERACT_CHANGE_STORE_EVENT
import com.intermarche.moninter.core.analytics.INTERACT_SHOW_TIME_SLOT_EVENT
import com.intermarche.moninter.core.analytics.STORE_ID_ITM_KEY
import com.intermarche.moninter.core.analytics.data.batch.BatchTagSender
import com.intermarche.moninter.core.analytics.data.batch.BatchTagSender.Companion.BATCH_ECOM_ATTRIBUTE_NAME
import com.intermarche.moninter.databinding.HomeActivityBinding
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.shop.PROMOTION_SHOP_ID
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.StoreStatusUnknown
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserShouldChooseBetween
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.GAMES_HUB_PATH
import com.intermarche.moninter.system.ShortcutFactory
import com.intermarche.moninter.system.TICKETS_HISTORY_PATH
import com.intermarche.moninter.tools.analytics.LocalImpressionState
import com.intermarche.moninter.tools.analytics.LocalTagManager
import com.intermarche.moninter.tools.analytics.rememberDefaultImpressionState
import com.intermarche.moninter.tools.analytics.resetImpressionWhenResumed
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.LuckyCartBannerCompose
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesActivity
import com.intermarche.moninter.ui.account.signout.SocialAccountSignoutDelegate
import com.intermarche.moninter.ui.account.signout.SocialAccountSignoutDelegateImpl
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.utils.quantityStringRes
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.FavouriteProductsActivity
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.home.EmptyLoyaltyUiData
import com.intermarche.moninter.ui.home.HomeViewModel
import com.intermarche.moninter.ui.home.LoyaltyCardUiData
import com.intermarche.moninter.ui.home.PromotionType
import com.intermarche.moninter.ui.home.UndefinedHomeLoyaltyUiData
import com.intermarche.moninter.ui.home.UserProLoyaltyUiData
import com.intermarche.moninter.ui.home.v3.homepromotion.ConsumerPromotionProductBottomSheetContent
import com.intermarche.moninter.ui.home.v3.homepromotion.HomePromotionSliderComposable
import com.intermarche.moninter.ui.home.view.StoreAndLastOrderCompose
import com.intermarche.moninter.ui.home.view.bloc.ConsumerPromotionItemAction
import com.intermarche.moninter.ui.home.view.bloc.GameItemAction
import com.intermarche.moninter.ui.home.view.bloc.ProspectusItemAction
import com.intermarche.moninter.ui.order.itm.OrderDetailActivity
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_FLAGSHIP
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.families.endcaps.RoundModalBottomSheetCompose
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.prospectus.prosprectusList.ProspectusListActivity
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.delivery.TimeSlotsActivity
import com.intermarche.moninter.ui.store.details.StoreDetailsActivityResultContract
import com.intermarche.moninter.ui.store.details.StoreDetailsLauncherParams
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.store.shop.defaultList.ProductDefaultListViewModel
import com.intermarche.moninter.ui.store.shop.defaultList.ProductListData
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorLauncherParams
import com.intermarche.moninter.ui.utils.clickhandler.handleLuckyCartClick
import com.intermarche.moninter.ui.utils.clickhandler.onGallerieSelected
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@Suppress("TooManyFunctions", "LargeClass")
class HomeActivity :
    NavigableShoppingCartToolbarActivity(
        layoutId = R.layout.home_activity,
        type = Type.HOME,
        isRootActivity = true,
    ),
    QuantityPickerDialog.OnDialogInteractionListener,
    ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback,
    SocialAccountSignoutDelegate by SocialAccountSignoutDelegateImpl() {

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        adTrackingMetaData: AdTrackingMetaData?,
        from: AddToCartFrom?,
    ) {
        tagManager.tagAddToCart(
            product = product,
            newQuantity = newQuantity,
            oldQuantity = oldQuantity,
            from = from ?: AddToCartFrom.CLASSIC,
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
            showAccountCreationConfirmation: Boolean = false,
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
    lateinit var userSession: UserSession

    @Inject
    lateinit var syncAccountInteractor: SyncAccountInteractor
    val bindings by bind<HomeActivityBinding>(R.id.cl_root_content)
    private val storeLocatorActivityResultLauncher =
        registerForActivityResult(StoreLocatorActivityResultContract()) { result ->
            result?.let {
                viewModel.onStoreChanged()
            }
        }

    private val consumerPromotionProductListViewModel by viewModels<ProductDefaultListViewModel> {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ProductDefaultListViewModel(
                    productList = viewModel.currentPromotionProducts,
                    application = application,
                    userSession = userSession,
                    shoppingCart = viewModel.shoppingCart,
                ) as T
            }
        }
    }

    private val consumerProductListListener: (CellProductActions, CellProductModel) -> Unit =
        { action, productCell ->
            when (action) {
                CellProductActions.PRODUCT -> {
                    viewModel.tagEcommerceConsumerPromotionProductSelection(
                        product = productCell.product,
                    )
                    showDetailsProduct(productCell.product)
                }

                CellProductActions.SHOPPING_LIST -> {
                    addToShoppingCartList(productCell.product)
                }

                CellProductActions.ADD_CART -> {
                    addToShoppingCart(
                        productCell.product,
                        tagManager = tagManager,
                        from = CONSUMER_PROMOTION_PRODUCT,
                        action = { quantity ->
                            viewModel.updateItemQuantity(productCell.product, quantity)
                        },
                    )
                }

                CellProductActions.ADD_CART_QUANTITY -> {
                    addToShoppingCart(productCell.product, true, null)
                }

                CellProductActions.ALTERNATIVES -> {
                    goTo(
                        RecommendationActivity.createIntent(
                            this,
                            productCell.product,
                            screenName = RecommendationScreenTag.SHOP,
                        ),
                    )
                }

                CellProductActions.DELETE -> {
                    // Nothing to do
                }

                CellProductActions.COMMENT -> {
                    // Nothing to do
                }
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
            this,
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
        viewModel.onShowProductDetails.observe(this) {
            showDetailsProduct(it)
        }

        viewModel.goToShop.observe(this) {
            redirectToShop(it)
        }

        viewModel.onProspectusItemTitleClicked.observe(this) {
            tagManager.tagInteractionProspectusCardClick()
            redirectToProspectus()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                launch {
                    viewModel.homeGalleries.onShopSelected.collectLatest {
                        this@HomeActivity.onGallerieSelected(it, from = HOME, tagManager)
                    }
                }
                launch {
                    viewModel.singleEvent.collect {
                        when (it) {
                            is HomeViewModel.SingleEvent.TagStickersBalance ->
                                tagManager.sendStickersBalances(it.sitckersBalance)
                        }
                    }
                }
                launch {
                    viewModel.showAccountIncompleteFlow.collectLatest {
                        if (it) {
                            handleSocialAccountSignOutPopup(this@HomeActivity, false)
                        }
                    }
                }
            }
        }

        bindings.homeStoreAndLastOrderCompose.setContent {
            MonInterTheme {
                CompositionLocalProvider(
                    LocalImpressionState provides rememberDefaultImpressionState(),
                    LocalTagManager provides tagManager,
                ) {
                    StoreAndLastOrderCompose(
                        modifier = Modifier.resetImpressionWhenResumed(),
                        state = viewModel.state,
                        onOrderClick = { orderPlaced ->
                            tagManager.tagInteractionOrderBloc(orderPlaced.status.name)
                            goTo(OrderDetailActivity.createIntent(this, orderPlaced.orderNumber))
                        },
                        onClickStoreDetails = {
                            val storeItm = tagContext.screensVariables[STORE_ID_ITM_KEY]
                            val storeCity = tagContext.screensVariables[STORE_ID_ITM_KEY]
                            tagManager.tagEvent(
                                appellant = getString(R.string.interaction_home_show_shop_details),
                                eventLabel = "$storeItm::$storeCity",
                            )
                            viewModel.state.value.store?.let {
                                goTo(
                                    StoreDetailsActivityResultContract().createIntent(
                                        this,
                                        StoreDetailsLauncherParams(StoreType.DRIVE, it),
                                    ),
                                )
                            }
                        },

                        onClickChangeStore = {
                            tagManager.tagEvent(INTERACT_CHANGE_STORE_EVENT)
                            storeLocatorActivityResultLauncher.launch(
                                StoreLocatorLauncherParams(
                                    StoreType.DRIVE,
                                ),
                            )
                        },
                        onClickTimeSlots = {
                            tagManager.tagEvent(INTERACT_SHOW_TIME_SLOT_EVENT)
                            goTo(TimeSlotsActivity.createIntent(this))
                        },
                        onPortugalLoyaltyClicked = { hasValidLoyaltyCard ->
                            if (hasValidLoyaltyCard) {
                                goTo(AccountAdvantagesActivity.createIntent(this@HomeActivity))
                            } else {
                                goTo(AccountActivity.createIntent(this@HomeActivity))
                            }
                        },
                        onItemClicked = { action ->
                            when (action) {
                                is ConsumerPromotionItemAction -> {
                                    tagManager.tagInteractionHomeSliderBloc(HomeSliderBlocType.PROMOTIONS)
                                    handleConsumerPromotionBlockClicked(blocPromotionType = action.type)
                                }

                                GameItemAction -> {
                                    tagManager.tagInteractionHomeSliderBloc(HomeSliderBlocType.GAME)
                                    redirectToDeeplink(deeplinkValue = GAMES_HUB_PATH)
                                }

                                ProspectusItemAction -> {
                                    tagManager.tagInteractionHomeSliderBloc(HomeSliderBlocType.PROSPECTUS)
                                    redirectToProspectus()
                                }
                            }
                        },
                        onLoyaltyBlockClicked = { homeLoyaltyUiData ->
                            when (homeLoyaltyUiData) {
                                EmptyLoyaltyUiData -> {
                                    goTo(AccountActivity.createIntent(this))
                                    tagManager.tagInteractionLoyaltyBloc(
                                        type = ConsumerLoyaltyCardType.WITHOUT_LOYALTY_CARD,
                                    )
                                }

                                is LoyaltyCardUiData -> {
                                    goTo(AccountAdvantagesActivity.createIntent(this))
                                    tagManager.tagInteractionLoyaltyBloc(
                                        type = ConsumerLoyaltyCardType.WITH_LOYALTY_CARD,
                                    )
                                }

                                is UserProLoyaltyUiData -> {
                                    goTo(AccountAdvantagesActivity.createIntent(this))
                                    tagManager.tagInteractionLoyaltyBloc(
                                        type = ConsumerLoyaltyCardType.WITHOUT_LOYALTY_CARD,
                                    )
                                }

                                UndefinedHomeLoyaltyUiData -> Unit
                            }
                        },
                        onReceiptClick = {
                            redirectToDeeplink(TICKETS_HISTORY_PATH)
                            tagManager.tagEvent(INTERACTION_BLOC_HOME_RECEIPT)
                        },
                    )
                }
            }
        }

        bindings.luckyCartBanner.setContent {
            val luckyCartAdState = viewModel.luckyCartAd.observeAsState()
            LuckyCartBannerCompose(luckyCartAdState.value, false, onLuckyCartAdCLick = {
                viewModel.luckyCartUseCase.trackClick(it)
                this.handleLuckyCartClick(it)
            })
        }

        bindings.homePromotionSlider.setContent {
            val homePromotionSliderState =
                viewModel.homePromotionSliderState.collectAsStateWithLifecycle()
            MonInterTheme {
                HomePromotionSliderComposable(
                    modifier = Modifier,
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
                    listenerCellProduct = {
                            action: CellProductActions,
                            cell: CellProductModel,
                        ->
                        when (action) {
                            CellProductActions.PRODUCT -> {
                                showDetailsProduct(cell.product)
                                tagManager.tagInteractionOnHomeSliderProduct(
                                    cell.product.idProduit,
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

                            CellProductActions.ALTERNATIVES, CellProductActions.DELETE, CellProductActions.COMMENT -> {
                                // Nothing to do
                            }
                        }
                    },
                )
            }
        }
        consumerProductBottomSheetContent()
    }

    private fun consumerProductBottomSheetContent() {
        inflate(
            R.layout.consumer_promotion_product_bottom_sheet,
            findViewById(R.id.navigable_constraint_layout),
            true,
        )
        val composeView: ComposeView = findViewById(R.id.home_cosumer_promotion_bottom_sheet)

        composeView.setContent {
            val listProductCell =
                consumerPromotionProductListViewModel.productListData.collectAsStateWithLifecycle(
                    initialValue = ProductListData(emptyList(), false),
                )
            if (listProductCell.value.list.isEmpty()) {
                viewModel.hideAllConsumerProducts()
            }
            MonInterTheme {
                RoundModalBottomSheetCompose(
                    sheetOpeningState = viewModel.consumerPromotionProductBottomSheetState,
                    onContentVisible = {
                        viewModel.tagEcommerceConsumerPromotionProductImpression(
                            listProductCell.value.list,
                            viewModel.shoppingCart,
                        )
                        tagManager.tagScreenView(HOME_PROMOTION_LIST_SCREEN)
                    },
                ) {
                    val subtitle = quantityStringRes(
                        R.plurals.home_high_light_message_connected_user_product_number,
                        listProductCell.value.list.size,
                        listProductCell.value.list.size,
                    )
                    ConsumerPromotionProductBottomSheetContent(
                        subTitle = subtitle,
                        data = listProductCell.value,
                        listener = consumerProductListListener,
                        onClickUsualProduct = {
                            goTo(FavouriteProductsActivity.createIntent(applicationContext))
                            tagManager.tagInteractionUsualProductBottomSheet()
                        },
                        onClickPromotionShop = {
                            goTo(
                                ShopActivity.createIntent(
                                    source = applicationContext,
                                    shopId = PROMOTION_SHOP_ID,
                                ),
                            )
                        },
                    )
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

    override fun onResume() {
        super.onResume()
        if (ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                android.Manifest.permission.POST_NOTIFICATIONS,
            )
        ) {
            Batch.Push.requestNotificationPermission(this)
        }
        manageInAppBatch()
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
    }

    private fun syncWithRemoteConfig() {
        viewModel.onRemoteConfigSynced()
        lifeTimeDisposables += viewModel.observeIncidentPelClosed()
            .subscribe({
                showBusinessExceptionDialog(
                    getString(R.string.incidents_pel_title_closed),
                    getString(R.string.incidents_pel_end),
                    cta = getString(R.string.close_dialog),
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
                                countryLocale,
                            ),
                        ),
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

    private fun trackRemoteRowClick(eventName: String) {
        tagManager.tagEvent(
            appellant = eventName,
            eventLabel = getString(R.string.interaction_score_innit_perso_score_home),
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
                } else {
                    contentSquareScreenName = Home_SCREEN_NAME_TAG_NOT_ECOM
                }
                BatchTagSender.saveAttribute(BATCH_ECOM_ATTRIBUTE_NAME, isStoreEcom)
                tagManager.tagScreenView(screenName, contentSquareScreenName)
            }

            is StoreStatusUnknown, UserShouldChoose, is UserShouldChooseBetween -> Unit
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
        viewModel.gasPricesViewModel?.touchOutsideViewId?.let { viewId ->

            // Prevent global actions, that could be triggered through the view.
            bindings.swipeRefreshHome.isEnabled = false

            val viewRect = Rect()
            findViewById<View>(viewId)?.getGlobalVisibleRect(viewRect)
            if (!viewRect.contains(ev.rawX.toInt(), ev.rawY.toInt())) {
                if (ev.action == MotionEvent.ACTION_UP) {
                    // User finalise a touch action, outside of the view -->
                    viewModel.gasPricesViewModel?.onTouchOutside(ev)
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

// ================================================
// Private methods
// ================================================

    private fun onRefreshAll() {
        viewModel.run {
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
        swipeRefresh.isRefreshing = false
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }

    private fun addToShoppingCart(
        product: Product,
        isInCart: Boolean,
        adTrackingMetaData: AdTrackingMetaData? = null,
    ) {
        if (isInCart) {
            QuantityPickerDialog.show(
                this@HomeActivity,
                product,
                viewModel.shoppingCart[product.getIdProduct()]?.quantityIncrementCount,
                offerId = null,
                adTrackingMetaData = adTrackingMetaData,
            )
        } else {
            addToShoppingCart(
                product,
                tagManager = tagManager,
                action = { quantity ->
                    viewModel.updateItemQuantity(product, quantity)
                },
                isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(
                    product,
                ),
                adTrackingMetaData = adTrackingMetaData,
            )?.show()
        }
    }

    private fun showDetailsProduct(product: Product) {
        goTo(
            ProductDetailsActivity.createIntent(
                this@HomeActivity,
                product,
                FROM_FLAGSHIP,
            ),
        )
    }

    private fun redirectToShop(shopId: String) {
        startActivity(ShopActivity.createIntent(this, shopId))
        tagManager.tagInteractionOnHomeSliderShop(shopId)
    }

    private fun redirectToProspectus() {
        goTo(ProspectusListActivity.createIntent(this@HomeActivity))
    }

    private fun handleConsumerPromotionBlockClicked(blocPromotionType: PromotionType) {
        when (blocPromotionType) {
            PromotionType.PROMOTION_PRODUCT -> {
                viewModel.showAllConsumerProducts()
                tagManager.tagInteractionConsumerPromotionBloc(
                    type = ConsumerPromotionType.WITH_PROMOTION_PRODUCT,
                )
            }

            PromotionType.NEUTRAL_PROMOTION_PRODUCT -> {
                viewModel.showAllConsumerProducts()
                tagManager.tagInteractionConsumerPromotionBloc(
                    type = ConsumerPromotionType.NEUTRAL_PROMOTION_PRODUCT,
                )
            }

            PromotionType.WITHOUT_PROMOTION -> {
                goTo(
                    ShopActivity.createIntent(
                        source = this,
                        shopId = PROMOTION_SHOP_ID,
                    ),
                )
                tagManager.tagInteractionConsumerPromotionBloc(
                    type = ConsumerPromotionType.WITHOUT_PROMOTION_PRODUCT,
                )
            }
        }
    }
}
