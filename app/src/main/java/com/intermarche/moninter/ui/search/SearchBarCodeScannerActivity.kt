package com.intermarche.moninter.ui.search

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.viewModels
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.Observer
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AlternativesProductActivityBinding
import com.intermarche.moninter.databinding.ScanBarcodeActivityBinding
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductDetails
import io.reactivex.rxkotlin.plusAssign
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity
import com.intermarche.moninter.ui.CornerStatus
import com.intermarche.moninter.ui.ShoppingCartToolbarViewModel
import com.intermarche.moninter.ui.ShoppingCartToolbarViewModelFactory
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.scan.ScanHistoryActivity
import com.intermarche.moninter.ui.search.scanResult.ScanEmptyFragment
import com.intermarche.moninter.ui.search.scanResult.ProductQuickViewFragment
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.shared.logic.SearchType
import com.intermarche.moninter.utils.*
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class SearchBarCodeScannerActivity : BaseBarCodeScannerActivity(R.layout.scan_barcode_activity), OnDialogInteractionListener {

    @Inject lateinit var shoppingCartToolbarViewModelFactory: ShoppingCartToolbarViewModelFactory
    private val shoppingCartToolbarViewModel by viewModels<ShoppingCartToolbarViewModel> { shoppingCartToolbarViewModelFactory }
    val bindings by bind<ScanBarcodeActivityBinding>(R.id.scan_product_layout)

    val disposables: CompositeDisposable = CompositeDisposable()
    var lastEanScanned = ""
    var lastBottomshetState: Int = -1
    var allowScanning = true

    companion object {
        const val BOTTOM_SHEET_TAG = "quck_view_scan"
        const val RESULT_PRODUCT_NOT_FOUND = 4
        const val STORE_ECOMMERCE_KEY = "store_ecommerce"
        fun createIntent(source: Context): Intent = source.intentFor<SearchBarCodeScannerActivity>()
        fun createIntent(source: Context, storeEcommerce: Boolean): Intent = source.intentFor<SearchBarCodeScannerActivity>().apply {
            this.putExtra(STORE_ECOMMERCE_KEY, storeEcommerce)
        }
    }

    override fun injectViewModel() {
        injector.appComponent().inject(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        storeEcommerce = intent.getBooleanExtra(STORE_ECOMMERCE_KEY, true)
        super.onCreate(savedInstanceState)
        initToolbar()
        displayUpAsBack(true)
        showTitle(true)
        this.lifecycle.addObserver(shoppingCartToolbarViewModel)
        bindings.setVariable(BR.shoppingCartToolbarViewModel, shoppingCartToolbarViewModel)
        if (FeatureFlippingConfig.isHistoriqueDeScanEnabled()) {
            bindings.historyScan.show()
            bindings.historyScan.setOnClickListener {
                goTo(ScanHistoryActivity.createIntent(this))
            }
        } else {
            bindings.historyScan.go()
        }
    }

    override fun onStop() {
        if (lastBottomshetState == BottomSheetBehavior.STATE_HIDDEN) {
            dismissBottomSheet()
        }
        super.onStop()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun getProductDetailsFromEan(): Observable<Triple<String, Optional<ProductDetails?>, Throwable?>> {
        return barCodeviewModel.observeBarcode()
                .retry()
                .distinctUntilChanged()
                .map {
                    if (it.displayValue == null)
                        return@map ""
                    else
                        it.displayValue
                }
                .distinctUntilChanged()
                .filter {
                    it.isNotEmpty()
                }
                .filter {
                    // We disable the scan while the bottomsheet is fully expanded
                    allowScanning
                }
                .debounce(500, TimeUnit.MILLISECONDS)
                .flatMapSingle { barCode ->
                    runOnUiThread {
                        notifyDetection()
                    }
                    tagManager.tagEvent(this, eventLabel = barCode, appellant = getString(R.string.interaction_search_scan_product))
                    lastEanScanned = barCode
                    barCodeviewModel.getProductByEan(barCode)
                            .map {
                                Triple<String, Optional<ProductDetails?>, Throwable?>(barCode, it, null)
                            }
                            .onErrorResumeNext {
                                Single.just(Triple(barCode, Optional(null), it))
                            }
                }
                .observeOn(AndroidSchedulers.mainThread())
    }

    private fun getProductDetailsFromLastEan(): Observable<Triple<String, Optional<ProductDetails?>, Throwable?>> {
        return barCodeviewModel.getProductByEan(lastEanScanned)
                .map {
                    Triple<String, Optional<ProductDetails?>, Throwable?>(lastEanScanned, it, null)
                }
                .onErrorResumeNext {
                    Single.just(Triple(lastEanScanned, Optional(null), it))
                }.toObservable()
    }

    private fun processProductDetailFromResponse(observable: Observable<Triple<String, Optional<ProductDetails?>, Throwable?>>): Disposable {
        return observable.subscribe({
            val productDetails = it.second.value
            if (productDetails != null) {
                lastEanScanned = ""
                if (FeatureFlippingConfig.isScanExtendedV2Enabled()) {
                    barCodeviewModel.storeEan(it.first)
                    showScanResult(ProductQuickViewFragment.newInstance(productDetails))
                } else {
                    goTo(ProductDetailsActivity.createIntent(this, productDetails = productDetails))
                    if (!FeatureFlippingConfig.isScanExtendedEnabled()) {
                        finish()
                    }
                }
            } else {
                val throwable = it.third
                if (throwable != null) {
                    if (throwable is BadRequestException || throwable is ServiceNotFoundException) {
                        if (FeatureFlippingConfig.isScanExtendedV2Enabled()) {
                            showScanResult(ScanEmptyFragment.newInstance(barcode = it.first))
                        } else {
                            gotoEmptyState(it.first)
                        }
                    } else {
                        displayFragmentError()
                    }
                }
            }

        }, {
            displayFragmentError()
        })
    }

    private fun displayFragmentError() {
        val fragment = ScanEmptyFragment.newInstance(barcode = "")
        showScanResult(fragment)
        updateCornersColor(CornerStatus.ORANGE)
    }

    fun dismissBottomsheetAndRetry() {
        dismissBottomSheet()
        onErrorRetry()
    }

    private fun showScanResult(bottomSheetDialogFragment: BottomSheetDialogFragment) {
        dismissBottomSheet()
        if (!isFinishing) {
            bottomSheetDialogFragment.show(supportFragmentManager, BOTTOM_SHEET_TAG)
        }
    }

    private fun dismissBottomSheet() {
        supportFragmentManager.findFragmentByTag(BOTTOM_SHEET_TAG)?.let { fragment ->
            if (fragment is BottomSheetDialogFragment) {
                fragment.dismissAllowingStateLoss()
                supportFragmentManager.beginTransaction().remove(fragment).commitNowAllowingStateLoss()
            }
        }
    }

    override val actionDetector: () -> Unit = {
        compositeDisposable += processProductDetailFromResponse(getProductDetailsFromEan())
    }

    private fun onErrorRetry() {
        allowScanning = true
        compositeDisposable += processProductDetailFromResponse(getProductDetailsFromLastEan())
        updateCornersColor(CornerStatus.GREEN)
    }

    override fun onDestroy() {
        super.onDestroy()
        compositeDisposable.clear()
    }

    private fun gotoEmptyState(barCodeText: String) {
        if (storeEcommerce) {
            goTo(ScanStoreNoEcommerceEmptyStateActivity.createIntent(this, barCodeText))
        } else {
            val dataIntent = Intent()
            dataIntent.putExtra(EXTRA_BARCODE, barCodeText)
            setResult(RESULT_PRODUCT_NOT_FOUND, dataIntent)
            finish()
        }

    }

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int, offerId: String?) {
        barCodeviewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
    }

    fun onBottomSheetStatusChanged(state: Int) {
        if (state == BottomSheetBehavior.STATE_COLLAPSED) {
            initToolbar()
            displayUpAsBack(true)
        }
        allowScanning = (state != BottomSheetBehavior.STATE_EXPANDED && state != BottomSheetBehavior.STATE_DRAGGING)
        lastBottomshetState = state
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            if (isTaskRoot) {
                goTo(HomeActivity.createIntent(this))
                finish()
            } else {
                    onBackPressed()
            }
        }
        return true
    }

    override fun onBackPressed() {
        val bottomSheet = supportFragmentManager.findFragmentByTag(BOTTOM_SHEET_TAG) as ProductQuickViewFragment?
        if (bottomSheet != null) {
            when (lastBottomshetState) {
                BottomSheetBehavior.STATE_EXPANDED -> bottomSheet.collapseBottomSheet()
                BottomSheetBehavior.STATE_HIDDEN -> super.onBackPressed()
                else -> dismissBottomSheet()
            }
        } else {
            super.onBackPressed()
        }
    }
}
