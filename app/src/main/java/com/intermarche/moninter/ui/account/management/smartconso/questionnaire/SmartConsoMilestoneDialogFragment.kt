package com.intermarche.moninter.ui.account.management.smartconso.questionnaire

import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionnaire
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class SmartConsoMilestoneDialogFragment(val listener: OnMilestoneDialogActionListener?) : DialogFragment() {


    companion object {
        const val QUESTIONNAIRE_KEY = "QUESTIONNAIRE_KEY"
        const val MILESTONE_TYPE_KEY = "MILESTONE_KEY"
        fun newInstance(type: SmartConsoQuestionnaireMilestone, questionnaire: SmartConsoPreferencesQuestionnaire?, fragmentManager: FragmentManager, listener: OnMilestoneDialogActionListener) = SmartConsoMilestoneDialogFragment(listener).apply {
            arguments = Bundle().apply {
                putParcelable(QUESTIONNAIRE_KEY, questionnaire)
                putSerializable(MILESTONE_TYPE_KEY, type)
            }
        }.show(fragmentManager, this::class.java.simpleName)
    }

    @Inject
    lateinit var tagManager: TagManager

    val factory = SmartConsoMilestoneDialogViewModelFactory()
    lateinit var viewModel: SmartConsoMilestoneDialogViewModel
    lateinit var bindings: com.intermarche.moninter.databinding.SmartconsoMilestoneBinding

    lateinit var questionnaire: SmartConsoPreferencesQuestionnaire
    lateinit var type: SmartConsoQuestionnaireMilestone

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requiredArguments {
            questionnaire = this.getParcelable(QUESTIONNAIRE_KEY)!!
            type = this.getSerializable(MILESTONE_TYPE_KEY) as SmartConsoQuestionnaireMilestone
        }
        viewModel = getViewModel {
            factory.supply(type, questionnaire)
        }
        activity?.let {
            tagManager.tagScreenView(it, viewModel.getScreenTrackingValue())
        }
        observeViewModels()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        bindings = DataBindingUtil.inflate(inflater, R.layout.smartconso_milestone, container, false)
        return bindings.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindings.model = viewModel
    }

    override fun onResume() {
        super.onResume()
        dialog?.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.CENTER)
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        listener?.onDismissMilestoneDialog()
    }
    private fun observeViewModels() {
        viewModel.buttonContinueClick.observe(this, Observer {
            dismiss()
        })
        viewModel.buttonGoShoppingClick.observe(this, Observer {
            activity?.let {
                goTo(ProductUniversesActivity.createIntent(it))
            }
            dismiss()
        })
        viewModel.buttonBackClick.observe(this, Observer {
            dismiss()
            listener?.goBackToRecap()
        })
        viewModel.buttonBetaClick.observe(this, Observer {
            dismiss()
            listener?.openBeta(it)
        })
    }
}
