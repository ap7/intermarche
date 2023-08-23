package com.intermarche.moninter.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.OnboardingStepBinding
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.injector

class OnboardingFragment : BaseFragment() {

    companion object {
        fun newInstance(viewModel: OnBoardingFragmentViewHolder) = OnboardingFragment().apply {
            arguments = Bundle().apply { putParcelable(VIEW_MODEL, viewModel) }
        }

        private const val VIEW_MODEL = "view model"
    }

    // ================================================
    // Fields
    // ================================================
    lateinit var bindings: OnboardingStepBinding
    var viewModel: OnBoardingFragmentViewHolder? = null

    // ================================================
    // Lifecycle
    // ================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        requiredArguments {
            viewModel = getParcelable(VIEW_MODEL)!!
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        bindings = DataBindingUtil.inflate(inflater, R.layout.onboarding_step, container, false)
        bindings.model = viewModel
        return bindings.root
    }
}
