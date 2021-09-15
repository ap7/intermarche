package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableFloat
import androidx.databinding.ObservableInt
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.bilanconso.BilanConsoReportEntry
import com.intermarche.moninter.domain.bilanconso.BilanConsoReports
import com.intermarche.moninter.domain.bilanconso.ReportsUseCase
import com.intermarche.moninter.domain.bilanconso.getReportType
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.home.view.HomeUniverseItemViewHolder
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.fromTimestampToDayMonthYear
import timber.log.Timber

class BilanConsoReportsFragmentViewModelFactory(private val reportsUseCase: ReportsUseCase,
                                                private val storesManager: UserStoresManager) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return BilanConsoReportsFragmentViewModel(reportsUseCase, storesManager) as T
    }
}

class BilanConsoReportsFragmentViewModel(private val reportsUseCase: ReportsUseCase,
                                         storesManager: UserStoresManager) : BilanConsoBaseViewModel(reportsUseCase = reportsUseCase, storesManager = storesManager) {

    val ordersSorted = MutableLiveData<List<Pair<ScoreLevel, BilanConsoReportEntry>>>()
    val scoreSelectedList = ObservableArrayList<AutobindedViewModel>()
    val scoreClicked = MutableLiveData<Pair<ScoreLevel, BilanConsoDateSelected>>()
    var currentReports: BilanConsoReports? = null
    var ordersByScore = listOf<Pair<ScoreLevel, BilanConsoReportEntry>>()

    var currentTab = ReportsNavigationTabs.SCORE

    val scorePerso = ObservableBoolean(false)
    var backgroundColorID = ObservableInt(R.color.grey_init_background)

    val pieChartVisible = ObservableBoolean(true)
    val updatedTextVisible = ObservableBoolean(false)
    val updatedTextValue = ObservableString("")

    val gaugePercentGuideline = ObservableFloat(0f)
    val matchingGaugePercent = ObservableString("")
    val pictoGauge = ObservableInt(0)
    val subTextID = ObservableInt(0)

    override fun loadInfos() {}

    fun updateData(reports: BilanConsoReports?) {
        currentReports = reports
        ordersSorted.value = listOf()
        scoreSelectedList.clear()
        this.currentReports?.let { safeReport ->
            scorePerso.set(safeReport.customScore)
            pieChartVisible.set(currentTab == ReportsNavigationTabs.SCORE)
            if (FeatureFlippingConfig.isBilanConsoDetailsUpdateEnabled()) {
                safeReport.updatedDate?.let {
                    updatedTextVisible.set(!safeReport.isUpToDate)
                    updatedTextValue.set(it.fromTimestampToDayMonthYear())
                }
            }
            if (currentTab == ReportsNavigationTabs.SCORE) {
                disposable.add(reportsUseCase.getMapByScoreAndProducts(safeReport).subscribe({ mapOrdersScore ->
                    if (mapOrdersScore.isEmpty()) {
                        backgroundColorID.set(R.color.white)
                    } else {
                        ordersByScore = mapOrdersScore
                        ordersSorted.postValue(ordersByScore)
                        prepareDetailList()
                        backgroundColorID.set(R.color.grey_init_background)
                    }
                }, {
                    Timber.e(it)
                }))
            } else {
                prepareDetailList()
                backgroundColorID.set(R.color.grey_init_background)
            }
        }
    }

    private fun prepareDetailList() {
        scoreSelectedList.clear()
        pictoGauge.set(currentTab.pictoResid)
        if (currentTab == ReportsNavigationTabs.SCORE) {
            ordersByScore.forEach {
                scoreSelectedList.add(BilanConsoProductsScoreViewHolder(it.second.totalQuantity, it.first, false))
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
    }

    fun getLayoutManager(context: Context) = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)


    fun onItemClick(model: AutobindedViewModel?) {
        (model as? BilanConsoProductsScoreViewHolder)?.let { item ->
            scoreClicked.value = Pair(item.scoreLevel, dateSelected.value
                    ?: BilanConsoDateSelected.CURRENT_MONTH)
        }
    }

    fun getReportEntryFromScoreLevel(scoreLevel: ScoreLevel): BilanConsoReportEntry? {
        return ordersSorted.value?.firstOrNull {
            it.first == scoreLevel
        }?.second
    }

}
