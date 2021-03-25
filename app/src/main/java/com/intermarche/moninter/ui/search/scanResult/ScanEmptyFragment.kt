package com.intermarche.moninter.ui.search.scanResult

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.databinding.ScanNoResultViewBinding
import com.intermarche.moninter.ui.CornerStatus
import com.intermarche.moninter.ui.search.SearchBarCodeScannerActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ScanEmptyFragment : BottomSheetDialogFragment() {

    @Inject
    lateinit var tagManager: TagManager

    @Inject
    lateinit var scanNoResultViewModelFactory: ScanNoResultViewModelFactory

    lateinit var viewModel: ScanNoResultViewModel

    lateinit var binding: ScanNoResultViewBinding

    companion object {
        const val BAR_CODE_EXTRA = "bar_code"
        fun newInstance(barcode: String): ScanEmptyFragment {
            return ScanEmptyFragment().apply {
                val bundle = Bundle()
                bundle.putString(BAR_CODE_EXTRA, barcode)
                this.arguments = bundle
            }
        }
    }

    override fun getTheme(): Int = R.style.BaseBottomSheetDialog
    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        context?.let {
            tagManager.tagScreenView(it, this.javaClass.simpleName)
        }
        arguments?.getString(BAR_CODE_EXTRA, "")?.let {
            viewModel = getViewModel {
                scanNoResultViewModelFactory.supply(it)
            }
        }
        viewModel.retryClicked.observe(this, Observer {
            (activity as? SearchBarCodeScannerActivity)?.dismissBottomsheetAndRetry()
        })
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.scan_no_result_view, container, false)
        binding.model = viewModel
        (dialog as? BottomSheetDialog)?.behavior?.apply {
            isHideable = false
        }
        return binding.root
    }
    
    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        (activity as? SearchBarCodeScannerActivity)?.apply {
            updateCornersColor(CornerStatus.RED)
            actionDetector.invoke()
        }
    }
}

