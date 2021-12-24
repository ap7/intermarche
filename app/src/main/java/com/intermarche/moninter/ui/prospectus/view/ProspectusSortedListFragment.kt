package com.intermarche.moninter.ui.prospectus.view

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ProspectusSortedListFragmentBinding
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel
import com.intermarche.moninter.ui.prospectus.ProspectusViewModelFactory
import com.intermarche.moninter.utils.getActivityViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ProspectusSortedListFragment : BaseFragment() {
    companion object {
        private const val ARG_PROSPECTUS_NAME = "ARG_PROSPECTUS_NAME"
        private const val ARG_PROSPECTUS_ID = "ARG_PROSPECTUS_ID"

        fun newInstance(prospectusName: String, prospectusId: Int): ProspectusSortedListFragment {
            return ProspectusSortedListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PROSPECTUS_NAME, prospectusName)
                    putInt(ARG_PROSPECTUS_ID, prospectusId)
                }
            }
        }
    }

    @Inject
    lateinit var viewModelFactory: ProspectusViewModelFactory
    lateinit var viewModel: ProspectusViewModel
    lateinit var bindings: ProspectusSortedListFragmentBinding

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
            R.layout.prospectus_sorted_list_fragment,
            container,
            false
        )
        return bindings.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        val prospectusId = arguments?.getInt(ARG_PROSPECTUS_ID, -1) ?: -1
        val prospectusName = arguments?.getString(ARG_PROSPECTUS_NAME, "") ?: ""
        viewModel = getActivityViewModel { viewModelFactory.supply(prospectusName, prospectusId) }
        bindings.model = viewModel.productsViewModel
    }
}
