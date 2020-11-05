package com.intermarche.moninter.ui.account.management.smartconso.questionnaire

import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.*
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.databinding.SmartconsoMilestoneBinding
import com.intermarche.moninter.databinding.SmartconsoPreferencesQuestionnaireActivityBinding
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionnaire
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferences
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.smartconso.filters.SmartConsoQuestionsFilterActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class SmartConsoMilestoneActivity : BaseActivity(R.layout.smartconso_milestone) {

    companion object {
        const val QUESTIONNAIRE_KEY = "QUESTIONNAIRE_KEY"
        const val BETA_KEY = "BETA_KEY"
        const val MILESTONE_TYPE_KEY = "MILESTONE_KEY"

        fun createIntent(source: Context, type: SmartConsoQuestionnaireMilestone, questionnaire: SmartConsoPreferencesQuestionnaire?) = source.intentFor<SmartConsoMilestoneActivity>().apply {
            putExtra(QUESTIONNAIRE_KEY, questionnaire)
            putExtra(MILESTONE_TYPE_KEY, type)
        }
    }

    val factory = SmartConsoMilestoneDialogViewModelFactory()
    lateinit var viewModel: SmartConsoMilestoneDialogViewModel

    private val bindings by bind<SmartconsoMilestoneBinding>(R.id.milestone_layout)

    lateinit var questionnaire: SmartConsoPreferencesQuestionnaire
    lateinit var type: SmartConsoQuestionnaireMilestone

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        displayUpAsBack(true)
        injector.appComponent().inject(this)
        questionnaire = intent.getParcelableExtra(QUESTIONNAIRE_KEY)!!
        type = intent.getSerializableExtra(MILESTONE_TYPE_KEY) as SmartConsoQuestionnaireMilestone
        viewModel = getViewModel {
            factory.supply(type, questionnaire)
        }
        bindings.model = viewModel
        tagManager.tagScreenView(this, viewModel.getScreenTrackingValue())
        observeViewModels()
    }

    override fun onBackPressed() {
        finishScreen()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) finishScreen()
        return true
    }

    private fun finishScreen() {
        if (viewModel.isFinished) {
            val intent = Intent()
            setResult(SmartConsoPreferencesQuestionnaireActivity.SMART_CONSO_MILESTONE_REQUEST_CODE, intent)
        }
        finish()
    }

    private fun observeViewModels() {
        viewModel.buttonContinueClick.observe(this, Observer {
            finish()
        })
        viewModel.buttonGoShoppingClick.observe(this, Observer {
            goTo(ProductUniversesActivity.createIntent(this))
            finish()
        })
        viewModel.buttonBackClick.observe(this, Observer {
            finishScreen()
        })
        viewModel.buttonBetaClick.observe(this, Observer {
            val intent = Intent()
            intent.putExtra(BETA_KEY, it)
            setResult(SmartConsoPreferencesQuestionnaireActivity.SMART_CONSO_MILESTONE_REQUEST_CODE, intent)
            finish()
        })
    }
}
