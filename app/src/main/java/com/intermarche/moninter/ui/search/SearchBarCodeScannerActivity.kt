package com.intermarche.moninter.ui.search

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.snackbar.Snackbar.Callback
import com.google.android.material.snackbar.Snackbar.LENGTH_LONG
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.search.scanResult.ScanEmptyFragment
import com.intermarche.moninter.ui.search.scanResult.ScanProductDetailsFragment
import com.intermarche.moninter.ui.search.scanResult.ScanResultFragment
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import timber.log.Timber

class SearchBarCodeScannerActivity : BaseBarCodeScannerActivity(),OnDialogInteractionListener{
    val disposables: CompositeDisposable = CompositeDisposable()
    var snackbarError: Snackbar? = null
    var allowScanning = true

    companion object {
        const val BOTTOM_SHEET_TAG="quck_view_scan"
        const val RESULT_PRODUCT_NOT_FOUND = 4
        const val STORE_NO_ECOMMERCE_KEY = "store_no_ecommerce"
        fun createIntent(source:Context):Intent = source.intentFor<SearchBarCodeScannerActivity>()
        fun createIntent(source:Context,storeNoEcommerce:Boolean):Intent = source.intentFor<SearchBarCodeScannerActivity>().apply {
            this.putExtra(STORE_NO_ECOMMERCE_KEY,storeNoEcommerce)
        }
    }

    override fun injectViewModel() {
        injector.appComponent().inject(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        storeNoEcommerce = intent.getBooleanExtra(STORE_NO_ECOMMERCE_KEY,false)
        initToolbar()
        displayUpAsBack(true)
        showTitle(true)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun getProductDetailsFromBarCode(): Disposable {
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
                .flatMapSingle { barCode ->
                    runOnUiThread {
                        notifyDetection()
                    }
                    tagManager.tagEvent(this, eventLabel = barCode, appellant = getString(R.string.interaction_search_scan_product))
                    barCodeviewModel.getProductByEan(barCode)
                            .map {
                                Triple<String, Optional<ProductDetails?>, Throwable?>(barCode, it, null)
                            }
                            .onErrorResumeNext {
                                Single.just(Triple(barCode, Optional(null), it))
                            }

                }
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                               val productDetails = it.second.value
                               if (productDetails != null) {
                                   hideAndStoreHighlight()
                                   if (FeatureFlippingConfig.isScanExtendedV2Enabled()){
                                       showScanResult(ScanResultFragment.newInstance(productDetails))
                                   }else{
                                       goTo(ProductDetailsActivity.createIntent(this, productDetails = productDetails))
                                       if (!FeatureFlippingConfig.isScanExtendedEnabled()){finish()
                                   }
                               }
                               } else {
                                   val throwable = it.third
                                   if (throwable != null) {
                                       if (throwable is BadRequestException || throwable is ServiceNotFoundException) {
                                           if (FeatureFlippingConfig.isScanExtendedV2Enabled()){
                                               showScanResult(ScanEmptyFragment.newInstance(barcode = it.first))
                                           }else{
                                               gotoEmptyState(it.first)
                                           }
                                       } else {
                                           if (snackbarError == null) {
                                               snackbarError = Snackbar.make(rootView, throwable.toCommonErrorString(resources), LENGTH_LONG).apply {
                                                   addCallback(object : Callback() {
                                                       override fun onDismissed(transientBottomBar: Snackbar?, event: Int) {
                                                           super.onDismissed(transientBottomBar, event)
                                                           snackbarError = null
                                                           onErrorRetry()
                                                       }
                                                   })
                                                   setAction(R.string.retry) {
                                                       this.dismiss()
                                                   }
                                                   setActionTextColor(getColorCompat(SnackbarType.ERROR.actionColorResId))
                                                   show()
                                               }

                                           }
                                       }
                                   }
                               }

                           }, {
                               displaySnackbar(it.toCommonErrorString(resources), duration = Snackbar.LENGTH_SHORT)
                               Timber.e(it.toString())

                           })

    }

    fun showScanResult(bottomSheetDialogFragment: BottomSheetDialogFragment){
        supportFragmentManager.findFragmentByTag(BOTTOM_SHEET_TAG)?.let {fragment->
            if (fragment is BottomSheetDialogFragment){
                fragment.dismiss()
            }
        }
        if (!isFinishing){
            bottomSheetDialogFragment.show(supportFragmentManager, BOTTOM_SHEET_TAG)
        }
    }


    override val actionDetector: () -> Unit = {
        compositeDisposable += getProductDetailsFromBarCode()
    }

    fun onErrorRetry() {
        compositeDisposable.clear()
        compositeDisposable += getProductDetailsFromBarCode()
    }

    override fun onDestroy() {
        super.onDestroy()
        compositeDisposable.clear()
    }

    private fun gotoEmptyState(barCodeText: String) {
        if (storeNoEcommerce){
            goTo(ScanStoreNoEcommerceEmptyStateActivity.createIntent(this, barCodeText))
        }else{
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
    }
}
