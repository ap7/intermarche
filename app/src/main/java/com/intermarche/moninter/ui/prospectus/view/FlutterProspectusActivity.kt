package com.intermarche.moninter.ui.prospectus.view

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.databinding.FlutterProspectusActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.prospectus.ProspectusProduct
import com.intermarche.moninter.flutter.FlutterConfig.ADD_TO_CART_METHOD
import com.intermarche.moninter.flutter.FlutterConfig.ADD_TO_SHOPPING_LIST
import com.intermarche.moninter.flutter.FlutterConfig.ARGUMENT_EAN13
import com.intermarche.moninter.flutter.FlutterConfig.ARGUMENT_ID
import com.intermarche.moninter.flutter.FlutterConfig.ARGUMENT_ZOOMID
import com.intermarche.moninter.flutter.FlutterConfig.CART_CHANGED_METHOD
import com.intermarche.moninter.flutter.FlutterConfig.CHANNEL_ANALYTICS
import com.intermarche.moninter.flutter.FlutterConfig.CHANNEL_CART
import com.intermarche.moninter.flutter.FlutterConfig.CHANNEL_CONFIG
import com.intermarche.moninter.flutter.FlutterConfig.CHANNEL_PROSPECTUS
import com.intermarche.moninter.flutter.FlutterConfig.CHANNEL_USER_SESSION
import com.intermarche.moninter.flutter.FlutterConfig.CLICK_FILTER_METHOD
import com.intermarche.moninter.flutter.FlutterConfig.CLICK_PRODUCT_METHOD
import com.intermarche.moninter.flutter.FlutterConfig.CLICK_ZOOM_METHOD
import com.intermarche.moninter.flutter.FlutterConfig.CLOSE_METHOD
import com.intermarche.moninter.flutter.FlutterConfig.GET_WORDINGS_METHOD
import com.intermarche.moninter.flutter.FlutterConfig.IS_USER_SIGN_IN_METHOD
import com.intermarche.moninter.flutter.FlutterConfig.RESET_DATA_METHOD
import com.intermarche.moninter.flutter.FlutterConfig.SCREEN_NAME_ARG
import com.intermarche.moninter.flutter.FlutterConfig.SET_DATA_METHOD
import com.intermarche.moninter.flutter.FlutterConfig.TAG_SCREEN_METHOD
import com.intermarche.moninter.flutter.FlutterConfig.UP_DATE_LIST
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_PROSPECTUS
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel
import com.intermarche.moninter.ui.prospectus.ProspectusViewModelFactory
import com.intermarche.moninter.ui.search.SearchBarCodeScannerActivity
import com.intermarche.moninter.ui.search.scanResult.ProductQuickViewFragment
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.shared.views.benefit.toFlutter
import com.intermarche.moninter.ui.shared.views.benefit.toFlutterLegacy
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.showFilterFragment
import com.intermarche.moninter.utils.cacheFlutterEngine
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.getFlutterEngine
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.flutter.embedding.android.FlutterFragment
import io.flutter.embedding.engine.FlutterEngineCache
import io.flutter.plugin.common.MethodChannel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

