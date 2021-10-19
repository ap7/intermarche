package com.intermarche.moninter.ui.favourite.ocr

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.databinding.ObservableBoolean
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.BR
import com.intermarche.moninter.databinding.FragmentOcrResultListBinding


/**
 * A simple [Fragment] subclass.
 * Use the [OcrResultListFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class OcrResultListFragment : Fragment() {
    val mainViewModel by activityViewModels<OCRViewModel>()
    lateinit var binding: FragmentOcrResultListBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_ocr_result_list, container, false)
        binding.model = mainViewModel
        return binding.root
     }
}

data class ResultOcrItemViewHolder(val text: String,
                                   override val layout: Int = R.layout.ocr_result_item,
                                   override val variable: Int = BR.model
): AutobindedViewModel{
    val checked: ObservableBoolean = ObservableBoolean(true)
}
