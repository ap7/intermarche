package com.intermarche.moninter.ui.account.consomieux

import androidx.annotation.Keep
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.SCREEN_REPORTS_CUSTOM
import com.intermarche.moninter.analytics.SCREEN_REPORTS_DETAILS_0
import com.intermarche.moninter.analytics.SCREEN_REPORTS_DETAILS_CUSTOM
import com.intermarche.moninter.analytics.SCREEN_REPORTS_EMPTY
import com.intermarche.moninter.analytics.SCREEN_REPORTS_STANDART
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.domain.bilanconso.BilanConsoReports
import com.intermarche.moninter.domain.bilanconso.ReportsUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import timber.log.Timber

class BilanConsoReportsViewModelFactory(
    private val reportsUseCase: ReportsUseCase,
    private val storesManager: UserStoresManager,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return BilanConsoReportsViewModel(reportsUseCase, storesManager) as T
    }
}

class BilanConsoReportsViewModel(
    private val reportsUseCase: ReportsUseCase,
    storesManager: UserStoresManager,
) : BilanConsoBaseViewModel(reportsUseCase = reportsUseCase, storesManager = storesManager) {

    val tabsToDisplay = MutableLiveData<List<ReportsNavigationTabs>>()

    var currentReports: BilanConsoReports? = null

    private val tabsAvailable = arrayListOf<ReportsNavigationTabs>()
    val tabsVisible = ObservableBoolean(false)
    var currentTab = ReportsNavigationTabs.SCORE

    val scorePerso = ObservableBoolean(false)

    val centerPieClicked = MutableLiveData<Boolean>()
    val gaugeClicked = MutableLiveData<ReportsNavigationTabs>()

    fun onClickQuestionnaire() {
        trackingInteraction.value = Pair(
            if (scorePerso.get()) R.string.interaction_details_conso_pref_modify else R.string.interaction_details_conso_pref_fill,
            "",
        )
        livedataRedirection.value = SavingsRedirection.QUESTIONNAIRE
    }

    fun onClickShopping() {
        trackingInteraction.value = Pair(R.string.interaction_details_conso_shop, "")
        livedataRedirection.value = SavingsRedirection.SHOPPING
    }

    fun onClickCenterPie() {
        trackingInteraction.value = Pair(R.string.interaction_details_conso_piechart, "")
        centerPieClicked.value = scorePerso.get()
    }

    fun onClickGauge() {
        trackingInteraction.value = Pair(R.string.interaction_details_conso_axe_question, "")
        gaugeClicked.value = currentTab
    }

    override fun loadInfos() {
        if (hasDateChanged()) {
            tabsToDisplay.value = emptyList()
            getReportsRequestForDate(dateSelected.value)?.let { request ->
                disposable.add(
                    request
                        .doOnSubscribe {
                            emptyState.set(null)
                            detailsLoaded.set(false)
                        }
                        .doFinally {
                            detailsLoaded.set(true)
                        }
                        .subscribe({ report ->
                            currentReports = report
                            scorePerso.set(report.customScore)
                            if (!report.customScore) {
                                trackingScreen.postValue(SCREEN_REPORTS_DETAILS_CUSTOM)
                            }
                            if (report.reports.sumOf { it.reports.size } == 0) {
                                trackingScreen.postValue(SCREEN_REPORTS_DETAILS_0)
                            }
                            prepareTabs()
                        }, {
                            Timber.e(it)
                            emptyState.set(
                                EmptyStateViewModel(
                                    titleRes = it.toCommonErrorStringRes(),
                                    imageRes = R.drawable.img_warning_connect,
                                    actions = listOf(
                                        ActionViewModel(
                                            actionRes = R.string.retry,
                                            onClick = {
                                                lastDateRequested = null
                                                loadInfos()
                                            },
                                            isPrimary = true,
                                            overrideLayout = R.layout.bilan_conso_empty_state_primary_action,
                                        ),
                                    ),
                                ),
                            )
                        }),
                )
            }
            getEcommerceStatus()
        }
    }

    private fun prepareTabs() {
        currentReports?.let { report ->
            tabsAvailable.clear()
            ReportsNavigationTabs.values().forEach { tabToCheck ->
                report.reports.firstOrNull { it.type == tabToCheck.linkedTab }
                    ?.takeIf { it.reports.isNotEmpty() }?.let {
                        tabsAvailable.add(tabToCheck)
                    }
            }

            tabsToDisplay.value = tabsAvailable
            tabsVisible.set(tabsAvailable.size > 1)
            if (tabsAvailable.isNotEmpty()) {
                emptyState.set(null)
            } else {
                val listActions = if (isEcommerce.get()) {
                    listOf(
                        ActionViewModel(
                            actionRes = R.string.conso_mieux_reports_shopping,
                            onClick = { onClickShopping() },
                            isPrimary = true,
                            overrideLayout = R.layout.bilan_conso_empty_state_primary_action,
                        ),
                    )
                } else {
                    emptyList()
                }
                emptyState.set(
                    EmptyStateViewModel(
                        titleRes = R.string.conso_mieux_reports_empty_title,
                        infoRes = R.string.conso_mieux_reports_empty_message,
                        imageRes = R.drawable.ic_empty_piechart,
                        actions = listActions,
                    ),
                )
                trackingScreen.value = SCREEN_REPORTS_EMPTY
            }
        }
    }

    fun tabChanged(newTab: ReportsNavigationTabs?, tracking: String) {
        newTab?.let {
            if (newTab != currentTab) {
                trackingInteraction.value =
                    Pair(R.string.interaction_details_conso_axe, tracking.toSlugify())
                if (scorePerso.get()) {
                    trackingScreen.value = SCREEN_REPORTS_CUSTOM
                } else {
                    trackingScreen.value = SCREEN_REPORTS_STANDART
                }
            }
            currentTab = it
        }
    }

    fun hasDateChanged() = lastDateRequested != dateSelected.value
}

