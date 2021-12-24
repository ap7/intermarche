package com.intermarche.moninter.ui.prospectus.view

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ProspectusPagesFragmentBinding
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel
import com.intermarche.moninter.ui.prospectus.ProspectusViewModelFactory
import com.intermarche.moninter.utils.getActivityViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

private const val PROSPECTUS_NAME_EXTRA = "PROSPECTUS_NAME_EXTRA"
private const val PROSPECTUS_ID_EXTRA = "PROSPECTUS_ID_EXTRA"

class ProspectusPagesFragment : BaseFragment() {
    companion object {
        fun newInstance(title: String, id: Int): ProspectusPagesFragment {
            val prospectusPagesFragment = ProspectusPagesFragment()
            val args = Bundle()
            args.putString(PROSPECTUS_NAME_EXTRA, title)
            args.putInt(PROSPECTUS_ID_EXTRA, id)
            prospectusPagesFragment.arguments = args
            return prospectusPagesFragment
        }
    }

    @Inject
    lateinit var viewModelFactory: ProspectusViewModelFactory
    lateinit var viewModel: ProspectusViewModel
    lateinit var bindings: ProspectusPagesFragmentBinding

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
            DataBindingUtil.inflate(inflater, R.layout.prospectus_pages_fragment, container, false)
        return bindings.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        val prospectusId = arguments?.getInt(PROSPECTUS_ID_EXTRA, -1) ?: -1
        val prospectusName = arguments?.getString(PROSPECTUS_NAME_EXTRA, "") ?: ""
        viewModel = getActivityViewModel { viewModelFactory.supply(prospectusName, prospectusId) }
        bindings.model = viewModel
        bindings.prospectusPager.addOnPageChangeListener(object : OnPageChangeListener {
            override fun onPageScrollStateChanged(state: Int) {
            }

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                tagManager.sendAdjustProspectusEvent()
                sendScreenTag()
            }
        })
    }
}
