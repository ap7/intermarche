package com.intermarche.moninter.ui.prospectus.view

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.ProspectusProduct
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.BaseFlutterActivity
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel
import com.intermarche.moninter.ui.prospectus.ProspectusViewModelFactory
import com.intermarche.moninter.ui.search.SearchBarCodeScannerActivity
import com.intermarche.moninter.ui.search.scanResult.ScanEmptyFragment
import com.intermarche.moninter.ui.search.scanResult.ScanResultFragment
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.shared.views.benefit.toFlutter
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject


class FlutterProspectusActivity : BaseFlutterActivity(), OnDialogInteractionListener {


    //================================================
    // Fields
    //================================================
    @Inject lateinit var viewModelFactory: ProspectusViewModelFactory
    private lateinit var viewModel: ProspectusViewModel
    private lateinit var homeProspectus: HomeProspectus
    private lateinit var prospectusChannel: MethodChannel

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
    }

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        prospectusChannel = MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL_PROSPECTUS)
        prospectusChannel.invokeMethod(REST_DATA_METHOD, "")
        prospectusChannel.setMethodCallHandler { call, result ->
            if (call.method == CLICK_PRODUCT_METHOD) {
                call.argument<String>("ean13")?.let {
                    if (it.isNotBlank()) {
                        Timber.e("product Id $it")
                        showQuickView(it)
                    }
                }

            }
            if (call.method == CLOSE_METHOD) {
                onBackPressed()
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
        const val SET_DATA_METHOD = "setData"
        const val REST_DATA_METHOD = "resetData"
        const val CLICK_PRODUCT_METHOD = "clickProduct"
        const val CLOSE_METHOD = "close"
        const val PROSPECTUS_NAME_EXTRA = "PROSPECTUS_NAME"
        const val PROSPECTUS_ID_EXTRA = "PROSPECTUS_ID"
        const val HOME_PROSPECTUS_EXTRA = "HOME_PROSPECTUS_EXTRA"


    }

    @SuppressLint("CheckResult")
    private fun showQuickView(productId: String) {
        viewModel.getProductByEan(productId)
                .observeOn(ItmSchedulers.mainThread())
                .onErrorReturn {
                    Timber.e(it)
                    Optional(null)
                }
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

}

