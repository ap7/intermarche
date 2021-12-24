package com.intermarche.moninter.ui.prospectus.view

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ProspectusGridFragmentBinding
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel
import com.intermarche.moninter.ui.prospectus.ProspectusViewModelFactory
import com.intermarche.moninter.utils.getActivityViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

private const val PROSPECTUS_NAME_EXTRA = "PROSPECTUS_NAME_EXTRA"
private const val PROSPECTUS_ID_EXTRA = "PROSPECTUS_ID_EXTRA"

class ProspectusGridFragment : BaseFragment() {
    companion object {
        fun newInstance(title: String, id: Int): ProspectusGridFragment {
            var prospectusGridFragment = ProspectusGridFragment()
            var args = Bundle()
            args.putString(PROSPECTUS_NAME_EXTRA, title)
            args.putInt(PROSPECTUS_ID_EXTRA, id)
            prospectusGridFragment.arguments = args
            return prospectusGridFragment
        }
    }

    @Inject
    lateinit var viewModelFactory: ProspectusViewModelFactory
    lateinit var viewModel: ProspectusViewModel
    lateinit var bindings: ProspectusGridFragmentBinding

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bindings =
            DataBindingUtil.inflate(inflater, R.layout.prospectus_grid_fragment, container, false)
        return bindings.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        val prospectusId = arguments?.getInt(PROSPECTUS_ID_EXTRA, -1) ?: -1
        val prospectusName = arguments?.getString(PROSPECTUS_NAME_EXTRA, "") ?: ""
        viewModel = getActivityViewModel { viewModelFactory.supply(prospectusName, prospectusId) }
        bindings.model = viewModel
    }
}
