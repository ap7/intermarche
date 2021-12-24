package com.intermarche.moninter.ui.prospectus.view

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.DividerItemDecoration
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ProspectusSubFiltersFragmentBinding
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel
import com.intermarche.moninter.ui.prospectus.ProspectusViewModelFactory
import com.intermarche.moninter.ui.prospectus.view.ProspectusSubFiltersFragment.FilterKind.BRANDS
import com.intermarche.moninter.ui.prospectus.view.ProspectusSubFiltersFragment.FilterKind.UNIVERSES
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.getActivityViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ProspectusSubFiltersFragment : BaseFragment() {

    enum class FilterKind {
        BRANDS, UNIVERSES
    }

    companion object {
        private const val ARG_KIND = "ARG_KIND"
        private const val ARG_ID = "ARG_ID"
        private const val ARG_NAME = "ARG_NAME"

        fun newInstance(prospectusName: String, prospectusId: Int, filterKind: FilterKind) =
            ProspectusSubFiltersFragment().apply {
                arguments = Bundle().apply {
                    putSerializable(ARG_KIND, filterKind)
                    putInt(ARG_ID, prospectusId)
                    putString(ARG_NAME, prospectusName)
                }
            }
    }

    @Inject
    lateinit var viewModelFactory: ProspectusViewModelFactory
    lateinit var viewModel: ProspectusViewModel
    lateinit var bindings: ProspectusSubFiltersFragmentBinding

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
            R.layout.prospectus_sub_filters_fragment,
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

        val filterKind = requiredArguments { getSerializable(ARG_KIND) as FilterKind }

        bindings.model = when (filterKind) {
            BRANDS -> viewModel.productsViewModel.filtersViewModel.brands
            UNIVERSES -> viewModel.productsViewModel.filtersViewModel.universes
        }
        bindings.decorations =
            listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
    }
}
