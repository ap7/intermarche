package com.intermarche.moninter.ui.search

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.annotation.Keep
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ScanBarcodeActivityBinding
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity
import com.intermarche.moninter.ui.CornerStatus
import com.intermarche.moninter.ui.ShoppingCartToolbarViewModel
import com.intermarche.moninter.ui.ShoppingCartToolbarViewModelFactory
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.scan.ScanHistoryActivity
import com.intermarche.moninter.ui.search.scanResult.ProductQuickViewFragment
import com.intermarche.moninter.ui.search.scanResult.ScanEmptyFragment
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.android.vibratePhone
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.plusAssign
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.coroutines.launch

class SearchBarCodeScannerActivity :
    BaseBarCodeScannerActivity(R.layout.scan_barcode_activity),
    OnDialogInteractionListener {

    @Inject
    lateinit var shoppingCartToolbarViewModelFactory: ShoppingCartToolbarViewModelFactory
    private val shoppingCartToolbarViewModel by viewModels<ShoppingCartToolbarViewModel> {
        shoppingCartToolbarViewModelFactory
    }
    val bindings by bind<ScanBarcodeActivityBinding>(R.id.scan_product_layout)

    val disposables: CompositeDisposable = CompositeDisposable()
    var lastEanScanned = ""
    var lastBottomshetState: Int = -1
    var allowScanning = true
    val toneGenerator by lazy { ToneGenerator(AudioManager.STREAM_ALARM, 100) }

    companion object {
        const val BOTTOM_SHEET_TAG = "quck_view_scan"
        const val RESULT_PRODUCT_NOT_FOUND = 4
        const val STORE_ECOMMERCE_KEY = "store_ecommerce"
        fun createIntent(source: Context): Intent = source.intentFor<SearchBarCodeScannerActivity>()
        fun createIntent(source: Context, storeEcommerce: Boolean): Intent =
            source.intentFor<SearchBarCodeScannerActivity>().apply {
                this.putExtra(STORE_ECOMMERCE_KEY, storeEcommerce)
            }

        const val TONE_DURATION = 150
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
        bindings.historyScan.show()
        bindings.historyScan.setOnClickListener {
            goTo(ScanHistoryActivity.createIntent(this))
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

    private fun getProductDetailsFromEan():
        Observable<Triple<String, Optional<ProductDetails?>, Throwable?>> {
        return barCodeviewModel.observeBarcode()
            .retry()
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
                tagManager.tagEvent(
                    appellant = getString(R.string.interaction_search_scan_product),
                    eventLabel = barCode
                )
                lastEanScanned = barCode
                barCodeviewModel.getProductByEan(barCode)
                    .map {
                        Triple<String, Optional<ProductDetails?>, Throwable?>(barCode, it, null)
                    }
                    .onErrorResumeNext {
                        Single.just(Triple(barCode, Optional(null), it))
                    }
            }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
    }

    override fun notifyDetection() {
        super.notifyDetection()
        requestABeep()
    }

    // Phone reaction to a barcode detection : beep + vibration OR vibration OR nothing
    private fun requestABeep() {
        (getSystemService(Context.AUDIO_SERVICE) as? AudioManager)?.let { audioManager ->
            AudioManager.RINGER_MODE_NORMAL
            when (audioManager.ringerMode) {
                AudioManager.RINGER_MODE_NORMAL -> {
                    vibratePhone()
                    toneGenerator.startTone(ToneGenerator.TONE_CDMA_PIP, TONE_DURATION)
                }
                AudioManager.RINGER_MODE_VIBRATE -> {
                    vibratePhone()
                }
                else -> {
                    // RINGER_MODE_SILENT
                    // Do Nothing
                }
            }
        }
    }

    private fun getProductDetailsFromLastEan():
        Observable<Triple<String, Optional<ProductDetails?>, Throwable?>> {
        return barCodeviewModel.getProductByEan(lastEanScanned)
            .map {
                Triple<String, Optional<ProductDetails?>, Throwable?>(lastEanScanned, it, null)
            }
            .onErrorResumeNext {
                Single.just(Triple(lastEanScanned, Optional(null), it))
            }.toObservable()
    }

    private fun processProductDetailFromResponse(
        observable: Observable<Triple<String, Optional<ProductDetails?>, Throwable?>>
    ): Disposable {
        return observable.subscribe({
            val productDetails = it.second.value
            if (productDetails != null) {
                lastEanScanned = ""
                lifecycleScope.launch {
                    barCodeviewModel.storeEan(it.first)
                }
                showScanResult(ProductQuickViewFragment.newInstance(productDetails, true))
            } else {
                val throwable = it.third
                if (throwable != null) {
                    if (throwable is BadRequestException || throwable is ServiceNotFoundException) {
                        showScanResult(ScanEmptyFragment.newInstance(barcode = it.first))
                    } else {
                        displayFragmentError()
                    }
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        ScanFailedException(throwable),
                        "${this::class.simpleName} onNext Scan"
                    )
                }
            }
        }, {
            displayFragmentError()
            CrashlyticsExceptionReporter.reportNotFatalException(
                ScanFailedException(it),
                "${this::class.simpleName} onError Scan"
            )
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
                supportFragmentManager.beginTransaction().remove(fragment)
                    .commitNowAllowingStateLoss()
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

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        auctionId: String?
    ) {
        barCodeviewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
    }

    fun onBottomSheetStatusChanged(state: Int) {
        if (state == BottomSheetBehavior.STATE_COLLAPSED) {
            initToolbar()
            displayUpAsBack(true)
        }
        allowScanning = state != BottomSheetBehavior.STATE_EXPANDED &&
            state != BottomSheetBehavior.STATE_DRAGGING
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
        val bottomSheet =
            supportFragmentManager.findFragmentByTag(BOTTOM_SHEET_TAG) as? ProductQuickViewFragment?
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

@Keep
class ScanFailedException(val throwable: Throwable) : Exception(throwable)
