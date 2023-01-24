package com.intermarche.moninter.ui.account.management.smartconso.form

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestion
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionAnswer
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferences
import com.intermarche.moninter.ui.account.management.smartconso.BaseSmartConsoActivity
import com.intermarche.moninter.ui.account.management.smartconso.questionnaire.SmartConsoPreferencesQuestionnaireActivity.Companion.SMART_CONSO_PREFERENCES_KEY
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.smartconsoDesignSystem.SmartConsoTheme
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class ConsoMieuxPrefsActivity :
    BaseSmartConsoActivity(R.layout.generic_activity_nocart_compose) {

    companion object {
        fun createIntent(source: Context, smartConsoPreferences: SmartConsoPreferences?) =
            source.intentFor<ConsoMieuxPrefsActivity>().apply {
                putExtra(SMART_CONSO_PREFERENCES_KEY, smartConsoPreferences)
            }
    }

    @Inject
    lateinit var factoryViewModel: ConsoMieuxPrefsViewModelFactory
    private val viewModel by viewModels<ConsoMieuxPrefsViewModel> { factoryViewModel }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        displayUpAsBack(true)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            SmartConsoTheme {
                SmartConsoQuestionnaireActivity(viewModel, listener)
            }
        }
        viewModel.getQuestionnaireData(
            (intent.getParcelableExtra(SMART_CONSO_PREFERENCES_KEY) as? SmartConsoPreferences)
        )
        viewModel.navigationReceived.observe(this) {
            when (it) {
                ConsoMieuxFormNavigation.FINISH -> finish()
                ConsoMieuxFormNavigation.WARNING -> displayExitAlert()
            }
        }
    }

    private fun displayExitAlert() {
        showAlertDialog {
            this.setIcon(R.drawable.img_warning)
            this.setTitle(R.string.smart_questionnaire_quitting_title)
            this.setMessage(R.string.smart_questionnaire_quitting_message)
            this.setCancelable(false)
            this.setPositiveButton(R.string.cancel) { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            this.setNegativeButton(R.string.leave) { dialogInterface, _ ->
                dialogInterface.dismiss()
                finish()
            }
        }
    }

    override fun onBackPressed() {
        viewModel.backReceived()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                viewModel.backReceived(true)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private val listener: (action: QuestionnaireActions) -> Unit = {
        when (it) {
            QuestionnaireActions.ClickNext -> {
                viewModel.goToNextQuestion()
            }
            is QuestionnaireActions.AnswerClicked -> {
                viewModel.updateAnswer(it.question, it.suggestionId)
            }
            is QuestionnaireActions.DateChanged -> {
                viewModel.updateDateAnswer(it.question, it.value)
            }
            QuestionnaireActions.ClickEnd -> {
                viewModel.tagFormStats(true)
                goTo(ProductUniversesActivity.createIntent(this))
            }
            is QuestionnaireActions.InfosClicked -> {
                viewModel.displayExplanation(it.answer)
            }
        }
    }
}

sealed class QuestionnaireActions {
    object ClickNext : QuestionnaireActions()
    object ClickEnd : QuestionnaireActions()
    class InfosClicked(val answer: SmartConsoPreferencesQuestionAnswer) : QuestionnaireActions()
    class DateChanged(val question: SmartConsoPreferencesQuestion, val value: String) :
        QuestionnaireActions()

    class AnswerClicked(val question: SmartConsoPreferencesQuestion, val suggestionId: Int) :
        QuestionnaireActions()
}
