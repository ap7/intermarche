package com.intermarche.moninter.ui.product

import android.content.Context
import android.os.Bundle
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.databinding.InnitExplanationsDialogBinding
import com.intermarche.moninter.databinding.InnitExplanationsNutritionDialogBinding
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ScoreInnitExplanationDialogFragment : DialogFragment() {
    private var nutritionMode: Boolean = false
    private var customScore: Boolean = false
    private var bilanConso: Boolean = false

    @Inject
    lateinit var viewModelFactory: InnitExplanationViewModelFactory
    lateinit var viewModel: InnitExplanationViewModel

    @Inject
    lateinit var tagManager: TagManager

    companion object {
        const val NUTRITION_MODE_KEY = "nutrition_mode_key"
        const val CUSTOM_SCORE_MODE_KEY = "custom_score_mode_key"
        const val BILAN_CONSO_MODE_KEY = "bilan_conso_mode_key"
        fun newInstance(
            nutritionMode: Boolean = false,
            customScore: Boolean = false,
            bilanConso: Boolean = false,
        ): ScoreInnitExplanationDialogFragment {
            return ScoreInnitExplanationDialogFragment().apply {
                arguments = Bundle().apply {
                    this.putBoolean(NUTRITION_MODE_KEY, nutritionMode)
                    this.putBoolean(CUSTOM_SCORE_MODE_KEY, customScore)
                    this.putBoolean(BILAN_CONSO_MODE_KEY, bilanConso)
                }
            }
        }

        const val screenNameGA = "ScoreInnitExplanationDialogFragment"
        const val screenNameNutritionGA = "ScoreInnitNuttritionExplanationDialogFragment"
        const val screenNameNutritionContentSquare = "infos_valeurs_nutritionnelles_innit"
        const val screenNameCustomScoreContentSquare = "infos_score_innit_personnalise"
        const val screenNameContentSquare = "infos_score_innit"
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        nutritionMode = arguments?.getBoolean(NUTRITION_MODE_KEY, false) ?: true
        customScore = arguments?.getBoolean(CUSTOM_SCORE_MODE_KEY, false) ?: true
        bilanConso = arguments?.getBoolean(BILAN_CONSO_MODE_KEY, false) ?: true
        viewModel = getViewModel {
            viewModelFactory.supply(nutritionMode, customScore, bilanConso)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val contextThemeWrapper =
            ContextThemeWrapper(activity, R.style.AppTheme)
        return if (nutritionMode) {
            val nutritionBinding = DataBindingUtil.inflate<InnitExplanationsNutritionDialogBinding>(
                inflater.cloneInContext(contextThemeWrapper),
                R.layout.innit_explanations_nutrition_dialog,
                container,
                false,
            )
            nutritionBinding.model = viewModel as NutritionInnitExplanationViewModel
            nutritionBinding.root
        } else {
            val scoreBinding = DataBindingUtil.inflate<InnitExplanationsDialogBinding>(
                inflater.cloneInContext(contextThemeWrapper),
                R.layout.innit_explanations_dialog,
                container,
                false,
            )
            scoreBinding.model = viewModel as ScoreInnitExplanationViewModel
            scoreBinding.root
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.closeDialogClicked.observe(
            this,
            Observer {
                if (it == true) dismiss()
            },
        )
    }

    override fun onResume() {
        super.onResume()
        dialog?.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.CENTER)
        }
        activity?.let {
            tagManager.tagScreenView(
                appellant = if (nutritionMode) screenNameNutritionGA else screenNameGA,
                contentSquareScreenName = if (nutritionMode) {
                    screenNameNutritionContentSquare
                } else {
                    if (customScore) screenNameCustomScoreContentSquare else screenNameContentSquare
                },
            )
        }
    }
}
