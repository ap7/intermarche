package com.intermarche.moninter.ui.order.mkp.local

import android.content.Context
import android.net.Uri
import androidx.annotation.WorkerThread
import androidx.core.content.FileProvider
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.utils.safeCreateFile
import java.io.File
import java.io.InputStream

class LocalStorageDelegateImpl(private val context: Context) : LocalStorageDelegate {
    private companion object {
        private const val SHARED_CACHE_DIR = "shared-cache/"
    }

    @WorkerThread
    override fun saveInvoiceFile(
        invoice: OrderPlacedV2Created.Invoice,
        inputStream: InputStream
    ): Uri {
        val file = safeCreateFile(File(context.cacheDir, SHARED_CACHE_DIR), invoice.filename)
        inputStream.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        return FileProvider.getUriForFile(
            context,
            "${BuildConfig.APPLICATION_ID}.LocalFileProvider",
            file
        )
    }

    @WorkerThread
    override fun deleteFile(uri: Uri) {
        context.contentResolver.delete(uri, null, null)
    }
}

interface LocalStorageDelegate {
    @WorkerThread
    fun saveInvoiceFile(invoice: OrderPlacedV2Created.Invoice, inputStream: InputStream): Uri

    @WorkerThread
    fun deleteFile(uri: Uri)
}
