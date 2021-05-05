package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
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
        livedataRedirection.value = SavingsRedirection.QUESTIONNAIRE
    }

    fun onClickShopping() {
        livedataRedirection.value = SavingsRedirection.SHOPPING
    }

    fun onClickCenterPie() {
        centerPieClicked.value = scorePerso.get()
    }

    override fun loadInfos() {
        detailsLoaded.set(false)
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
        computeScoreStatus()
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
                } else {
                    emptyStateVisibility.set(false)
                    ordersSorted.postValue(mapOrdersScore)
                    prepareDetailList(mapOrdersScore)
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
