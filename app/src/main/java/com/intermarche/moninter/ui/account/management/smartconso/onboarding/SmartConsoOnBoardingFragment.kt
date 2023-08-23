package com.intermarche.moninter.ui.account.management.smartconso.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.activityViewModels
import com.intermarche.moninter.BR
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.utils.injector
import javax.inject.Inject
import kotlin.properties.Delegates

class SmartConsoOnBoardingFragment : BaseFragment() {

    companion object {
        const val LAYOUT_KEY_EXTRA = "LAYOUT_KEY_EXTRA"
        fun newInstance(@LayoutRes layout: Int): SmartConsoOnBoardingFragment {
            return SmartConsoOnBoardingFragment().apply {
                arguments = Bundle().apply {
                    putInt(LAYOUT_KEY_EXTRA, layout)
                }
            }
        }
    }

    var layout by Delegates.notNull<Int>()

    @Inject
    lateinit var factory: SmartConsoOnBoardingViewModelFactory
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        layout = arguments?.getInt(LAYOUT_KEY_EXTRA) ?: -1
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val binding = DataBindingUtil.inflate<ViewDataBinding>(inflater, layout, container, false)
        val viewModel by activityViewModels<SmartConsoOnBoardingViewModel> { factory }

        binding.setVariable(BR.model, viewModel)
        return binding.root
    }

    override fun sendScreenTag() {
    }
}
