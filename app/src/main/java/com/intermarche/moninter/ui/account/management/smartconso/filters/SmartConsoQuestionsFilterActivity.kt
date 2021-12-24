package com.intermarche.moninter.ui.account.management.smartconso.filters

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.SmartconsoPreferencesFilterActivityBinding
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionnaire
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireFilters
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject
import kotlinx.android.synthetic.main.smartconso_preferences_filter_activity.*

class SmartConsoQuestionsFilterActivity :
    BaseActivity(R.layout.smartconso_preferences_filter_activity) {
    companion object {
        fun createIntent(
            source: Context,
            actualFilters: SmartConsoPreferencesQuestionnaireFilters?,
            smartConsoPreferencesQuestionnaire: SmartConsoPreferencesQuestionnaire?
        ): Intent {
            val intent = source.intentFor<SmartConsoQuestionsFilterActivity>()
            intent.putExtra(FILTERS_KEY, actualFilters)
            intent.putExtra(QUESTIONNAIRE_KEY, smartConsoPreferencesQuestionnaire)
            return intent
        }

        const val FILTERS_ACTIVITY_RESULT_KEY = 42
        const val FILTERS_KEY = "smartconso_filters"
        const val QUESTIONNAIRE_KEY = "smartconso_questionnaire"
    }

    @Inject
    lateinit var factoryViewModel: SmartConsoQuestionsFilterViewModelFactory
    lateinit var viewModel: SmartConsoQuestionsFilterViewModel

    private val bindings by bind<SmartconsoPreferencesFilterActivityBinding>(R.id.questionnaire_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overridePendingTransition(R.anim.bottom_up, R.anim.bottom_down)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val filters =
            intent.getParcelableExtra<SmartConsoPreferencesQuestionnaireFilters>(FILTERS_KEY)
        val questionnaire =
            intent.getParcelableExtra<SmartConsoPreferencesQuestionnaire>(QUESTIONNAIRE_KEY)

        viewModel = getViewModel {
            factoryViewModel.supply(filters!!, questionnaire!!)
        }

        bindings.model = viewModel

        observeViewModels()

        viewModel.initOrientationBackground(this)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        setResult(Activity.RESULT_CANCELED)
        finish()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.smartconso_preferences_questionnaire_filter, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.filter_reset -> {
                viewModel.resetFilters(this, radio_all_themes, radio_all_questions)
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun observeViewModels() {
        viewModel.validateLiveData.observe(
            this,
            Observer {
                val intent = Intent()
                intent.putExtra(FILTERS_KEY, viewModel.actualFilters)
                setResult(FILTERS_ACTIVITY_RESULT_KEY, intent)
                finish()
            }
        )
    }
}