@Keep
enum class ReportsNavigationTabs(
    val linkedTab: BilanConsoReports.ReportType,
    val readableNameID: Int,
    val readableListNameID: Int,
    val pictoResid: Int,
    val subTextID: Int,
    val tabExplanation: ReportsNavigationTabExplanation,
) {
    SCORE(
        BilanConsoReports.ReportType.SCORE,
        R.string.conso_mieux_reports_tab_score,
        R.string.conso_mieux_reports_tab_bio_desc,
        0,
        0,
        ReportsNavigationTabExplanation.BIO_EXPLANATION_WORDINGS,
    ),
    BIO(
        BilanConsoReports.ReportType.BIO,
        R.string.conso_mieux_reports_tab_bio,
        R.string.conso_mieux_reports_tab_bio_desc,
        R.drawable.ic_gauge_bio,
        R.string.conso_mieux_reports_tab_bio_subtext,
        ReportsNavigationTabExplanation.BIO_EXPLANATION_WORDINGS,
    ),
    FRANCE(
        BilanConsoReports.ReportType.FRANCE,
        R.string.conso_mieux_reports_tab_france,
        R.string.conso_mieux_reports_tab_france_desc,
        R.drawable.ic_gauge_france,
        R.string.conso_mieux_reports_tab_france_subtext,
        ReportsNavigationTabExplanation.FRANCE_EXPLANATION_WORDINGS,
    ),
    ADDITIVES(
        BilanConsoReports.ReportType.ADDITIVES,
        R.string.conso_mieux_reports_tab_additives,
        R.string.conso_mieux_reports_tab_additives_desc,
        R.drawable.ic_gauge_additives,
        R.string.conso_mieux_reports_tab_additives_subtext,
        ReportsNavigationTabExplanation.ADDITIVES_EXPLANATION_WORDINGS,
    ),
    ENVIRONMENT(
        BilanConsoReports.ReportType.ENVIRONMENT,
        R.string.conso_mieux_reports_tab_environment,
        R.string.conso_mieux_reports_tab_environment_desc,
        R.drawable.ic_gauge_environment,
        R.string.conso_mieux_reports_tab_environment_subtext,
        ReportsNavigationTabExplanation.ENVIRONMENT_EXPLANATION_WORDINGS,
    ),
    ANIMAL(
        BilanConsoReports.ReportType.ANIMAL,
        R.string.conso_mieux_reports_tab_animal,
        R.string.conso_mieux_reports_tab_animal_desc,
        R.drawable.ic_gauge_animal,
        R.string.conso_mieux_reports_tab_animal_subtext,
        ReportsNavigationTabExplanation.ANIMAL_EXPLANATION_WORDINGS,
    ),
    FAIR(
        BilanConsoReports.ReportType.FAIR,
        R.string.conso_mieux_reports_tab_fair_trade,
        R.string.conso_mieux_reports_tab_fair_trade_desc,
        R.drawable.ic_gauge_fair,
        R.string.conso_mieux_reports_tab_fair_trade_subtext,
        ReportsNavigationTabExplanation.FAIR_EXPLANATION_WORDINGS,
    ),
}

enum class ReportsNavigationTabExplanation(
    val titleId: Int,
    val headerId: Int,
    val messageId: Int,
    val secondMessageId: Int,
) {
    FRANCE_EXPLANATION_WORDINGS(
        R.string.conso_mieux_reports_tab_france_dialog_title,
        R.string.conso_mieux_reports_tab_france_dialog_1_title,
        R.string.conso_mieux_reports_tab_france_dialog_1_message,
        R.string.conso_mieux_reports_tab_france_dialog_2_message,
    ),
    BIO_EXPLANATION_WORDINGS(
        R.string.conso_mieux_reports_tab_bio_dialog_title,
        R.string.conso_mieux_reports_tab_bio_dialog_1_title,
        R.string.conso_mieux_reports_tab_bio_dialog_1_message,
        R.string.conso_mieux_reports_tab_bio_dialog_2_message,
    ),
    ADDITIVES_EXPLANATION_WORDINGS(
        R.string.conso_mieux_reports_tab_additives_dialog_title,
        R.string.conso_mieux_reports_tab_additives_dialog_1_title,
        R.string.conso_mieux_reports_tab_additives_dialog_1_message,
        R.string.conso_mieux_reports_tab_additives_dialog_2_message,
    ),
    ENVIRONMENT_EXPLANATION_WORDINGS(
        R.string.conso_mieux_reports_tab_environment_dialog_title,
        R.string.conso_mieux_reports_tab_environment_dialog_1_title,
        R.string.conso_mieux_reports_tab_environment_dialog_1_message,
        R.string.conso_mieux_reports_tab_environment_dialog_2_message,
    ),
    ANIMAL_EXPLANATION_WORDINGS(
        R.string.conso_mieux_reports_tab_animal_dialog_title,
        R.string.conso_mieux_reports_tab_animal_dialog_1_title,
        R.string.conso_mieux_reports_tab_animal_dialog_1_message,
        R.string.conso_mieux_reports_tab_animal_dialog_2_message,
    ),
    FAIR_EXPLANATION_WORDINGS(
        R.string.conso_mieux_reports_tab_fair_trade_dialog_title,
        R.string.conso_mieux_reports_tab_fair_trade_dialog_1_title,
        R.string.conso_mieux_reports_tab_fair_trade_dialog_1_message,
        R.string.conso_mieux_reports_tab_fair_trade_dialog_2_message,
    ),
}
