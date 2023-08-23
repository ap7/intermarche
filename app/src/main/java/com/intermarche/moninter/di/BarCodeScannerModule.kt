package com.intermarche.moninter.di

import com.google.android.gms.vision.barcode.Barcode
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import dagger.Module
import dagger.Provides

@Module
class BarCodeScannerModule {

    @Provides
    fun provideBarCodeScanner(): BarcodeScanner {
        // getClient() creates a new instance of the MLKit barcode scanner with the specified options
        val options = BarcodeScannerOptions.Builder().setBarcodeFormats(
            Barcode.EAN_8,
            Barcode.EAN_13,
            Barcode.CODE_128,
        ).build()

        return BarcodeScanning.getClient(options)
    }
}
