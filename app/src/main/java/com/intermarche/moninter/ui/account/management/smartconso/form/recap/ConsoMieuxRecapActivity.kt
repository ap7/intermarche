package com.intermarche.moninter.ui.account.management.smartconso.form.recap

import android.content.Context
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.smartconso.form.ConsoMieuxPrefsActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.smartconsoDesignSystem.SmartConsoTheme
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class ConsoMieuxRecapActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) =
            source.intentFor<ConsoMieuxRecapActivity>()
    }

    @Inject
    lateinit var factoryViewModel: ConsoMieuxRecapViewModelFactory
    private val viewModel by viewModels<ConsoMieuxRecapViewModel> { factoryViewModel }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        displayUpAsBack(true)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            SmartConsoTheme {
                ConsoMieuxRecapActivity(viewModel) {
                    when (it) {
                        RecapPrefsActions.ClickCGU -> {
                            goToCGU()
                        }
                        RecapPrefsActions.ClickCookies -> {
                            goToPersonalData()
                        }
                        RecapPrefsActions.ClickFAQ -> {
                            goTo(AccountFAQActivity.createIntent(this, true, true))
                        }
                        is RecapPrefsActions.ClickedDataProcessing -> {
                            if (it.newValue) {
                                viewModel.updateOptin(it.newValue)
                            } else {
                                showAlertDialog {
                                    setIcon(R.drawable.img_warning)
                                    setTitle(R.string.smart_conso_optin_uncheck_dialog_title)
                                    setMessage(R.string.smart_conso_optin_uncheck_dialog_message)
                                    setCancelable(false)
                                    setPositiveButton(
                                        R.string.smart_conso_optin_uncheck_dialog_button_text
                                    ) { dI, _ ->
                                        dI.dismiss()
                                        viewModel.updateOptin(false)
                                    }
                                    setNegativeButton(R.string.cancel) { dialogInterface, _ ->
                                        dialogInterface.dismiss()
                                    }
                                }
                            }
                        }
                        RecapPrefsActions.ClickForm -> {
                            goTo(ConsoMieuxPrefsActivity.createIntent(this, viewModel.answers))
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.getPrefsResponse()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val inflater: MenuInflater = menuInflater
        inflater.inflate(R.menu.smart_conso_recap_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.reset_smart_conso_questionnaire -> {
                showAlertDialog {
                    setIcon(R.drawable.img_warning)
                    setTitle(R.string.smart_conso_preferences_delet_dialog_title)
                    setMessage(R.string.smart_conso_preferences_delet_dialog_message)
                    setCancelable(false)
                    setPositiveButton(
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
                        viewModel.deleteConsoMieuxPreferences()
                    }
                    setNegativeButton(R.string.cancel) { dialogInterface, _ ->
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
                goToPersonalData()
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
}

sealed class RecapPrefsActions {
    object ClickForm : RecapPrefsActions()
    object ClickFAQ : RecapPrefsActions()
    object ClickCGU : RecapPrefsActions()
    object ClickCookies : RecapPrefsActions()
    class ClickedDataProcessing(val newValue: Boolean) : RecapPrefsActions()
}

enum class RecapBulletPointExplanation(val boldText: Int, val regularText: Int) {
    QUESTIONS(
        R.string.consomieux_recap_questions_bold,
        R.string.consomieux_recap_questions_regular
    ),
    SHELVES(R.string.consomieux_recap_shelves_bold, R.string.consomieux_recap_shelves_regular),
    SCORE(R.string.consomieux_recap_score_bold, R.string.consomieux_recap_score_regular)
}
