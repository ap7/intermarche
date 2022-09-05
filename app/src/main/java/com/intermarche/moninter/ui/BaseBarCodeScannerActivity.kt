package com.intermarche.moninter.ui

import android.Manifest.permission
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout.LayoutParams
import android.widget.ImageView
import androidx.activity.viewModels
import androidx.annotation.Keep
import androidx.annotation.UiThread
import androidx.appcompat.app.AlertDialog
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.coroutineScope
import com.google.common.util.concurrent.ListenableFuture
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.common.InputImage
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.scan.ScanHistoryUseCase
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.bindView
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.PublishSubject
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

abstract class BaseBarCodeScannerActivity(
    private val layoutID: Int = R.layout.loyalty_association_barcode_activity
) :
    BaseActivity(layoutId = layoutID) {
    companion object {
        const val EXTRA_BARCODE = "EXTRA_BARCODE"
        private const val CAMERA_PERMISSION_REQUEST_CODE = 1
    }

    var imageAnalysis: ImageAnalysis? = null

    @Inject
    lateinit var scanner: BarcodeScanner

    private val previewView by bindView<PreviewView>(R.id.previewView)
    private val lampButton by bindView<ImageView>(R.id.scanner_lamp)
    private var rationaleDialog: AlertDialog? = null

    // Scanner corners images used here to change their color to green when detection occur
    private val cornerTopLeft by bindView<ImageView>(R.id.scan_corner_top_left)
    private val cornerTopRight by bindView<ImageView>(R.id.scan_corner_top_right)
    private val cornerBottomRight by bindView<ImageView>(R.id.scan_corner_bottom_right)
    private val cornerBottomLeft by bindView<ImageView>(R.id.scan_corner_bottom_left)
    private val cameraExecutor: ExecutorService by lazy {
        Executors.newSingleThreadExecutor()
    }
    private lateinit var cameraProviderFuture: ListenableFuture<ProcessCameraProvider>

    @Inject
    lateinit var barCodeViewModeSearchFactory: BarCodeViewModeSearchFactory
    val barCodeviewModel: BarCodeViewModeSearch by viewModels { barCodeViewModeSearchFactory }

    lateinit var camera: Camera
    lateinit var preview: Preview
    var lastBarCode: String? = null

    private var isLampEnabled: Boolean = false
    protected val compositeDisposable = CompositeDisposable()

    abstract val actionDetector: () -> Unit

    var storeEcommerce: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        injectViewModel()
        super.onCreate(savedInstanceState)
        // add scanner observer to auto close with lifeCycle onDestroy event.
        lifecycle.addObserver(scanner)
        if (ContextCompat.checkSelfPermission(
                this@BaseBarCodeScannerActivity,
                permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else if (ContextCompat.checkSelfPermission(
                this@BaseBarCodeScannerActivity,
                permission.CAMERA
            ) == PackageManager.PERMISSION_DENIED
        ) {
            requestPermissions()
        }

        initButtons()
    }

    private fun startCamera() {
        cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            bindPreview(cameraProvider)
        }, ContextCompat.getMainExecutor(this))

        actionDetector.invoke()
        initButtons()
    }

    private fun bindPreview(cameraProvider: ProcessCameraProvider) {
        preview = Preview.Builder()
            .build()

        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

        preview.setSurfaceProvider(previewView.surfaceProvider)

        // setting up the analysis use case
        imageAnalysis = ImageAnalysis.Builder().setBackgroundExecutor(cameraExecutor)
            // enable the following line if RGBA output is needed.
            // .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
            // .setTargetResolution(Size(1280, 720))
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
        // define the actual functionality of our analysis use case
        imageAnalysis?.setAnalyzer(cameraExecutor) { imageProxy ->
            processImageProxy(scanner, imageProxy)
        }
        // Must unbind the use-cases before rebinding them
        cameraProvider.unbindAll()

        try {
            camera = cameraProvider.bindToLifecycle(
                this as LifecycleOwner,
                cameraSelector,
                preview,
                imageAnalysis
            )
        } catch (illegalStateException: IllegalStateException) {
            // If the use case has already been bound to another lifecycle or method is not called on main thread.
            Timber.e(illegalStateException.message.orEmpty())
        } catch (illegalArgumentException: IllegalArgumentException) {
            // If the provided camera selector is unable to resolve a camera to be used for the given use cases.
            Timber.e(illegalArgumentException.message.orEmpty())
        }
    }

    private fun processImageProxy(scanner: BarcodeScanner, imageProxy: ImageProxy) {
        imageProxy.image?.let { image ->
            kotlin.runCatching {
                val inputImage =
                    InputImage.fromMediaImage(
                        image,
                        imageProxy.imageInfo.rotationDegrees
                    )

                if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                    scanner.process(inputImage)
                        .addOnSuccessListener(cameraExecutor) { barcodeList ->
                            if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                                val barcode = barcodeList.firstOrNull()
                                barcode?.rawValue?.let { value ->
                                    if (lastBarCode != value) {
                                        lifecycle.coroutineScope.launch(Dispatchers.Main) {
                                            notifyDetection()
                                        }
                                        barCodeviewModel.barcodeEmitter.onNext(value)
                                        lastBarCode = value
                                    }
                                }
                            }
                        }
                        .addOnFailureListener(cameraExecutor) {
                            // This failure will happen if the barcode scanning model
                            // fails to download from Google Play Services
                            val errorMessage = it.message.orEmpty()
                            Timber.e("Error = $errorMessage")
                        }.addOnCompleteListener(cameraExecutor) {
                            // When the image is from CameraX analysis use case, must
                            // call image.close() on received images when finished
                            // using them. Otherwise, new images may not be received
                            // or the camera may stall.
                            image.close()
                            imageProxy.close()
                            if (isDestroyed) {
                                cameraExecutor.shutdown()
                            }
                        }
                }
            }.onFailure { error ->
                exceptionReporter.reportException(BarCodeScannerError(error))
            }
        }
    }

    private fun initButtons() {
        val params: LayoutParams = lampButton.layoutParams as LayoutParams
        params.gravity = Gravity.TOP.or(Gravity.END)
        lampButton.layoutParams = params
        lampButton.setImageResource(R.drawable.ic_scanner_lamp_off)
        lampButton.setOnClickListener {
            if (this::camera.isInitialized) {
                lampButton.setImageResource(
                    if (isLampEnabled) {
                        camera.cameraControl.enableTorch(false)
                        R.drawable.ic_scanner_lamp_off
                    } else {
                        camera.cameraControl.enableTorch(true)
                        R.drawable.ic_scanner_lamp_on
                    }
                )
                isLampEnabled = !isLampEnabled
            }
        }
    }

    @UiThread
    open fun notifyDetection() = updateCornersColor(CornerStatus.GREEN)

    @UiThread
    fun updateCornersColor(status: CornerStatus) {
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            val color = ColorStateList.valueOf(ContextCompat.getColor(this, status.color))
            ImageViewCompat.setImageTintList(cornerBottomLeft, color)
            ImageViewCompat.setImageTintList(cornerBottomRight, color)
            ImageViewCompat.setImageTintList(cornerTopLeft, color)
            ImageViewCompat.setImageTintList(cornerTopRight, color)
        }
    }

    override fun onPause() {
        super.onPause()
        imageAnalysis?.clearAnalyzer()
    }

    override fun onResume() {
        super.onResume()
        updateCornersColor(CornerStatus.RED)
        imageAnalysis?.setAnalyzer(cameraExecutor) {
            processImageProxy(scanner, it)
        }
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
            startCamera()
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

    override fun onDestroy() {
        compositeDisposable.clear()
        rationaleDialog?.dismiss()
        closeExecutorService()
        super.onDestroy()
    }

    private fun closeExecutorService() {
        cameraExecutor.shutdown()
    }
}

