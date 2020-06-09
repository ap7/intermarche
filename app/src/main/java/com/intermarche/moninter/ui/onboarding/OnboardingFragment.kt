package com.intermarche.moninter.ui.onboarding

import android.os.Bundle
import android.text.method.LinkMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.injector
import kotlinx.android.synthetic.main.onboarding_step.view.*


class OnboardingFragment : BaseFragment() {

    companion object {
        fun newInstance(viewModel: OnBoardingFragmentViewModel) = OnboardingFragment().apply { arguments = Bundle().apply { putParcelable(VIEW_MODEL, viewModel) } }

        private const val VIEW_MODEL = "view model"
    }

    //================================================
    // Fields
    //================================================

    var viewModel: OnBoardingFragmentViewModel? = null

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        requiredArguments {
            viewModel = getParcelable(VIEW_MODEL)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.onboarding_step, container, false)
        viewModel?.let {
            view.onboarding_text?.apply {
                wording = getString(it.text).toHtmlSpanned()
                movementMethod = LinkMovementMethod.getInstance()
            }
            view.onboarding_title?.wording = getString(it.title)
            view.onboarding_image?.setImageResource(it.image)
        }

        return view
    }


}
