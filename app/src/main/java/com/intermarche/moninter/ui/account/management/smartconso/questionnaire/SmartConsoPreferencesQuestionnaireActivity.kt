package com.intermarche.moninter.ui.account.management.smartconso.questionnaire

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.DisplayMetrics
import android.view.Menu
import android.view.MenuItem
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.PagerSnapHelper
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.SmartconsoPreferencesQuestionnaireActivityBinding
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferences
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.USABILLA_EVENT_BACK_QUESTIONNAIRE_SCORE_INNIT
import com.intermarche.moninter.system.UsabillaKeysUtils
import com.intermarche.moninter.system.UsabillaKeysUtils.getQuestionnaireFeedbackKey
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.account.management.smartconso.BaseSmartConsoActivity
import com.intermarche.moninter.ui.account.management.smartconso.filters.SmartConsoQuestionsFilterActivity
import com.intermarche.moninter.ui.account.management.smartconso.filters.SmartConsoQuestionsFilterActivity.Companion.FILTERS_ACTIVITY_RESULT_KEY
import com.intermarche.moninter.ui.account.management.smartconso.filters.SmartConsoQuestionsFilterActivity.Companion.FILTERS_KEY
import com.intermarche.moninter.ui.account.management.smartconso.questionnaire.SmartConsoMilestoneActivity.Companion.BETA_KEY
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.OnSnapPositionChangeListener
import com.intermarche.moninter.ui.utils.SnapOnScrollListener
import com.intermarche.moninter.ui.utils.databinding.attachSnapHelperWithListener
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.usabilla.sdk.ubform.sdk.entity.FeedbackResult
import kotlinx.android.synthetic.main.smartconso_preferences_questionnaire_activity.*
import javax.inject.Inject

class SmartConsoPreferencesQuestionnaireActivity : BaseSmartConsoActivity(R.layout.smartconso_preferences_questionnaire_activity) {

    companion object {
        const val SMART_CONSO_PREFERENCES_KEY = "smart_conso_preferences_key"
        const val SMART_CONSO_MILESTONE_REQUEST_CODE = 145
        fun createIntent(source: Context, smartConsoPreferences: SmartConsoPreferences?) = source.intentFor<SmartConsoPreferencesQuestionnaireActivity>().apply {
            putExtra(SMART_CONSO_PREFERENCES_KEY, smartConsoPreferences)
        }
    }

    @Inject
    lateinit var factoryViewModel: SmartConsoPreferencesQuestionnaireViewModelFactory

    lateinit var viewModel: SmartConsoPreferencesQuestionnaireViewModel

    private val bindings by bind<SmartconsoPreferencesQuestionnaireActivityBinding>(R.id.questionnaire_layout)

    private var lastUsabillaTokenOpened: String? = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        displayUpAsBack(true)

