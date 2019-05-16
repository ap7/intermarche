package com.intermarche.moninter.ui

import android.Manifest.permission
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.vision.CameraSource
import com.google.android.gms.vision.barcode.Barcode
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.bindView
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.PublishSubject
import javax.inject.Inject

abstract class BaseBarCodeScannerActivity : BaseActivity(R.layout.loyalty_association_barcode_activity) {
    companion object {
        const val EXTRA_BARCODE = "EXTRA_BARCODE"
        private const val CAMERA_PERMISSION_REQUEST_CODE = 1
    }

    private val camera by bindView<SurfaceView>(R.id.camera_view)
    private var rationaleDialog: AlertDialog? = null

    abstract var barCodeviewModel: BarCodeViewModeSearch
    @Inject lateinit var cameraSource: CameraSource
    protected val compositeDisposable = CompositeDisposable()

    abstract val actionDetector: () -> Unit

    override fun onCreate(savedInstanceState: Bundle?) {
        injectViewModel()
        super.onCreate(savedInstanceState)
        camera.holder.addCallback(object : SurfaceHolder.Callback {

            override fun surfaceDestroyed(holder: SurfaceHolder) {
                cameraSource.stop()
            }

            override fun surfaceCreated(holder: SurfaceHolder) {
                when (ContextCompat.checkSelfPermission(this@BaseBarCodeScannerActivity, permission.CAMERA)) {
                    PackageManager.PERMISSION_GRANTED -> {
                        cameraSource.start(camera.holder)
                    }
                    PackageManager.PERMISSION_DENIED -> {
                        requestPermissions()
                    }
                }
            }

            override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}
        })

    }

    override fun onResume() {
        super.onResume()
        actionDetector.invoke()

    }

    @SuppressLint("MissingPermission")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE
                && grantResults.isNotEmpty()
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            cameraSource.start(camera.holder)
        }
    }

    private fun requestPermissions() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission.CAMERA)) {
            rationaleDialog = (rationaleDialog ?: createRationaleDialog()).apply { show() }
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(permission.CAMERA), CAMERA_PERMISSION_REQUEST_CODE)
        }
    }

    private fun createRationaleDialog(): AlertDialog {
        return createAlertDialog {
            setMessage(R.string.loyalty_barcode_rationale_msg)
            setPositiveButton(R.string.ok) { _, _ ->
                ActivityCompat.requestPermissions(this@BaseBarCodeScannerActivity, arrayOf(permission.CAMERA), CAMERA_PERMISSION_REQUEST_CODE)
            }
            setNegativeButton(R.string.cancel) { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            setCancelable(false)
        }
    }

    abstract fun injectViewModel()

    override fun onPause() {
        super.onPause()
        compositeDisposable.clear()
        cameraSource.stop()
    }

    override fun onDestroy() {
        super.onDestroy()
        rationaleDialog?.dismiss()
    }

}

class BarCodeViewModeSearch(val barcodeEmitter: PublishSubject<Barcode>, val getProductDetailsInteractor: GetProductDetailsInteractor) {
    fun observeBarcode(scheduler: Scheduler = ItmSchedulers.io()): Observable<Barcode> {
        return barcodeEmitter
                .distinctUntilChanged()
                .subscribeOn(scheduler)
                .onErrorResumeNext(Observable.empty<Barcode>())
    }

    fun getProductByEan(ean13: String): Single<Optional<ProductDetails>> {
        return getProductDetailsInteractor.getProductById(ean13)
                .subscribeOn(ItmSchedulers.io())
    }
}