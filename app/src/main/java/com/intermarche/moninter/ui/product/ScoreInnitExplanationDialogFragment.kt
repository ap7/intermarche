package com.intermarche.moninter.ui.product

import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.InnitExplanationsDialogBinding
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ScoreInnitExplanationDialogFragment : DialogFragment() {
    @Inject lateinit var viewModelFactory: ScoreInnitExplanationViewModelFactory
    lateinit var viewModel: ScoreInnitExplanationViewModel

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = getViewModel {
            viewModelFactory.supply()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val binding = DataBindingUtil.inflate<InnitExplanationsDialogBinding>(inflater, R.layout.innit_explanations_dialog, container, false)
        binding.model = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.closeDialogClicked.observe(this, Observer {
            if (it == true) dismiss()
        })
    }

    override fun onResume() {
        super.onResume()
        dialog?.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.CENTER)
        }
    }
}