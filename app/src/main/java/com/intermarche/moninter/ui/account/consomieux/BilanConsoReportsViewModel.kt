package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import androidx.databinding.*
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_REPORTS_CUSTOM
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_REPORTS_EMPTY
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_REPORTS_STANDART
import com.intermarche.moninter.domain.bilanconso.BilanConsoReports
import com.intermarche.moninter.domain.bilanconso.ReportsUseCase
import com.intermarche.moninter.domain.bilanconso.getReportType
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import timber.log.Timber

class BilanConsoReportsViewModelFactory(private val reportsUseCase: ReportsUseCase,
                                        private val storesManager: UserStoresManager) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return BilanConsoReportsViewModel(reportsUseCase, storesManager) as T
    }
}

class BilanConsoReportsViewModel(private val reportsUseCase: ReportsUseCase,
                                 storesManager: UserStoresManager) : BilanConsoBaseViewModel(reportsUseCase = reportsUseCase, storesManager = storesManager) {

    val tabsToDisplay = MutableLiveData<List<ReportsNavigationTabs>>()
    val centerPieClicked = MutableLiveData<Boolean>()
    val ordersSorted = MutableLiveData<List<Pair<ScoreLevel, Int>>>()
    val scoreSelectedList = ObservableArrayList<AutobindedViewModel>()

    var currentReports: BilanConsoReports? = null
    var ordersByScore = listOf<Pair<ScoreLevel, Int>>()

    private val tabsAvailable = arrayListOf<ReportsNavigationTabs>()
    val tabsVisible = ObservableBoolean(false)
    var currentTab = ReportsNavigationTabs.SCORE

    val scorePerso = ObservableBoolean(false)
    var backgroundColorID = ObservableInt(R.color.grey_init_background)

    val pieChartVisible = ObservableBoolean(true)

    val gaugePercentGuideline = ObservableFloat(0f)
    val matchingGaugePercent = ObservableString("")
    val pictoGauge = ObservableInt(0)
    val subTextID = ObservableInt(0)

    val emptyState = ObservableField<EmptyStateViewModel>()

    fun onClickQuestionnaire() {
        trackingInteraction.value = Pair(if (scorePerso.get()) R.string.interaction_details_conso_pref_modify else R.string.interaction_details_conso_pref_fill, "")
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

    override fun loadInfos() {
        detailsLoaded.set(false)
        getReportsRequestForDate(dateSelected)?.let { request ->
            disposable.add(request
                    .doOnSubscribe {
                        scoreSelectedList.clear()
                        emptyState.set(null)
                    }
                    .subscribe({ report ->
                        currentReports = report
                        scorePerso.set(report.customScore)
                        prepareTabs()
                        getScoreByType()

                    }, {
                        Timber.e(it)
                        emptyState.set(EmptyStateViewModel(titleRes = it.toCommonErrorStringRes(), imageRes = R.drawable.img_warning_connect, actions = listOf(
                                ActionViewModel(actionRes = R.string.retry, onClick = { loadInfos() }, isPrimary = true, overrideLayout = R.layout.bilan_conso_empty_state_primary_action))))
                        detailsLoaded.set(true)
                    }))
        }
        isEcommerce()
    }

    private fun prepareTabs() {
        currentReports?.let { report ->
            tabsAvailable.clear()
            ReportsNavigationTabs.values().forEach { tabToCheck ->
                if (report.reports.any { it.type == tabToCheck.linkedTab }) {
                    tabsAvailable.add(tabToCheck)
                }
            }
            tabsToDisplay.value = tabsAvailable
            tabsVisible.set(tabsAvailable.size > 1 && FeatureFlippingConfig.isBilanConsoDetailsSectionsEnabled())
        }
    }

    fun tabChanged(newTab: ReportsNavigationTabs) {
        currentTab = newTab
        pieChartVisible.set(newTab == ReportsNavigationTabs.SCORE)
        prepareDetailList()
    }

    private fun getScoreByType() {
        currentReports?.let { safeReport ->
            disposable.add(reportsUseCase.getMapByScoreAndProducts(safeReport).subscribe({ mapOrdersScore ->
                if (mapOrdersScore.isEmpty()) {
                    tabChanged(ReportsNavigationTabs.SCORE)
                    val listActions = if (isEcommerce.get()) listOf(ActionViewModel(actionRes = R.string.conso_mieux_reports_shopping, onClick = { onClickShopping() }, isPrimary = true, overrideLayout = R.layout.bilan_conso_empty_state_primary_action)) else emptyList()
                    emptyState.set(EmptyStateViewModel(titleRes = R.string.conso_mieux_reports_empty_title, infoRes = R.string.conso_mieux_reports_empty_message,
                            imageRes = R.drawable.ic_empty_piechart, actions = listActions))
                    trackingScreen.value = SCREEN_REPORTS_EMPTY
                    backgroundColorID.set(R.color.white)
                } else {
                    emptyState.set(null)
                    ordersByScore = mapOrdersScore
                    ordersSorted.postValue(ordersByScore)
                    prepareDetailList()
                    backgroundColorID.set(R.color.grey_init_background)
                }
                detailsLoaded.set(true)
            }, {

            }))
        }
    }

    private fun prepareDetailList() {
        scoreSelectedList.clear()
        pictoGauge.set(currentTab.pictoResid)
        if (currentTab == ReportsNavigationTabs.SCORE) {
            ordersByScore.forEach {
                scoreSelectedList.add(BilanConsoProductsScoreViewHolder(it.second, it.first, false))
            }
        } else {
            subTextID.set(currentTab.subTextID)
            currentReports?.getReportType(currentTab.linkedTab)?.reports?.apply {
                sortedBy {
                    it.id != MATCH_KEY
                }.forEach {
                    scoreSelectedList.add(BilanConsoProductsGaugeViewHolder(it, currentTab))
                    if (it.id == MATCH_KEY) {
                        gaugePercentGuideline.set(1f - (it.value / 100).toFloat())
                        matchingGaugePercent.set(it.value.toInt().toString())
                    }
                }
            }
        }
        if (scorePerso.get()) {
            trackingScreen.value = SCREEN_REPORTS_CUSTOM
        } else {
            trackingScreen.value = SCREEN_REPORTS_STANDART
        }
    }

    fun getLayoutManager(context: Context) = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
}

enum class ReportsNavigationTabs(val linkedTab: BilanConsoReports.ReportType, val readableNameID: Int, val readableListNameID: Int, val pictoResid: Int, val subTextID: Int) {
    SCORE(BilanConsoReports.ReportType.SCORE, R.string.conso_mieux_reports_tab_score, R.string.conso_mieux_reports_tab_bio_desc, 0, 0),
    FRANCE(BilanConsoReports.ReportType.FRANCE, R.string.conso_mieux_reports_tab_france, R.string.conso_mieux_reports_tab_france_desc, R.drawable.ic_gauge_france, R.string.conso_mieux_reports_tab_france_subtext),
    BIO(BilanConsoReports.ReportType.BIO, R.string.conso_mieux_reports_tab_bio, R.string.conso_mieux_reports_tab_bio_desc, R.drawable.ic_gauge_bio, R.string.conso_mieux_reports_tab_bio_subtext),
    ENVIRONMENT(BilanConsoReports.ReportType.ENVIRONMENT, R.string.conso_mieux_reports_tab_environment, R.string.conso_mieux_reports_tab_environment_desc, 0, R.string.conso_mieux_reports_tab_environment_subtext),
    ANIMAL(BilanConsoReports.ReportType.ANIMAL, R.string.conso_mieux_reports_tab_animal, R.string.conso_mieux_reports_tab_animal_desc, 0, R.string.conso_mieux_reports_tab_animal_subtext),
    FAIR(BilanConsoReports.ReportType.FAIR, R.string.conso_mieux_reports_tab_fair_trade, R.string.conso_mieux_reports_tab_fair_trade_desc, 0, R.string.conso_mieux_reports_tab_fair_trade_subtext),
    ADDITIVES(BilanConsoReports.ReportType.ADDITIVES, R.string.conso_mieux_reports_tab_additives, R.string.conso_mieux_reports_tab_additives_desc, 0, R.string.conso_mieux_reports_tab_additives_subtext),
}