class FlutterProspectusActivity :
    BaseShoppingCartToolbarActivity(R.layout.flutter_prospectus_activity),
    OnDialogInteractionListener,
    ChooseBetweenShoppingListsDialogFragmentCallback {

    // ================================================
    // Fields
    // ================================================
    val bindings by bind<FlutterProspectusActivityBinding>(R.id.flutter_prospectus_activty)

    @Inject
    lateinit var viewModelFactory: ProspectusViewModelFactory
    private lateinit var viewModel: ProspectusViewModel
    private lateinit var prospectusChannel: MethodChannel
    private lateinit var cartChannel: MethodChannel
    private lateinit var userSessionChannel: MethodChannel
    private lateinit var configChannel: MethodChannel
    private lateinit var analyticsChannel: MethodChannel
    // ================================================
    // Lifecycle
    // ================================================

    @SuppressLint("CheckResult")
    @Suppress("LongMethod")
    override fun onCreate(savedInstanceState: Bundle?) {
        if (!FlutterEngineCache.getInstance().contains(MonInterApplication.PROSPECTUS_ENGINE)) {
            cacheFlutterEngine(MonInterApplication.PROSPECTUS_ENGINE)
        }
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        shoppingCartToolbarViewModel.setUpSearchToolbar(isEnabled = false)
        val prospectusId: Long = intent.getLongExtra(PROSPECTUS_ID_EXTRA, -1L)
            .takeIf { it != 1L } ?: return finish()
        val prospectusName = intent.getStringExtra(PROSPECTUS_NAME_EXTRA) ?: ""
        tagContext.updatePageProspectusName(prospectusName)
        viewModel =
            getViewModel {
                viewModelFactory.supply(
                    prospectusTitle = prospectusName,
                    prospectusId = prospectusId,
                )
            }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        bindings.model = viewModel
        viewModel.onProspectus.observe(this) { prospectus ->
            val flutterFragment = supportFragmentManager
                .findFragmentByTag(TAG_FLUTTER_FRAGMENT) as? FlutterFragment
            if (flutterFragment == null) {
                FlutterFragment.withCachedEngine(MonInterApplication.PROSPECTUS_ENGINE)
                    .build<FlutterFragment>().apply {
                        supportFragmentManager
                            .beginTransaction()
                            .replace(
                                R.id.flutter_fragment_container_view,
                                this,
                                TAG_FLUTTER_FRAGMENT,
                            )
                            .commit()
                    }
            }

            prospectus?.let {
                lifecycleScope.launch {
                    val jsonProspectus = withContext(Dispatchers.IO) {
                        val gson = Gson()
                        val products = mutableListOf<ProspectusProduct>()
                        it.prospectusProducts?.products?.forEach { product ->
                            val advantage = product.advantage
                            products.add(
                                product.copy(
                                    advantage = null,
                                    benefitUiLegacy =
                                    if (!CellProductRenderChooser.isProductCellRedesignEnabled) {
                                        advantage?.toFlutterLegacy(
                                            AndroidResources(this@FlutterProspectusActivity),
                                            countryLocale,
                                            currency,
                                        )
                                    } else {
                                        null
                                    },
                                    benefitUi = if (CellProductRenderChooser.isProductCellRedesignEnabled) {
                                        advantage?.toFlutter()
                                    } else {
                                        null
                                    },
                                ),
                            )
                        }
                        val prospectusJsonElement = gson.toJsonTree(
                            it.copy(
                                prospectusProducts = it.prospectusProducts?.copy(
                                    products = products,
                                ),
                            ),
                        )
                        prospectusJsonElement.asJsonObject.addProperty("title", prospectusName)

                        return@withContext gson.toJson(prospectusJsonElement)
                    }
                    prospectusChannel.invokeMethod(
                        SET_DATA_METHOD,
                        jsonProspectus,
                    )
                }
            }
        }
        viewModel.onCartChanged.observe(
            this,
            Observer { listJson ->
                cartChannel.invokeMethod(CART_CHANGED_METHOD, listJson)
            },
        )

        viewModel.prospectusProductsListUpdate.observe(this) {
            lifecycleScope.launch {
                val prospectusJsonElement = withContext(Dispatchers.IO) {
                    val products = mutableListOf<ProspectusProduct>()
                    val gson = Gson()
                    it.products.forEach { product ->
                        val advantage = product.advantage
                        products.add(
                            product.copy(
                                advantage = null,
                                benefitUiLegacy = if (!CellProductRenderChooser.isProductCellRedesignEnabled) {
                                    advantage?.toFlutterLegacy(
                                        AndroidResources(this@FlutterProspectusActivity),
                                        countryLocale,
                                        currency,
                                    )
                                } else {
                                    null
                                },
                                benefitUi = if (CellProductRenderChooser.isProductCellRedesignEnabled) {
                                    advantage?.toFlutter()
                                } else {
                                    null
                                },
                            ),
                        )
                    }
                    gson.toJson(it.copy(products.toList()))
                }

                prospectusChannel.invokeMethod(UP_DATE_LIST, prospectusJsonElement)
            }
        }

        configureFlutterEngine()
    }

    override fun onResume() {
        super.onResume()
        dismissBottomSheet()
    }

    override fun onSupportNavigateUp() = handleBack().let { true }

    @Suppress("CyclomaticComplexMethod", "LongMethod")
    private fun configureFlutterEngine() {
        getFlutterEngine()?.let { flutterEngine ->
            analyticsChannel =
                MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL_ANALYTICS)
            prospectusChannel =
                MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL_PROSPECTUS)
            cartChannel = MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL_CART)
            userSessionChannel =
                MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL_USER_SESSION)
            configChannel =
                MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL_CONFIG)

            prospectusChannel.invokeMethod(RESET_DATA_METHOD, "")
            analyticsChannel.setMethodCallHandler { call, _ ->
                when (call.method) {
                    TAG_SCREEN_METHOD -> {
                        call.argument<String>(SCREEN_NAME_ARG)?.let { screenName ->
                            tagManager.tagProspectusScreenMode(screenName)
                        }
                    }
                }
            }
            prospectusChannel.setMethodCallHandler { call, _ ->
                when (call.method) {
                    CLICK_PRODUCT_METHOD -> {
                        call.argument<Number>(ARGUMENT_ID)?.let {
                            viewModel.getProductById(it.toLong())?.let {
                                goTo(
                                    ProductDetailsActivity.createIntent(
                                        this,
                                        product = it,
                                        from = FROM_PROSPECTUS,
                                    ),
                                )
                            }
                        }
                    }
                    CLICK_ZOOM_METHOD -> {
                        call.argument<Number>(ARGUMENT_ZOOMID)?.let {
                            tagManager.tagProspectusZoom()
                            showQuickView(it.toLong())
                        }
                    }
                    ADD_TO_SHOPPING_LIST -> {
                        call.argument<String>(ARGUMENT_EAN13)?.let {
                            viewModel.getProductByEan(it)?.let {
                                addToShoppingCartList(it)
                            }
                        }
                    }
                    CLOSE_METHOD -> {
                        onBackPressed()
                    }
                    CLICK_FILTER_METHOD -> {
                        showFilterFragment(
                            filterUseCase = viewModel.prospectusProductsUseCase,
                            fragmentManager = supportFragmentManager,
                            mode = Mode.Prospectus,
                        )
                    }
                }
            }
            userSessionChannel.setMethodCallHandler { call, result ->
                when (call.method) {
                    IS_USER_SIGN_IN_METHOD -> result.success(viewModel.isUserSignIn())
                }
            }
            cartChannel.setMethodCallHandler { call, _ ->
                if (call.method == ADD_TO_CART_METHOD) {
                    call.argument<String>("itemId")?.let {
                        val lastQuantity = call.argument<Int>("lastQuantity") ?: 0
                        viewModel.getProductByItemId(it)?.let { product ->
                            if (lastQuantity == 0) {
                                addToShoppingCart(
                                    product,
                                    tagManager = tagManager,
                                    action = { quantity ->
                                        viewModel.updateItemQuantity(product, quantity)
                                    },
                                )
                            } else {
                                QuantityPickerDialog.show(
                                    this,
                                    product,
                                    lastQuantity,
                                    offerId = null,
                                )
                            }
                        }
                    }
                }
            }
            configChannel.setMethodCallHandler { call, result ->
                when (call.method) {
                    GET_WORDINGS_METHOD -> result.success(
                        mapOf(
                            "prospectus_product" to getString(R.string.prospectus_product),
                            "prospectus_products" to getString(R.string.prospectus_products),
                            "prospectus_filter" to getString(R.string.prospectus_filter),
                            "mention_prospectus_product" to getString(
                                R.string.mention_prospectus_product,
                            ),
                        ),
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        FlutterEngineCache.getInstance().remove(MonInterApplication.PROSPECTUS_ENGINE)
        super.onDestroy()
    }

    companion object {
        const val PROSPECTUS_NAME_EXTRA = "PROSPECTUS_NAME"
        const val PROSPECTUS_ID_EXTRA = "PROSPECTUS_ID"

        fun createIntent(
            source: Activity,
            title: String,
            id: Long,
        ): Intent {
            return source.intentFor<FlutterProspectusActivity>().apply {
                putExtra(PROSPECTUS_NAME_EXTRA, title)
                putExtra(PROSPECTUS_ID_EXTRA, id)
            }
        }

        const val TAG_FLUTTER_FRAGMENT = "tag_flutter_fragment"
    }

    @SuppressLint("CheckResult")
    private fun showQuickView(zoomId: Long) {
        val productDetails = viewModel.getProductByZoomId(zoomId)
        if (productDetails != null) {
            showQuickViewFragment(ProductQuickViewFragment.newInstance(productDetails, false))
        }
    }

    private fun showQuickViewFragment(bottomSheetDialogFragment: BottomSheetDialogFragment) {
        dismissBottomSheet()
        if (!isFinishing) {
            bottomSheetDialogFragment.show(
                supportFragmentManager,
                SearchBarCodeScannerActivity.BOTTOM_SHEET_TAG,
            )
        }
    }

    private fun dismissBottomSheet() {
        supportFragmentManager.findFragmentByTag(SearchBarCodeScannerActivity.BOTTOM_SHEET_TAG)
            ?.let { fragment ->
                if (fragment is BottomSheetDialogFragment) {
                    fragment.dismiss()
                }
            }
    }

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        auctionId: String?,
    ) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }
}
