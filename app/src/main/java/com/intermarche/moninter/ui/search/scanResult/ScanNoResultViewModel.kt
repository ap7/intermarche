package com.intermarche.moninter.ui.search.scanResult

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R

class ScanNoResultViewModelFactory {
    fun supply(ean: String): ScanNoResultViewModel {
        return ScanNoResultViewModel(ean)
    }
}

open class ScanNoResultViewModel(val ean: String) : ViewModel() {

    val isTechnicalError = ean.isEmpty()
    val retryClicked = MutableLiveData<Boolean>()

    val textTitle = if (isTechnicalError) R.string.scan_title_error else R.string.scan_title_unknown
    val textMessage =
        if (isTechnicalError) R.string.scan_message_error else R.string.scan_message_unknown

    fun clickRetry() {
        retryClicked.value = true
    }
}
