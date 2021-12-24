package com.intermarche.moninter.ui

import android.Manifest.permission
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.view.Gravity
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.widget.FrameLayout
import android.widget.FrameLayout.LayoutParams
import android.widget.ImageView
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import com.google.android.gms.vision.barcode.Barcode
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.scan.ScanHistoryUseCase
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.utils.CameraSource
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.android.vibratePhone
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.PublishSubject
import javax.inject.Inject

abstract class BaseBarCodeScannerActivity(
    private val layoutID: Int = R.layout.loyalty_association_barcode_activity
) :
    BaseActivity(layoutId = layoutID) {
    companion object {
        const val EXTRA_BARCODE = "EXTRA_BARCODE"
        private const val CAMERA_PERMISSION_REQUEST_CODE = 1
    }

    private val camera by bindView<SurfaceView>(R.id.camera_view)
    private val lampButton by bindView<ImageView>(R.id.scanner_lamp)
    private var rationaleDialog: AlertDialog? = null

    // Scanner corners images used here to change their color to green when detection occur

    private val cornerTopLeft by bindView<ImageView>(R.id.scan_corner_top_left)
    private val cornerTopRight by bindView<ImageView>(R.id.scan_corner_top_right)
    private val cornerBottomRight by bindView<ImageView>(R.id.scan_corner_bottom_right)
    private val cornerBottomLeft by bindView<ImageView>(R.id.scan_corner_bottom_left)

    @Inject
    lateinit var barCodeViewModeSearchFactory: BarCodeViewModeSearchFactory
    val barCodeviewModel: BarCodeViewModeSearch by viewModels<BarCodeViewModeSearch> { barCodeViewModeSearchFactory }

    @Inject
    lateinit var cameraSource: CameraSource
    private var isLampEnabled: Boolean = false
    protected val compositeDisposable = CompositeDisposable()
    private val toneGenerator by lazy { ToneGenerator(AudioManager.STREAM_ALARM, 100) }

    abstract val actionDetector: () -> Unit

    var storeEcommerce: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        injectViewModel()
        super.onCreate(savedInstanceState)
        camera.holder.addCallback(object : SurfaceHolder.Callback {

            override fun surfaceDestroyed(holder: SurfaceHolder) {
                cameraSource.stop()
            }

            override fun surfaceCreated(holder: SurfaceHolder) {
                when (
                    ContextCompat.checkSelfPermission(
                        this@BaseBarCodeScannerActivity,
                        permission.CAMERA
                    )
                ) {
                    PackageManager.PERMISSION_GRANTED -> {
                        cameraSource.start(camera.holder)
                        actionDetector.invoke()
                    }
                    PackageManager.PERMISSION_DENIED -> {
                        requestPermissions()
                    }
                }
            }

            override fun surfaceChanged(
                holder: SurfaceHolder,
                format: Int,
                width: Int,
                height: Int
            ) {
            }
        })

        initButtons()
        barCodeviewModel.alertUserToConnect.observe(
            this,
            Observer {
                if (it == true) {
                    displaySnackbar(string.alert_to_connect_add_to_cart)
                }
            }
        )
    }

    private fun initButtons() {
        val params: FrameLayout.LayoutParams = lampButton.layoutParams as LayoutParams
        params.gravity = if (FeatureFlippingConfig.isScanExtendedV2Enabled()) {
            Gravity.TOP.or(Gravity.END)
        } else {
            Gravity.BOTTOM.or(Gravity.END)
        }
        lampButton.layoutParams = params
        lampButton.setImageResource(R.drawable.ic_scanner_lamp_off)
        lampButton.setOnClickListener {
            lampButton.setImageResource(
                if (isLampEnabled) {
                    cameraSource.enableFlash(false)
                    R.drawable.ic_scanner_lamp_off
                } else {
                    cameraSource.enableFlash(true)
                    R.drawable.ic_scanner_lamp_on
                }
            )
            isLampEnabled = !isLampEnabled
        }
    }

    fun notifyDetection() {
        requestABeep()

        updateCornersColor(CornerStatus.GREEN)
    }

    fun updateCornersColor(status: CornerStatus) {
        val color = ColorStateList.valueOf(ContextCompat.getColor(this, status.color))
        ImageViewCompat.setImageTintList(cornerBottomLeft, color)
        ImageViewCompat.setImageTintList(cornerBottomRight, color)
        ImageViewCompat.setImageTintList(cornerTopLeft, color)
        ImageViewCompat.setImageTintList(cornerTopRight, color)
    }

    // Phone reaction to a barcode detection : beep + vibration OR vibration OR nothing
    private fun requestABeep() {
        (getSystemService(Context.AUDIO_SERVICE) as? AudioManager)?.let { audioManager ->
            AudioManager.RINGER_MODE_NORMAL
            when (audioManager.ringerMode) {
                AudioManager.RINGER_MODE_NORMAL -> {
                    vibratePhone()
                    toneGenerator.startTone(ToneGenerator.TONE_CDMA_PIP, 150)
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

    override fun onResume() {
        super.onResume()
        updateCornersColor(CornerStatus.RED)
    }

    @SuppressLint("MissingPermission")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            cameraSource.start(camera.holder)
            actionDetector.invoke()
        }
    }

    private fun requestPermissions() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission.CAMERA)) {
            rationaleDialog = (rationaleDialog ?: createRationaleDialog()).apply { show() }
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(permission.CAMERA),
                CAMERA_PERMISSION_REQUEST_CODE
            )
        }
    }

    private fun createRationaleDialog(): AlertDialog {
        return createAlertDialog {
            setMessage(R.string.loyalty_barcode_rationale_msg)
            setPositiveButton(R.string.ok) { _, _ ->
                ActivityCompat.requestPermissions(
                    this@BaseBarCodeScannerActivity,
                    arrayOf(permission.CAMERA),
                    CAMERA_PERMISSION_REQUEST_CODE
                )
            }
            setNegativeButton(R.string.cancel) { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            setCancelable(false)
        }
    }

    abstract fun injectViewModel()

    override fun onStop() {
        cameraSource.stop()
        super.onStop()
    }

    override fun onDestroy() {
        compositeDisposable.clear()
        rationaleDialog?.dismiss()
        toneGenerator.release()
        super.onDestroy()
    }
}

