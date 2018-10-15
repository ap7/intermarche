package com.intermarche.moninter.ui.onboarding

import android.os.Bundle
import android.text.method.LinkMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.android.toHtmlSpanned


class OnboardingFragment : Fragment() {

    companion object {
        fun newInstance(position: Int) = OnboardingFragment().apply { arguments = Bundle().apply { putInt(POSITION, position) } }

        private const val POSITION = "position"
    }

    //================================================
    // Fields
    //================================================

    var position: Int = 0

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requiredArguments {
            position = getInt(POSITION)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(getLayoutId(), container, false)
        view.findViewById<TextView>(R.id.onboarding_text).apply {
            text = text.toString().toHtmlSpanned()
            movementMethod = LinkMovementMethod.getInstance()
        }
        return view
    }

    private fun getLayoutId(): Int {
        return when (position) {
            0 -> R.layout.onboarding_step1
            1 -> R.layout.onboarding_step2
            2 -> R.layout.onboarding_step3
            3 -> R.layout.onboarding_step4
            else -> R.layout.onboarding_step1
        }
    }
}
