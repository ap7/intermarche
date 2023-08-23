package com.intermarche.moninter.ui.product

import android.content.Context
import android.os.Bundle
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.GaugeExplanationsDialogBinding
import com.intermarche.moninter.ui.account.consomieux.ReportsNavigationTabs
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class GaugeExplanationDialogFragment : DialogFragment() {

    @Inject
    lateinit var viewModelFactory: GaugeExplanationViewModelFactory
    lateinit var viewModel: GaugeExplanationViewModel

    lateinit var currentTab: ReportsNavigationTabs

    companion object {

        const val TAB_KEY = "bilan_conso_tab_selected"
        fun newInstance(reportsNavigationTabs: ReportsNavigationTabs): GaugeExplanationDialogFragment {
            return GaugeExplanationDialogFragment().apply {
                arguments = Bundle().apply {
                    this.putSerializable(TAB_KEY, reportsNavigationTabs)
                }
            }
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        (arguments?.getSerializable(TAB_KEY) as? ReportsNavigationTabs)?.let {
            currentTab = it
            viewModel = getViewModel {
                viewModelFactory.supply(it)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val contextThemeWrapper =
            ContextThemeWrapper(activity, R.style.AppTheme)
        val nutritionBinding = DataBindingUtil.inflate<GaugeExplanationsDialogBinding>(
            inflater.cloneInContext(contextThemeWrapper),
            R.layout.gauge_explanations_dialog,
            container,
            false,
        )
        nutritionBinding.model = viewModel
        return nutritionBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.closeDialogClicked.observe(
            this,
            Observer {
                if (it == true) dismiss()
            },
        )
    }

    override fun onResume() {
        super.onResume()
        dialog?.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.CENTER)
        }
    }
}
