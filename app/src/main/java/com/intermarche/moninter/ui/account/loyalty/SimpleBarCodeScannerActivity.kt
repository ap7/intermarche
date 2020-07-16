package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.di.DaggerInjectionException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BarCodeViewModeSearch
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import timber.log.Timber
import javax.inject.Inject


// TOOD move to another folder. which one? shared?
class SimpleBarCodeScannerActivity : BaseBarCodeScannerActivity() {

    companion object {
        const val BARCODE_ACTIVITY_TITLE_EXTRA_KEY = "BARCODE_ACTIVITY_TITLE_EXTRA_KEY"
        fun createIntent(source: Context, title: String?) = source.intentFor<SimpleBarCodeScannerActivity>().apply {
            putExtra(BARCODE_ACTIVITY_TITLE_EXTRA_KEY, title)
        }
    }

    @Inject override lateinit var barCodeviewModel: BarCodeViewModeSearch
    override fun injectViewModel() {
        injector.appComponent().inject(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        this.intent.getStringExtra(BARCODE_ACTIVITY_TITLE_EXTRA_KEY)?.let {
            supportActionBar?.title = it
        }
    }

    override val actionDetector: () -> Unit = {
        compositeDisposable += barCodeviewModel.observeBarcode()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ barcodeNotification ->
                               setResult(Activity.RESULT_OK, Intent().apply { putExtra(EXTRA_BARCODE, barcodeNotification.displayValue) })
                               finish()
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeBarcode()")
                           })
    }
}


