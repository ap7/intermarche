package com.intermarche.moninter.ui.account.loyalty

import android.Manifest.permission
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.support.v4.app.ActivityCompat
import android.support.v4.content.ContextCompat
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.google.android.gms.vision.CameraSource
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.rx.plusAssign
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject


class LoyaltyBarCodeScannerActivity : LoyaltyFlowActivity(R.layout.loyalty_association_barcode_activity) {

    companion object {
        const val EXTRA_BARCODE = "EXTRA_BARCODE"
        private const val CAMERA_PERMISSION_REQUEST_CODE = 1
    }

    private val camera by bindView<SurfaceView>(R.id.camera_view)
    private var rationaleDialog: AlertDialog? = null

    @Inject override lateinit var viewModel: LoyaltyViewModel
    @Inject lateinit var cameraSource: CameraSource
    private val compositeDisposable = CompositeDisposable()


    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)

        setSupportActionBar(findViewById(R.id.loyalty_toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        camera.holder.addCallback(object : SurfaceHolder.Callback {

            override fun surfaceDestroyed(holder: SurfaceHolder) {
                cameraSource.stop()
            }

            override fun surfaceCreated(holder: SurfaceHolder) {
                when (ContextCompat.checkSelfPermission(this@LoyaltyBarCodeScannerActivity, permission.CAMERA)) {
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
        compositeDisposable += viewModel.observeBarcode()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { barcodeNotification ->
                    setResult(Activity.RESULT_OK, Intent().apply { putExtra(EXTRA_BARCODE, barcodeNotification.displayValue) })
                    finish()
                }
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
        return AlertDialog.Builder(this)
                .setMessage(R.string.loyalty_barcode_rationale_msg)
                .setPositiveButton(android.R.string.ok) { _, _ ->
                    ActivityCompat.requestPermissions(this, arrayOf(permission.CAMERA), CAMERA_PERMISSION_REQUEST_CODE)
                }
                .setNegativeButton(android.R.string.cancel) { dialog, _ ->
                    dialog.dismiss()
                    finish()
                }
                .setCancelable(false)
                .create()
    }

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