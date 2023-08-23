package com.intermarche.moninter.ui.product

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.DialogFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.compose.CreateEcoScoreExplanation
import com.intermarche.moninter.ui.compose.EcoScoreExplanationClickedAction
import com.intermarche.moninter.ui.openCustomTab

class EcoscoreExplanationDialogFragment : DialogFragment() {

    companion object {
        fun newInstance(): EcoscoreExplanationDialogFragment {
            return EcoscoreExplanationDialogFragment()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return ComposeView(requireContext()).apply {
            setContent {
                CreateEcoScoreExplanation {
                    when (it) {
                        EcoScoreExplanationClickedAction.KNOW_MORE -> {
                            (activity as? BaseActivity)?.openCustomTab(getString(R.string.eco_score_dialog_url))
                        }
                        EcoScoreExplanationClickedAction.DISMISS -> dismiss()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        dialog?.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.CENTER)
        }
    }
}
