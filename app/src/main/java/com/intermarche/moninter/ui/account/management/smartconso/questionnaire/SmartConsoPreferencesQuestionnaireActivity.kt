package com.intermarche.moninter.ui.account.management.smartconso.questionnaire

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.PagerSnapHelper
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.SmartconsoPreferencesQuestionnaireActivityBinding
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferences
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.smartconso.filters.SmartConsoQuestionsFilterActivity
import com.intermarche.moninter.ui.account.management.smartconso.filters.SmartConsoQuestionsFilterActivity.Companion.FILTERS_ACTIVITY_RESULT_KEY
import com.intermarche.moninter.ui.account.management.smartconso.filters.SmartConsoQuestionsFilterActivity.Companion.FILTERS_KEY
import com.intermarche.moninter.ui.utils.OnSnapPositionChangeListener
import com.intermarche.moninter.ui.utils.SnapOnScrollListener
import com.intermarche.moninter.ui.utils.databinding.attachSnapHelperWithListener
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.android.synthetic.main.smartconso_preferences_questionnaire_activity.*
import javax.inject.Inject
import kotlin.math.roundToInt

class SmartConsoPreferencesQuestionnaireActivity : BaseActivity(R.layout.smartconso_preferences_questionnaire_activity) {

    companion object {
        const val SMART_CONSO_PREFERENCES_KEY = "smart_conso_preferences_key"
        fun createIntent(source: Context, smartConsoPreferences: SmartConsoPreferences?) = source.intentFor<SmartConsoPreferencesQuestionnaireActivity>().apply {
            putExtra(SMART_CONSO_PREFERENCES_KEY, smartConsoPreferences)
        }
    }

    @Inject
    lateinit var factoryViewModel: SmartConsoPreferencesQuestionnaireViewModelFactory

    lateinit var viewModel: SmartConsoPreferencesQuestionnaireViewModel

    private val bindings by bind<SmartconsoPreferencesQuestionnaireActivityBinding>(R.id.questionnaire_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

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

    private fun observeViewModels() {
        viewModel.scrollToPositionAfterUserAction.observe(this, Observer { pairPositionDelay ->
            val position = pairPositionDelay.first
            val delay = pairPositionDelay.second
            Handler().postDelayed({
                recyclerViewQuestions.smoothScrollToPosition(position)
            }, delay.toLong())
            recyclerViewQuestions.smoothScrollToPosition(position)
        })
        viewModel.refreshFilters.observe(this, Observer {
            viewModel.switchScrollMode()
            refreshAfterFiltersChange()
        })

        /**
         * Milestones
         */
        viewModel.questionnaireHalfQuestionsRemaining.observe(this, Observer {
            it?.let {
                showMilestonePopup(R.layout.smartconso_milestone_half, it.first, it.second)
            }
        })
        viewModel.questionnaireEndReachedQuestionsRemaining.observe(this, Observer {
            it?.let {
                showMilestonePopup(R.layout.smartconso_milestone_finished_almost, it.first, it.second)
            }
        })
        viewModel.questionnaireEndReached.observe(this, Observer {
            it?.let {
                showMilestonePopup(R.layout.smartconso_milestone_finished, it.first, it.second)
            }
        })
    }

    var dialogMilestone: AlertDialog? = null

    private fun showMilestonePopup(layout: Int, questionsAnswered: Int, questionsTotal: Int) {
        val dialogBuilder = AlertDialog.Builder(this)
        val view = LayoutInflater.from(this).inflate(layout, null)
        view.findViewById<TextView>(R.id.text_nb_questions).text = "$questionsAnswered/$questionsTotal questions"
        val percent = (questionsAnswered.toFloat() / questionsTotal.toFloat() * 100f).roundToInt()
        view.findViewById<TextView>(R.id.percent).text = "$percent%"
        view.findViewById<Button>(R.id.button_start_shopping).setOnClickListener {
            dialogMilestone?.dismiss()
        }
        view.findViewById<TextView>(R.id.text_back).setOnClickListener {
            dialogMilestone?.dismiss()
        }

        val thumb = view.findViewById<ImageView>(R.id.thumb)
        val params = thumb.layoutParams as ConstraintLayout.LayoutParams
        params.horizontalBias = (questionsAnswered.toFloat() / questionsTotal.toFloat())
        thumb.layoutParams = params

        dialogBuilder.setView(view)

        dialogMilestone = dialogBuilder.create()
        dialogMilestone?.show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        if (LocalFeatureFlipping.isSmartConsoQuestionnaireFilterEnabled()) {
            menuInflater.inflate(R.menu.smartconso_preferences_questionnaire, menu)
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.filter -> {
                startActivityForResult(SmartConsoQuestionsFilterActivity.createIntent(this, viewModel.refreshFilters.value, viewModel.smartConsoPreferencesQuestionnaire), FILTERS_ACTIVITY_RESULT_KEY)
            }
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == FILTERS_ACTIVITY_RESULT_KEY) {
            if (data != null && data.hasExtra(FILTERS_KEY)) {
                overridePendingTransition(0, R.anim.bottom_down)
                viewModel.updateFilters(data.getParcelableExtra(FILTERS_KEY)!!)
            }
        }
    }

    private fun refreshAfterFiltersChange() {
        recyclerViewQuestions.layoutManager = viewModel.getLayoutManager(this)
        recyclerViewQuestions.adapter?.notifyDataSetChanged()
        recyclerViewQuestions.recycledViewPool.clear()
    }
}

enum class SmartConsoQuestionnaireMilestone(var seen: Boolean = false) {
    HALF,
    FINISHED,
    FINISHED_MISSING,
    BETA
}