        // We pass actual width screen to viewModel as it will be used later in the RecyclerView children
        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)

        viewModel = getViewModel {
            factoryViewModel.supply(displayMetrics, (intent.getParcelableExtra(SMART_CONSO_PREFERENCES_KEY) as? SmartConsoPreferences))
        }

        bindings.model = viewModel

        observeViewModels()

        viewModel.getQuestionnaireData()

        recyclerViewQuestions.attachSnapHelperWithListener(PagerSnapHelper(), SnapOnScrollListener.Behavior.NOTIFY_ON_SCROLL_STATE_IDLE, object : OnSnapPositionChangeListener {
            override fun onSnapPositionChange(position: Int) {
                viewModel.onNewQuestionDisplayed(position)

            }
        })
    }


    override fun onBackPressed() {
        if (viewModel.shouldDisplayAlertExit()) {
            displayExitAlert()
        } else {
            confirmOnBack()
        }
    }

    private fun confirmOnBack() {
        UsabillaKeysUtils.prepareNextEventToBeSent(USABILLA_EVENT_BACK_QUESTIONNAIRE_SCORE_INNIT)
        finish()
    }

    private fun displayExitAlert() {
        showAlertDialog {
            this.setIcon(R.drawable.img_warning)
            this.setTitle(R.string.smart_questionnaire_quitting_title)
            this.setMessage(R.string.smart_questionnaire_quitting_message)
            this.setCancelable(false)
            this.setPositiveButton(R.string.milestone_continue) { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            this.setNegativeButton(R.string.leave) { dialogInterface, _ ->
                dialogInterface.dismiss()
                confirmOnBack()
            }
        }
    }

    private fun observeViewModels() {
        viewModel.scrollToPositionAfterUserAction.observe(this, Observer { pairPositionDelay ->
            val position = pairPositionDelay.first
            val delay = pairPositionDelay.second
            Handler().postDelayed({
                recyclerViewQuestions.smoothScrollToPosition(position)
            }, delay.toLong())
        })
        viewModel.refreshFilters.observe(this, Observer {
            viewModel.switchScrollMode()
            refreshAfterFiltersChange()
        })
        viewModel.forceRefreshPosition.observe(this, Observer {
            recyclerViewQuestions.adapter?.notifyItemChanged(it)
        })

        /**
         * Milestones
         */
        viewModel.milestoneLiveData.observe(this, Observer {
            it?.let { pair ->
                if (pair.second != null) {
                    val intent = SmartConsoMilestoneActivity.createIntent(this, pair.first, pair.second)
                    startActivityForResult(intent, SMART_CONSO_MILESTONE_REQUEST_CODE)
                }
            }
        })
        viewModel.finishedAllQuestionsLiveData.observe(this, Observer {
            tagManager.sendQuestionnaireFinished()
            if (FeatureFlippingConfig.isSmartconsoQestionnaireBetaEnabled()) {
                openBeta(getQuestionnaireFeedbackKey()) { viewModel.openFinishedDialog() }
            } else {
                viewModel.openFinishedDialog()
            }
        })

    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
      return  if (FeatureFlippingConfig.isSmartconsoQestionnaireFilterEnabled()) {
            menuInflater.inflate(R.menu.smartconso_preferences_questionnaire, menu)
          true
        }else{
            super.onCreateOptionsMenu(menu)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.filter -> {
                startActivityForResult(SmartConsoQuestionsFilterActivity.createIntent(this, viewModel.refreshFilters.value, viewModel.smartConsoPreferencesQuestionnaire), FILTERS_ACTIVITY_RESULT_KEY)
                true
            }
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        when (resultCode) {
            FILTERS_ACTIVITY_RESULT_KEY -> {
                if (data != null && data.hasExtra(FILTERS_KEY)) {
                    overridePendingTransition(0, R.anim.bottom_down)
                    viewModel.updateFilters(data.getParcelableExtra(FILTERS_KEY)!!)
                }
            }
            SMART_CONSO_MILESTONE_REQUEST_CODE -> {
                if (data != null && data.hasExtra(BETA_KEY)) {
                    openBeta(data.getStringExtra(BETA_KEY)!!)
                } else {
                    goBackToRecap()
                }
            }
        }
    }

    private fun refreshAfterFiltersChange() {
        recyclerViewQuestions.layoutManager = viewModel.getLayoutManager(this)
        recyclerViewQuestions.adapter?.notifyDataSetChanged()
        recyclerViewQuestions.recycledViewPool.clear()
    }

    //region Usabilla
    override fun onUsabillaFormClosed(feedbackResult: FeedbackResult?) {
        super.onUsabillaFormClosed(feedbackResult)
        if (lastUsabillaTokenOpened == getQuestionnaireFeedbackKey()) {
            viewModel.openFinishedDialog()
        }
    }

    private fun openBeta(id: String, failListener: () -> Unit = {}) {
        lastUsabillaTokenOpened = id
        forceLoadUsabilla(id, failListener)
    }
    //endregion

    private fun goBackToRecap() {
        finish()
    }
}

enum class SmartConsoQuestionnaireMilestone(val textTitle: Int, val textMessage: Int, val textFeedback: Int,
                                            var seen: Boolean = false) {
    FOURTH(R.string.milestone_fourth_title, R.string.milestone_fourth_message, R.string.milestone_fourth_usabilla),
    FINISHED(R.string.milestone_finished_title, R.string.milestone_finished_message, R.string.milestone_finished_usabilla),
    FINISHED_MISSING(R.string.milestone_finished_title, R.string.milestone_finished_title, R.string.milestone_finished_usabilla)
}

