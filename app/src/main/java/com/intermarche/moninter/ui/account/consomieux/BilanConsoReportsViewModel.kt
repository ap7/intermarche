package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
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
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.store.user.UserStoresManager
import timber.log.Timber

class BilanConsoReportsViewModelFactory(private val reportsUseCase: ReportsUseCase,
                                        private val storesManager: UserStoresManager) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return BilanConsoReportsViewModel(reportsUseCase, storesManager) as T
    }
}

class BilanConsoReportsViewModel(private val reportsUseCase: ReportsUseCase,
                                 storesManager: UserStoresManager) : BilanConsoBaseViewModel(reportsUseCase = reportsUseCase, storesManager = storesManager) {


    val centerPieClicked = MutableLiveData<Boolean>()
    val ordersSorted = MutableLiveData<List<Pair<ScoreLevel, Int>>>()
    val scoreSelectedList = ObservableArrayList<BilanConsoProductsScoreViewHolder>()
    var currentReports: BilanConsoReports? = null

    val scorePerso = ObservableBoolean(false)
    val emptyStateVisibility = ObservableBoolean(false)

    fun onClickQuestionnaire() {
        trackingInteraction.value = Pair(if (scorePerso.get()) R.string.interaction_details_conso_pref_modify else R.string.interaction_details_conso_pref_fill, "")
        livedataRedirection.value = SavingsRedirection.QUESTIONNAIRE
    }

    fun onClickShopping() {
        trackingInteraction.value = Pair(R.string.interaction_details_conso_shop, "")
        livedataRedirection.value = SavingsRedirection.SHOPPING
    }

    fun onClickCenterPie() {
        centerPieClicked.value = scorePerso.get()
    }

    override fun loadInfos() {
        detailsLoaded.set(false)
        computeScoreStatus()
        getReportsRequestForDate(dateSelected)?.let { request ->
            disposable.add(request
                    .doOnSubscribe {
                        scoreSelectedList.clear()
                    }
                    .subscribe({ report ->
                        currentReports = report
                        getScoreByType()

                    }, {
                        Timber.e(it)
                    }))
        }
        isEcommerce()
    }

    private fun computeScoreStatus() {
        disposable.add(reportsUseCase.getScoreStatus().subscribe({
            scorePerso.set(it)
        }, {
            Timber.e(it.toString())
        }))
    }

    private fun getScoreByType() {
        currentReports?.let { safeReport ->
            disposable.add(reportsUseCase.getMapByScoreAndProducts(safeReport).subscribe({ mapOrdersScore ->
                if (mapOrdersScore.isEmpty()) {
                    emptyStateVisibility.set(true)
                    trackingScreen.value = SCREEN_REPORTS_EMPTY
                } else {
                    emptyStateVisibility.set(false)
                    ordersSorted.postValue(mapOrdersScore)
                    prepareDetailList(mapOrdersScore)
                    if (scorePerso.get()) {
                        trackingScreen.value = SCREEN_REPORTS_CUSTOM
                    } else {
                        trackingScreen.value = SCREEN_REPORTS_STANDART
                    }
                }
                detailsLoaded.set(true)
            }, {

            }))
        }
    }

    private fun prepareDetailList(mapOrdersScore: List<Pair<ScoreLevel, Int>>) {
        mapOrdersScore.forEach {
            scoreSelectedList.add(BilanConsoProductsScoreViewHolder(it.second, it.first, false))
        }
    }

    fun getLayoutManager(context: Context) = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
}
