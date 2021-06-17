package com.intermarche.moninter.ui.prospectus.view

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.intermarche.moninter.analytics.TagManager.ADD_TO_CART_FROM
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.AddToCartRules
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.ProspectusProduct
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.BaseFlutterActivity
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_PROSPECTUS
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel
import com.intermarche.moninter.ui.prospectus.ProspectusViewModelFactory
import com.intermarche.moninter.ui.search.SearchBarCodeScannerActivity
import com.intermarche.moninter.ui.search.scanResult.ScanEmptyFragment
import com.intermarche.moninter.ui.search.scanResult.ScanResultFragment
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.shared.views.benefit.toFlutter
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject


class FlutterProspectusActivity : BaseFlutterActivity(), OnDialogInteractionListener, ChooseBetweenShoppingListsDialogFragmentCallback {


    //================================================
    // Fields
    //================================================
    @Inject lateinit var viewModelFactory: ProspectusViewModelFactory
    private lateinit var viewModel: ProspectusViewModel
    private lateinit var homeProspectus: HomeProspectus
    private lateinit var prospectusChannel: MethodChannel
    private lateinit var cartChannel: MethodChannel
    private lateinit var userSessionChannel: MethodChannel

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val prospectusId = intent.getIntExtra(PROSPECTUS_ID_EXTRA, -1)
        val prospectusName = intent.getStringExtra(PROSPECTUS_NAME_EXTRA)
        homeProspectus = intent.getParcelableExtra(HOME_PROSPECTUS_EXTRA)
        tagContext.updatePageProspectusName(homeProspectus.name)
        viewModel = getViewModel { viewModelFactory.supply(prospectusName, prospectusId) }
        viewModel.onProspectus.observe(this, Observer { prospectus ->
            prospectus?.let {
                val gson = Gson()
                val products = mutableListOf<ProspectusProduct>()
                it.prospectusProducts?.products?.forEach { product ->
                    val advantage = product.advantage
                    products.add(product.copy(advantage = null, benefitUi = advantage?.toFlutter(AndroidResources(this), Locale.getDefault(), currency)))
                }
                val prospectusJsonElement = gson.toJsonTree(it.copy(prospectusProducts = it.prospectusProducts?.copy(products = products)))
                prospectusJsonElement.asJsonObject.addProperty("title", viewModel.title)
                prospectusChannel.invokeMethod(SET_DATA_METHOD, gson.toJson(prospectusJsonElement))
            }
        })
        viewModel.onCartChanged.observe(this, Observer { listJson ->
            cartChannel.invokeMethod(CART_CHANGED_METHOD, listJson)
        })
    }

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        prospectusChannel = MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL_PROSPECTUS)
        cartChannel = MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL_CART)
        userSessionChannel = MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL_USER_SESSION)
        prospectusChannel.invokeMethod(REST_DATA_METHOD, "")
        prospectusChannel.setMethodCallHandler { call, result ->
            when (call.method) {
                CLICK_PRODUCT_METHOD -> {
                    call.argument<Int>("id")?.let {
                        viewModel.getProductById(it.toLong())?.let {
                            goTo(ProductDetailsActivity.createIntent(this, product = it, from = FROM_PROSPECTUS))
                        }
                    }
                }
                CLICK_ZOOM_METHOD -> {
                    (call.arguments as? String)?.let {
                        showQuickView(it)
                    }
                }
                ADD_TO_SHOPPING_LIST -> {
                    call.argument<String>("ean13")?.let {
                        viewModel.getProductByEan(it)?.let {
                            ChooseBetweenShoppingListsDialogFragment.newInstance(product = it, fragmentManager = supportFragmentManager)
                        }
                    }
                }
                CLOSE_METHOD -> {
                    onBackPressed()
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
                            addToShoppingCart(product, tagManager = tagManager, action = { quantity ->
                                viewModel.updateItemQuantity(product, quantity)
                            })
                        } else {
                            QuantityPickerDialog.show(this, product, lastQuantity, offerId = null, stoFormat = null)
                        }
                    }

                }
            }
        }


    }


    companion object {

        fun createIntent(source: Activity, title: String, id: Int, homeProspectus: HomeProspectus): Intent {
            return CachedEngineIntentBuilder(FlutterProspectusActivity::class.java, MonInterApplication.PROSPECTUS_ENGINE)
                    .build(source).apply {
                        putExtra(PROSPECTUS_NAME_EXTRA, title)
                        putExtra(PROSPECTUS_ID_EXTRA, id)
                        putExtra(HOME_PROSPECTUS_EXTRA, homeProspectus)
                    }
        }

        const val CHANNEL_PROSPECTUS = "com.intermarche.fluttermodule/prospectus"
        const val CHANNEL_CART = "com.intermarche.fluttermodule/cart"
        const val CHANNEL_USER_SESSION = "com.intermarche.fluttermodule/userSession"
        const val SET_DATA_METHOD = "setData"
        const val REST_DATA_METHOD = "resetData"
        const val CLICK_PRODUCT_METHOD = "clickProduct"
        const val CLICK_ZOOM_METHOD = "clickZoom"
        const val ADD_TO_SHOPPING_LIST = "addToShoppingList"
        const val IS_USER_SIGN_IN_METHOD = "isUserSignIn"
        const val ADD_TO_CART_METHOD = "addToCart"
        const val CART_CHANGED_METHOD = "onCartChanged"
        const val CLOSE_METHOD = "close"
        const val PROSPECTUS_NAME_EXTRA = "PROSPECTUS_NAME"
        const val PROSPECTUS_ID_EXTRA = "PROSPECTUS_ID"
        const val HOME_PROSPECTUS_EXTRA = "HOME_PROSPECTUS_EXTRA"


    }

    @SuppressLint("CheckResult")
    private fun showQuickView(productId: String) {
        viewModel.getProductDetailsByEan(productId)
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               val productDetails = it.value
                               if (productDetails != null) {
                                   showScanResult(ScanResultFragment.newInstance(productDetails))
                               } else {
                                   showScanResult(ScanEmptyFragment.newInstance(productId))
                               }
                           }, {

                           })

    }


    private fun showScanResult(bottomSheetDialogFragment: BottomSheetDialogFragment) {
        dismissBottomSheet()
        if (!isFinishing) {
            bottomSheetDialogFragment.show(supportFragmentManager, SearchBarCodeScannerActivity.BOTTOM_SHEET_TAG)
        }
    }

    private fun dismissBottomSheet() {
        supportFragmentManager.findFragmentByTag(SearchBarCodeScannerActivity.BOTTOM_SHEET_TAG)?.let { fragment ->
            if (fragment is BottomSheetDialogFragment) {
                fragment.dismiss()
            }
        }
    }

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int, offerId: String?) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }

}

