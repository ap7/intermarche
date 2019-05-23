package com.intermarche.moninter.ui.search

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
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
import timber.log.Timber
import javax.inject.Inject

class SearchBarCodeScannerActivity : BaseBarCodeScannerActivity() {
    @Inject override lateinit var barCodeviewModel: BarCodeViewModeSearch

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
        barCodeviewModel.observeBarcode()
                .retry()
                .map {
                    it.displayValue
                }
                .distinct()
                .flatMapSingle {
                    barCodeviewModel.getProductByEan(it)
                            .onErrorResumeNext {
                                displaySnackbar(it.toCommonErrorStringRes(specificMessageRes = R.string.product_scan_not_found), duration = Snackbar.LENGTH_SHORT)
                                Single.just(Optional(null))

                            }

                }
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                               val productDetails = it.value
                               if (productDetails != null) {
                                   goTo(ProductDetailsActivity.createIntent(this, productDetails = productDetails))
                                   finish()
                               }

                           }, {
                               Timber.e(it.toString())
                           })

    }

}
