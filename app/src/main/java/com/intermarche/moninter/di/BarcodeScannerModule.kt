package com.intermarche.moninter.di

import android.content.Context
import android.hardware.Camera
import com.google.android.gms.vision.Detector
import com.google.android.gms.vision.barcode.Barcode
import com.google.android.gms.vision.barcode.BarcodeDetector
import com.intermarche.moninter.utils.CameraSource
import dagger.Module
import dagger.Provides
import io.reactivex.subjects.PublishSubject
import javax.inject.Singleton

@Module
class BarcodeScannerModule {

    @Provides
    @Singleton
    fun providesBarcodeEmitter(): PublishSubject<Barcode> {
        return PublishSubject.create<Barcode>()
    }

    @Provides
    @Singleton
    fun providesProcessor(emitter: PublishSubject<Barcode>): Detector.Processor<Barcode> {
        return object : Detector.Processor<Barcode> {
            override fun release() {
                // No action to be taken
            }

            override fun receiveDetections(detections: Detector.Detections<Barcode>) {
                val barcodeSparseArray = detections.detectedItems
                if (barcodeSparseArray.size() > 0)
                    emitter.onNext(barcodeSparseArray.valueAt(0))
            }
        }
    }

    @Provides
    @Singleton
    fun provideBarcodeDetector(
        context: Context,
        processor: Detector.Processor<Barcode>
    ): BarcodeDetector {
        return BarcodeDetector.Builder(context)
            .setBarcodeFormats(Barcode.EAN_13 or Barcode.CODE_128 or Barcode.EAN_8)
            .build().apply { setProcessor(processor) }
    }

    @Provides
    @Singleton
    fun provideCameraSource(context: Context, barcodeDetector: BarcodeDetector): CameraSource {
        return CameraSource.Builder(context, barcodeDetector)
            .setRequestedPreviewSize(640, 480)
            .setFocusMode(Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO)
            .setRequestedFps(15.0f)
            .build()
    }
}