class BarCodeViewModeSearchFactory(
    val getProductDetailsInteractor: GetProductDetailsInteractor,
    val shoppingCart: ShoppingCart,
    val userSession: UserSession,
    val tagContext: TagContext,
    val remoteParamsUseCase: RemoteParamsUseCase,
    val scanHistoryUseCase: ScanHistoryUseCase
) : Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return BarCodeViewModeSearch(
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

    val getProductDetailsInteractor: GetProductDetailsInteractor,
    override val shoppingCart: ShoppingCart,
    override val userSession: UserSession,
    override val tagContext: TagContext,
    override val remoteParamsUseCase: RemoteParamsUseCase,
    val scanHistoryUseCase: ScanHistoryUseCase
) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext, remoteParamsUseCase) {
    val barcodeEmitter: PublishSubject<String> = PublishSubject.create()
    fun observeBarcode(scheduler: Scheduler = ItmSchedulers.io()): Observable<String> {
        return barcodeEmitter
            .distinctUntilChanged()
            .subscribeOn(scheduler)
            .onErrorResumeNext(Observable.empty<String>())
    }

    fun getProductByEan(ean: String): Single<Optional<ProductDetails>> {
        return getProductDetailsInteractor.getProductById(ean, fromScan = true)
            .subscribeOn(ItmSchedulers.io())
    }

    suspend fun storeEan(ean: String) {
        scanHistoryUseCase.storeEan(ean)
    }
}

enum class CornerStatus(val color: Int) {
    RED(R.color.red500), ORANGE(R.color.scan_orange), GREEN(R.color.green500)
}

@Keep
class BarCodeScannerError(baseError: Throwable?) : Exception(baseError)
