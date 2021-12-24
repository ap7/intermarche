package com.intermarche.moninter.ui.favourite.ocr

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.FragmentOcrImageBinding

class OcrImageFragment : Fragment() {
    val mainViewModel by activityViewModels<OCRViewModel>()
    lateinit var binding: FragmentOcrImageBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_ocr_image, container, false)
        binding.model = mainViewModel
        return binding.root
    }

    companion object {
        @JvmStatic
        fun newInstance() = OcrImageFragment()
    }
}
