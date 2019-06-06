package com.intermarche.moninter.ui.search

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.BadRequestException
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.BarCodeViewModeSearch
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_SEARCH
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import retrofit2.http.OPTIONS
import timber.log.Timber
import javax.inject.Inject

class SearchBarCodeScannerActivity : BaseBarCodeScannerActivity() {
    @Inject override lateinit var barCodeviewModel: BarCodeViewModeSearch

    companion object {
        const val RESULT_PRODUCT_NOT_FOUND = 4
    }

    override fun injectViewModel() {
        injector.appComponent().inject(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initToolbar()
        displayUpAsBack(true)
        showTitle(true)

    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override val actionDetector: () -> Unit = {
        var intialBarCode = ""
        barCodeviewModel.observeBarcode()
                .retry()
                .map {
                    it.displayValue
                }
                .filter {
                    it != intialBarCode
                }
                .flatMapSingle { barCode ->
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
                               intialBarCode = it.first
                               val productDetails = it.second.value
                               if (productDetails != null) {
                                   goTo(ProductDetailsActivity.createIntent(this, productDetails = productDetails))
                                   finish()
                               } else {
                                   val throwable = it.third
                                   if (throwable != null) {
                                       if (throwable is BadRequestException) {
                                           gotoEmptyState(it.first)
                                       } else {
                                           displaySnackbar(throwable.toCommonErrorStringRes(), R.string.retry, duration = Snackbar.LENGTH_LONG) {
                                               intialBarCode = ""
                                           }

                                       }
                                   }
                               }

                           }, {
                               displaySnackbar(it.toCommonErrorStringRes(), duration = Snackbar.LENGTH_SHORT)
                               Timber.e(it.toString())

                           })

    }

    fun gotoEmptyState(barCodeText: String) {
        val dataIntent = Intent()
        dataIntent.putExtra(EXTRA_BARCODE, barCodeText)
        setResult(RESULT_PRODUCT_NOT_FOUND, dataIntent)
        finish()
    }

}
