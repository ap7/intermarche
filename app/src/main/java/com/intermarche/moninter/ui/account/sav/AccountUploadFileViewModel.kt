package com.intermarche.moninter.ui.account.sav

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import com.intermarche.moninter.R

class UploadFileSectionViewModel(var onCancelFileCLick: (() -> Unit),
                                 var onUploadFileClick: (() -> Unit)) {

    var isFileUploaded = ObservableBoolean(false)
    var fileName = ObservableField<String>()
    var uploadStateImageRes = ObservableField<Int>(R.drawable.ic_import_file)
}