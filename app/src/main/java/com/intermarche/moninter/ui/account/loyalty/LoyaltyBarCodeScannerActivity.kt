package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.di.DaggerInjectionException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.BarCodeViewModeSearch
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject


class LoyaltyBarCodeScannerActivity : BaseBarCodeScannerActivity() {

    @Inject override lateinit var barCodeviewModel: BarCodeViewModeSearch
    lateinit var loyaltyFlowViewModel: LoyaltyFlowViewModel
    override fun injectViewModel() {
        injector.signUpComponent().inject(this)
        injector.appComponent().inject(this)

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            if (loyaltyFlowViewModel.shouldResetLoyaltyFlow) {
                goTo(LoyaltyActivity.createIntent(this))
                finish()
            }
        } catch (e: UninitializedPropertyAccessException) {
            throw DaggerInjectionException("You must make injection before calling super.onCreate()").initCause(e)
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

    }

    override val actionDetector: () -> Unit = {
        compositeDisposable += barCodeviewModel.observeBarcode()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { barcodeNotification ->
                    setResult(Activity.RESULT_OK, Intent().apply { putExtra(EXTRA_BARCODE, barcodeNotification.displayValue) })
                    finish()
                }
    }
}


