package com.intermarche.moninter.ui.account.management.smartconso.recap

import android.animation.Animator
import android.animation.Animator.AnimatorListener
import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.animation.DecelerateInterpolator
import android.widget.Switch
import androidx.appcompat.widget.SwitchCompat
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.Observer
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.databinding.SmartconsoPreferencesScoreRecapActivityBinding
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.smartconso.form.recap.ConsoMieuxRecapActivity
import com.intermarche.moninter.ui.account.management.smartconso.onboarding.SmartConsoOnBoardingActivity
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoOptinActivity
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.CGU
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.FAQ
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.ONBORDING
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.OPTIN
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.QUESTIONNAIRE
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.URL
import com.intermarche.moninter.ui.account.management.smartconso.questionnaire.SmartConsoPreferencesQuestionnaireActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import javax.inject.Inject
import kotlinx.android.synthetic.main.smartconso_preferences_score_recap_activity.*

class SmartConsoPrefencesRecapActivity :
    NavigableActivity(R.layout.smartconso_preferences_score_recap_activity, Type.ACCOUNT, false) {
    @Inject
    lateinit var factory: SmartConsoOptinViewModelFactory

    private val binding by bind<SmartconsoPreferencesScoreRecapActivityBinding>(R.id.score_recap)
    lateinit var viewModel: SmartConsoRecapViewModel
    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    private val optinSwitchCompat by bindView<SwitchCompat>(R.id.optin_switcher)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        viewModel = getViewModel {
            factory.supplyRecapView()
        }
        binding.model = viewModel
        body_container?.apply {
            this.post {
                translationY = this.height.toFloat()
                val slideUp = ValueAnimator.ofFloat(translationY, 0.0F)
                slideUp.interpolator = DecelerateInterpolator()
                slideUp.addUpdateListener { valueAnimator ->
                    (valueAnimator.animatedValue as? Float)?.let {
                        translationY = it
                    }
                }
                slideUp.addListener(object : AnimatorListener {
                    override fun onAnimationRepeat(animation: Animator) {
                    }

                    override fun onAnimationEnd(animation: Animator) {
                        onStartAnimationEnded()
                    }

                    override fun onAnimationCancel(animation: Animator) {
                    }

                    override fun onAnimationStart(animation: Animator) {
                    }
                })
                this.show()
                slideUp.start()
            }
        }
        viewModel.screenNameObservable.observe(
            this,
            Observer { screenName ->
                screenName?.let {
                    tagManager.tagScreenView(it)
                }
            }
        )

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    @Suppress("ComplexMethod", "LongMethod")
    fun onStartAnimationEnded() {
        viewModel.onStartAnimationEnd()
        viewModel.thumbAnimation.observe(
            this,
            Observer { value ->
                value?.let { it ->
                    val params = thumb.layoutParams as ConstraintLayout.LayoutParams
                    params.horizontalBias = it
                    thumb.layoutParams = params
                }

                if (value == 0F) {
                    thumb.setImageResource(R.drawable.smart_conso_thumb_start)
                } else {
                    thumb.setImageResource(R.drawable.smart_conso_thumb_progression)
                }
            }
        )
        viewModel.optinStatus.observe(
            this,
            Observer { status ->
                status?.let {
                    findViewById<MaterialSwitch>(R.id.optin_switcher)?.isChecked = it
                }
            }
        )
        optinSwitchCompat.setOnClickListener {
            if (optinSwitchCompat.isChecked) {
                updateOptin(true)
                tagManager.tagEvent(
                    getString(R.string.interaction_my_score_optin),
                    eventLabel = getString(R.string.event_label_accept)
                )
            } else {
                showAlertDialog {
                    tagManager.tagScreenView(
                        appellant = getString(R.string.screen_optout_ses)
                    )
                    this.setIcon(R.drawable.img_warning)
                    this.setTitle(R.string.smart_conso_optin_uncheck_dialog_title)
                    this.setMessage(R.string.smart_conso_optin_uncheck_dialog_message)
                    this.setCancelable(false)
                    this.setPositiveButton(R.string.smart_conso_optin_uncheck_dialog_button_text) { dialogInterface, _ ->
                        tagManager.tagEvent(
                            getString(R.string.interaction_my_score_optout),
                            eventLabel = getString(R.string.event_label_disable)
                        )
                        tagContext.onQuestionnaireSESUpdated(false, false)
                        dialogInterface.dismiss()
                        viewModel.deleteSmartConsoPreferences(true)
                    }
                    this.setNegativeButton(R.string.cancel) { dialogInterface, _ ->
                        tagManager.tagEvent(
                            getString(R.string.interaction_my_score_optout),
                            eventLabel = getString(R.string.event_label_cancel)
                        )
                        dialogInterface.dismiss()
                        findViewById<MaterialSwitch>(R.id.optin_switcher)?.isChecked = true
                    }
                }
            }
        }

        viewModel.preferencesDeletedComplete.observe(
            this,
            Observer {
                displaySnackbar(messageRes = string.smart_conso_delete_ok)
            }
        )
        viewModel.preferencesDeletedFailed.observe(
            this,
            Observer {
                optinSwitchCompat.isChecked = true
                showAlertDialog {
                    this.setIcon(R.drawable.img_warning)
                    this.setMessage(
                        it.first.toCommonErrorString(
                            resources = resources,
                            isWriteOperation = true,
                            showServiceMessage = true
                        )
                    )
                    this.setNegativeButton(getString(R.string.cancel)) { dialogInterface, _ ->
                        dialogInterface.dismiss()
                        findViewById<Switch>(R.id.optin_switcher)?.isChecked = true
                    }
                    this.setPositiveButton(getString(R.string.retry)) { dialogInterface, _ ->
                        dialogInterface.dismiss()
                        viewModel.deleteSmartConsoPreferences(it.second)
                    }
                }
            }
        )
        viewModel.updateOptinFailed.observe(
            this,
            Observer {
                val currentCheck = findViewById<MaterialSwitch>(R.id.optin_switcher)?.isChecked
                    ?: false
                optinSwitchCompat.isChecked = !currentCheck
                this.displaySnackbar(
                    messageString = it.toCommonErrorString(
                        resources = resources,
                        isWriteOperation = true,
                        showServiceMessage = true
                    ),
                    actionLabelRes = R.string.retry,
                    action = {
                        optinSwitchCompat.isChecked = currentCheck
                        updateOptin(currentCheck)
                    }
                )
            }
        )
        viewModel.updateAnswersFailed.observe(
            this,
            Observer { error ->
                if (error) {
                    displaySnackbar(
                        messageRes = R.string.smart_conso_preferences_fetch_fail,
                        actionLabelRes = R.string.retry,
                        duration = Snackbar.LENGTH_INDEFINITE,
                        snackbarType = SnackbarType.ERROR
                    ) { snackbar ->
                        snackbar.dismiss()
                        viewModel.onStartAnimationEnd()
                    }
                }
            }
        )
        viewModel.redirectionLiveData.observe(
            this,
            Observer {
                when (it) {
                    is OPTIN -> goTo(SmartConsoOptinActivity.createIntent(this))
                    is ONBORDING -> {
                        goTo(
                            SmartConsoOnBoardingActivity.createIntent(
                                this,
                                viewModel.smartConsoPreferences
                            )
                        )
                    }
                    is QUESTIONNAIRE -> {
                        viewModel.questionnaireState.get()?.let { questionnaire ->
                            if (questionnaire == QUESTIONNAIRE_STATE.START_QUESTIONNAIRE) {
                                tagManager.tagEvent(
                                    getString(string.interaction_ajouter_preferences),
                                    getString(string.event_label_innit)
                                )
                            } else {
                                tagManager.tagEvent(
                                    getString(string.interaction_modification_preferences),
                                    getString(string.event_label_innit)
                                )
                            }
                        }
                        goTo(
                            SmartConsoPreferencesQuestionnaireActivity.createIntent(
                                this,
                                viewModel.smartConsoPreferences
                            )
                        )
                    }
                    is FAQ -> {
                        tagManager.tagEvent(
                            getString(string.interaction_sav),
                            getString(string.event_label_sav)
                        )
                        goTo(AccountFAQActivity.createIntent(this, true, fromRecap = true))
                    }
                    is URL -> {
                        openCustomTab(it.url)
                    }
                    is CGU -> {
                        goToCGU()
                    }
                    SmartConsoRedirection.RECAP -> Unit
                }
            }
        )
    }

    override fun sendScreenTag() {
    }

    private fun updateOptin(status: Boolean) {
        viewModel.updateOptinSmartConso(status)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val inflater: MenuInflater = menuInflater
        inflater.inflate(R.menu.smart_conso_recap_menu, menu)

        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        if (::viewModel.isInitialized) {
            menu.findItem(R.id.reset_smart_conso_questionnaire)?.isVisible =
                viewModel.hasPreferences()
        }
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
// Handle item selection
        return when (item.itemId) {
            R.id.reset_smart_conso_questionnaire -> {
                showAlertDialog {
                    this.setIcon(R.drawable.img_warning)
                    this.setTitle(R.string.smart_conso_preferences_delet_dialog_title)
                    this.setMessage(R.string.smart_conso_preferences_delet_dialog_message)
                    this.setCancelable(false)
                    this.setPositiveButton(
                        R.string.smart_conso_preferences_delet_dialog_button_text
                    ) { dialogInterface, _ ->
                        tagManager.tagScreenView(
                            appellant = getString(R.string.screen_reset_ses)
                        )
                        tagManager.tagEvent(
                            getString(R.string.interaction_my_score_reset),
                            getString(R.string.event_label_reset)
                        )
                        dialogInterface.dismiss()
                        tagContext.onQuestionnaireSESUpdated(false, true)
                        viewModel.deleteSmartConsoPreferences(false)
                    }
                    this.setNegativeButton(R.string.cancel) { dialogInterface, _ ->
                        tagManager.tagEvent(
                            getString(R.string.interaction_my_score_reset),
                            getString(R.string.cancel)
                        )
                        dialogInterface.dismiss()
                    }
                }
                true
            }
            R.id.faq -> {
                goTo(AccountFAQActivity.createIntent(this, true, true))
                true
            }
            R.id.cookies -> {
                goToCookies()
                true
            }
            R.id.cgu -> {
                goToCGU()
                true
            }
            android.R.id.home -> {
                handleBack(intent = AccountActivity.createIntent(this))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroy() {
        binding.ctaNext.dispose()
        super.onDestroy()
    }
/* ***************** */
/*       Static      */
/* ***************** */

    companion object {
        fun createIntent(source: Context): Intent {
            return if (FeatureFlippingConfig.isConsomieuxFormV2Enabled())
                ConsoMieuxRecapActivity.createIntent(source) else
                source.intentFor<SmartConsoPrefencesRecapActivity>()
        }
    }
}
