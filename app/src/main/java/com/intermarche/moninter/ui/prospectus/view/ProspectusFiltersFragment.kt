package com.intermarche.moninter.ui.prospectus.view

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ProspectusFiltersFragmentBinding
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel
import com.intermarche.moninter.ui.prospectus.ProspectusViewModelFactory
import com.intermarche.moninter.utils.getActivityViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ProspectusFiltersFragment : BaseFragment() {
    companion object {
        private const val ARG_NAME = "ARG_NAME"
        private const val ARG_ID = "ARG_ID"

        fun newInstance(prospectusName: String, prospectusId: Int) =
            ProspectusFiltersFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_NAME, prospectusName)
                    putInt(ARG_ID, prospectusId)
                }
            }
    }

    @Inject
    lateinit var viewModelFactory: ProspectusViewModelFactory
    lateinit var viewModel: ProspectusViewModel
    lateinit var bindings: ProspectusFiltersFragmentBinding

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bindings = DataBindingUtil.inflate(
            inflater,
            R.layout.prospectus_filters_fragment,
            container,
            false
        )
        return bindings.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        val prospectusId = arguments?.getInt(ARG_ID, -1) ?: -1
        val prospectusName = arguments?.getString(ARG_NAME, "") ?: ""
        viewModel = getActivityViewModel { viewModelFactory.supply(prospectusName, prospectusId) }
        bindings.model = viewModel.productsViewModel.filtersViewModel
    }
}
