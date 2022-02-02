package com.intermarche.moninter.ui.prospectus.view

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.databinding.FlutterProspectusActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.ProspectusProduct
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_PROSPECTUS
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel
import com.intermarche.moninter.ui.prospectus.ProspectusViewModelFactory
import com.intermarche.moninter.ui.search.SearchBarCodeScannerActivity
import com.intermarche.moninter.ui.search.scanResult.ProductQuickViewFragment
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.shared.views.benefit.toFlutter
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.FiltersFragment
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.flutter.embedding.android.FlutterFragment
import io.flutter.embedding.engine.FlutterEngineCache
import io.flutter.plugin.common.MethodChannel
import javax.inject.Inject

class FlutterProspectusActivity :
    BaseShoppingCartToolbarActivity(R.layout.flutter_prospectus_activity),
    OnDialogInteractionListener,
    ChooseBetweenShoppingListsDialogFragmentCallback {

    // ================================================
    // Fields
    // ================================================
    override val bindings by bind<FlutterProspectusActivityBinding>(R.id.flutter_prospectus_activty)

    @Inject
    lateinit var viewModelFactory: ProspectusViewModelFactory
    private lateinit var viewModel: ProspectusViewModel
    private lateinit var homeProspectus: HomeProspectus
    private lateinit var prospectusChannel: MethodChannel
    private lateinit var cartChannel: MethodChannel
    private lateinit var userSessionChannel: MethodChannel
    private lateinit var configChannel: MethodChannel

    // ================================================
    // Lifecycle
    // ================================================

    @SuppressLint("CheckResult")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val prospectusId = intent.getIntExtra(PROSPECTUS_ID_EXTRA, -1)
        val prospectusName = intent.getStringExtra(PROSPECTUS_NAME_EXTRA) ?: return finish()
        homeProspectus = intent.getParcelableExtra(HOME_PROSPECTUS_EXTRA) ?: return finish()
        tagContext.updatePageProspectusName(homeProspectus.name)
        viewModel = getViewModel { viewModelFactory.supply(prospectusName, prospectusId) }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        bindings.model = viewModel
        viewModel.onProspectus.observe(this, { prospectus ->
            val flutterFragment = supportFragmentManager
                .findFragmentByTag(TAG_FLUTTER_FRAGMENT) as FlutterFragment?
            if (flutterFragment == null) {
                FlutterFragment.withCachedEngine(MonInterApplication.PROSPECTUS_ENGINE)
                    .build<FlutterFragment>().apply {
                        supportFragmentManager
                            .beginTransaction()
                            .replace(
                                R.id.flutter_fragment_container_view,
                                this,
                                TAG_FLUTTER_FRAGMENT
                            )
                            .commit()
                    }
            }

            prospectus?.let {
                val gson = Gson()
                val products = mutableListOf<ProspectusProduct>()
                it.prospectusProducts?.products?.forEach { product ->
                    val advantage = product.advantage
                    products.add(
                        product.copy(
                            advantage = null,
                            benefitUi = advantage?.toFlutter(
                                AndroidResources(this),
                                countryLocale,
                                currency
                            )
                        )
                    )
                }
                val prospectusJsonElement = gson.toJsonTree(
                    it.copy(
                        prospectusProducts = it.prospectusProducts?.copy(products = products)
                    )
                )
                prospectusJsonElement.asJsonObject.addProperty("title", viewModel.title)
                prospectusChannel.invokeMethod(SET_DATA_METHOD, gson.toJson(prospectusJsonElement))
            }
        })
        viewModel.onCartChanged.observe(
            this,
            Observer { listJson ->
                cartChannel.invokeMethod(CART_CHANGED_METHOD, listJson)
            }
        )

        viewModel.alertUserToConnect.observe(
            this,
            Observer {
                if (it == true) {
                    displaySnackbar(string.alert_to_connect_add_to_cart)
                }
            }
        )

        viewModel.prospectusProductsListUpdate.observe(this, {
            val products = mutableListOf<ProspectusProduct>()
            val gson = Gson()
            it.products.forEach { product ->
                val advantage = product.advantage
                products.add(
                    product.copy(
                        advantage = null,
                        benefitUi = advantage?.toFlutter(
                            AndroidResources(this),
                            countryLocale,
                            currency
                        )
                    )
                )
            }
            val prospectusJsonElement = gson.toJson(it.copy(products.toList()))
            prospectusChannel.invokeMethod(UP_DATE_LIST, prospectusJsonElement)
        })

        configureFlutterEngine()
    }

    override fun onResume() {
        super.onResume()
        dismissBottomSheet()
    }

    override fun onSupportNavigateUp() = handleBack().let { true }

    private fun configureFlutterEngine() {
        val flutterEngine =
            FlutterEngineCache.getInstance().get(MonInterApplication.PROSPECTUS_ENGINE)
        flutterEngine?.let {
            prospectusChannel =
                MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL_PROSPECTUS)
            cartChannel = MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL_CART)
            userSessionChannel =
                MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL_USER_SESSION)
            configChannel =
                MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL_CONFIG)

            prospectusChannel.invokeMethod(RESET_DATA_METHOD, "")
            prospectusChannel.setMethodCallHandler { call, result ->
                when (call.method) {
                    CLICK_PRODUCT_METHOD -> {
                        call.argument<Int>(ARGUMENT_ID)?.let {
                            viewModel.getProductById(it.toLong())?.let {
                                goTo(
                                    ProductDetailsActivity.createIntent(
                                        this,
                                        product = it,
                                        from = FROM_PROSPECTUS
                                    )
                                )
                            }
                        }
                    }
                    CLICK_ZOOM_METHOD -> {
                        call.argument<Long>(ARGUMENT_ZOOMID)?.let {
                            showQuickView(it)
                        }
                    }
                    ADD_TO_SHOPPING_LIST -> {
                        call.argument<String>(ARGUMENT_EAN13)?.let {
                            viewModel.getProductByEan(it)?.let {
                                ChooseBetweenShoppingListsDialogFragment.newInstance(
                                    product = it,
                                    fragmentManager = supportFragmentManager
                                )
                            }
                        }
                    }
                    CLOSE_METHOD -> {
                        onBackPressed()
                    }
                    CLICK_FILTER_METHOD -> {
                        FiltersFragment.show(
                            viewModel.getFiltersViewModelFactory(),
                            supportFragmentManager
                        )
                    }
                }
            }
            userSessionChannel.setMethodCallHandler { call, result ->
                when (call.method) {
                    IS_USER_SIGN_IN_METHOD -> result.success(viewModel.isUserSignIn())
                }
            }
            cartChannel.setMethodCallHandler { call, result ->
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
                                    }
                                )
                            } else {
                                QuantityPickerDialog.show(
                                    this,
                                    product,
                                    lastQuantity,
                                    offerId = null,
                                    stoFormat = null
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
                            "mention_prospectus_product" to getString(R.string.mention_prospectus_product),
                        )
                    )
                }
            }
        }
    }

    companion object {

        fun createIntent(
            source: Activity,
            title: String,
            id: Int,
            homeProspectus: HomeProspectus
        ): Intent {
            return source.intentFor<FlutterProspectusActivity>().apply {
                putExtra(PROSPECTUS_NAME_EXTRA, title)
                putExtra(PROSPECTUS_ID_EXTRA, id)
                putExtra(HOME_PROSPECTUS_EXTRA, homeProspectus)
            }
        }

        const val CHANNEL_PROSPECTUS = "com.intermarche.fluttermodule/prospectus"
        const val CHANNEL_CART = "com.intermarche.fluttermodule/cart"
        const val CHANNEL_USER_SESSION = "com.intermarche.fluttermodule/userSession"
        const val CHANNEL_CONFIG = "com.intermarche.fluttermodule/config"
        const val SET_DATA_METHOD = "setData"
        const val UP_DATE_LIST = "updateList"
        const val RESET_DATA_METHOD = "resetData"
        const val CLICK_PRODUCT_METHOD = "clickProduct"
        const val CLICK_ZOOM_METHOD = "clickZoom"
        const val CLICK_FILTER_METHOD = "clickFilter"
        const val ADD_TO_SHOPPING_LIST = "addToShoppingList"
        const val IS_USER_SIGN_IN_METHOD = "isUserSignIn"
        const val ADD_TO_CART_METHOD = "addToCart"
        const val CART_CHANGED_METHOD = "onCartChanged"
        const val CLOSE_METHOD = "close"
        const val GET_WORDINGS_METHOD = "getWordings"
        const val PROSPECTUS_NAME_EXTRA = "PROSPECTUS_NAME"
        const val PROSPECTUS_ID_EXTRA = "PROSPECTUS_ID"
        const val HOME_PROSPECTUS_EXTRA = "HOME_PROSPECTUS_EXTRA"
        const val TAG_FLUTTER_FRAGMENT = "tag_flutter_fragment"

        const val ARGUMENT_ID = "id"
        const val ARGUMENT_ZOOMID = "zoomId"
        const val ARGUMENT_EAN13 = "ean13"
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
                SearchBarCodeScannerActivity.BOTTOM_SHEET_TAG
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
        offerId: String?
    ) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }
}
