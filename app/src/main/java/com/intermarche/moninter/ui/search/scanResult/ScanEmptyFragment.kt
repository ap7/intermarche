package com.intermarche.moninter.ui.search.scanResult

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ScanEmptyFragment : BottomSheetDialogFragment(){

    @Inject
    lateinit var tagManager: TagManager

    companion object{
        const val BAR_CODE_EXTRA="bar_code"
        fun newInstance(barcode:String):ScanEmptyFragment{
            return ScanEmptyFragment().apply {
                val bundle = Bundle()
                bundle.putString(BAR_CODE_EXTRA,barcode)
                this.arguments=bundle
            }
        }
    }
    override fun getTheme(): Int = R.style.BaseBottomSheetDialog
    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        context?.let {
            tagManager.tagScreenView(it, this.javaClass.simpleName)
        }
        super.onCreate(savedInstanceState)
    }
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.scan_empty_quick_view,container,false)
    }



}