class BarCodeViewModeSearchFactory(
    val barcodeEmitter: PublishSubject<Barcode>,
    val getProductDetailsInteractor: GetProductDetailsInteractor,
    val shoppingCart: ShoppingCart,
    val userSession: UserSession,
    val tagContext: TagContext,
    val remoteParamsUseCase: RemoteParamsUseCase,
    val scanHistoryUseCase: ScanHistoryUseCase
) : Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return BarCodeViewModeSearch(
            barcodeEmitter = barcodeEmitter,
            getProductDetailsInteractor = getProductDetailsInteractor,
            shoppingCart = shoppingCart,
            userSession = userSession,
            tagContext = tagContext,
            remoteParamsUseCase = remoteParamsUseCase,
            scanHistoryUseCase = scanHistoryUseCase
        ) as T
    }
}

class BarCodeViewModeSearch(
    val barcodeEmitter: PublishSubject<Barcode>,
    val getProductDetailsInteractor: GetProductDetailsInteractor,
    override val shoppingCart: ShoppingCart,
    override val userSession: UserSession,
    override val tagContext: TagContext,
    override val remoteParamsUseCase: RemoteParamsUseCase,
    val scanHistoryUseCase: ScanHistoryUseCase
) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext, remoteParamsUseCase) {

    fun observeBarcode(scheduler: Scheduler = ItmSchedulers.io()): Observable<Barcode> {
        return barcodeEmitter
            .distinctUntilChanged()
            .subscribeOn(scheduler)
            .onErrorResumeNext(Observable.empty<Barcode>())
    }

    fun getProductByEan(ean: String): Single<Optional<ProductDetails>> {
        return getProductDetailsInteractor.getProductById(ean, fromScan = true)
            .subscribeOn(ItmSchedulers.io())
    }

    fun storeEan(ean: String) {
        scanHistoryUseCase.storeEan(ean)
    }
}

enum class CornerStatus(val color: Int) {
    RED(R.color.scan_red), ORANGE(R.color.scan_orange), GREEN(R.color.scan_green)
}
