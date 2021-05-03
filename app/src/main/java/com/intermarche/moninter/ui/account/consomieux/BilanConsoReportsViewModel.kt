package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.bilanconso.BilanConsoReports
import com.intermarche.moninter.domain.bilanconso.ReportsUseCase
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Observable
import timber.log.Timber

class BilanConsoReportsViewModelFactory(private val reportsUseCase: ReportsUseCase,
                                        private val storesManager: UserStoresManager,
                                        private val userProfile: UserProfile,
                                        private val scoreLevelsRepository: ScoreLevelsRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return BilanConsoReportsViewModel(reportsUseCase, storesManager, userProfile, scoreLevelsRepository) as T
    }
}

class BilanConsoReportsViewModel(reportsUseCase: ReportsUseCase,
                                 private val storesManager: UserStoresManager,
                                 private val userProfile: UserProfile,
                                 private val scoreLevelsRepository: ScoreLevelsRepository) : BilanConsoBaseViewModel(reportsUseCase = reportsUseCase) {


    val centerPieClicked = MutableLiveData<Boolean>()
    val ordersSorted = MutableLiveData<HashMap<ScoreLevel, Int>>()
    val scoreSelectedList = ObservableArrayList<BilanConsoProductsScoreViewHolder>()
    var currentReports: BilanConsoReports? = null

    val emptyStateVisibility = ObservableBoolean(false)

    private val mapOrderQuantity: HashMap<ScoreLevel, Int> = HashMap()
    private val scoreLevels = arrayListOf<ScoreLevel>()

    fun onClickQuestionnaire() {
        livedataRedirection.value = SavingsRedirection.QUESTIONNAIRE
    }

    fun onClickShopping() {
        livedataRedirection.value = SavingsRedirection.SHOPPING
    }

    fun onClickCenterPie() {
        centerPieClicked.value = true
    }

    override fun loadInfos() {
        detailsLoaded.set(false)
        getReportsRequestForDate(dateSelected)?.let { request ->
            disposable.add(request
                    .doOnSubscribe {
                        mapOrderQuantity.clear()
                        scoreLevels.clear()
                        scoreSelectedList.clear()
                    }
                    .subscribe({ report ->
                        currentReports = report
                        getScoreByType()

                    }, {
                        Timber.e(it)
                    }))
        }
    }

    private fun getScoreByType() {
        disposable.add(scoreLevelsRepository.getScoreLevels()
                .flatMapObservable {
                    scoreLevels.addAll(it.reversed())
                    Observable.fromIterable(it.reversed())
                }
                .filter {
                    it.max != null && it.color != null && ((it.labelHeader != null))
                }
                .subscribe({
                    sortOrdersByScore(it)
                }, {
                    Timber.e("Error while fetching scores", it)
                }, {
                    if (mapOrderQuantity.isEmpty()) {
                        emptyStateVisibility.set(true)
                    } else {
                        emptyStateVisibility.set(false)
                        ordersSorted.postValue(mapOrderQuantity)
                        prepareDetailList()
                    }
                    detailsLoaded.set(true)
                }))
    }

    private fun prepareDetailList() {
        mapOrderQuantity.entries.sortedBy {
            it.value
        }.forEach {
            scoreSelectedList.add(BilanConsoProductsScoreViewHolder(it.value, it.key, false))
        }
        scoreSelectedList.sortBy {
            it.quantity
        }
        scoreSelectedList.reverse()
    }

    private fun sortOrdersByScore(score: ScoreLevel) {
        currentReports?.score?.firstOrNull {
            it.id == score.key
        }?.let {
            mapOrderQuantity[score] = it.totalQuantity
        }
    }

    fun getLayoutManager(context: Context) = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
}
