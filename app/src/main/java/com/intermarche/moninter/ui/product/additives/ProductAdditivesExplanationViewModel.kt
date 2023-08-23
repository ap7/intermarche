package com.intermarche.moninter.ui.product.additives

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.intermarche.moninter.domain.product.AdditiveDetail
import com.intermarche.moninter.domain.product.ScoreAdditiveLevel
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.details.Additive
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.functions.BiFunction
import timber.log.Timber

class ProductAdditivesExplanationViewModelFactory(
    private val scoreLevelsRepository: ScoreLevelsRepository,
    private val getProductDetailsInteractor: GetProductDetailsInteractor,
) {
    fun supply(additives: List<Additive>) = ProductAdditivesExplanationViewModel(
        additives,
        scoreLevelsRepository,
        getProductDetailsInteractor,
    )
}

class ProductAdditivesExplanationViewModel(
    private val additives: List<Additive>,
    private val scoreLevelsRepository: ScoreLevelsRepository,
    private val getProductDetailsInteractor: GetProductDetailsInteractor,
) : ViewModel() {

    val observableAdditives = ObservableArrayList<ProductAdditiveViewHolder>()
    var disposable = CompositeDisposable()

    val seeSourcesLiveData = MutableLiveData<AdditiveDetail>()

    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    fun clearDisposable() = disposable.dispose()

    fun getAllAdditivesDetails() {
        disposable.add(
            Single.zip(
                scoreLevelsRepository.getScoreAdditiveLevel(),
                getProductDetailsInteractor.getAdditiveDetails(additives.joinToString { it.key }),
                BiFunction<List<ScoreAdditiveLevel>, List<AdditiveDetail>, List<ProductAdditiveViewHolder>> { levelDetail, additiveDetail ->
                    additiveDetail.sortedBy {
                        it.level
                    }.mapIndexed { index, detail ->
                        ProductAdditiveViewHolder(
                            detail,
                            levelDetail.firstOrNull { it.key == detail.level?.key },
                            listenerAdditiveClick = ::onTileClicked,
                            listenerSeeSources = { detailTest ->
                                seeSourcesLiveData.value = detailTest
                                true
                            },
                            opened = index == 0,
                        )
                    }
                },
            )
                .observeOn(ItmSchedulers.mainThread())
                .subscribeOn(ItmSchedulers.io())
                .subscribe({
                    observableAdditives.addAll(it)
                }, {
                    Timber.e(it)
                }),
        )
    }

    private fun onTileClicked(detail: AdditiveDetail) {
        observableAdditives.forEach {
            if (it.additive.name?.code != detail.name?.code && it.isTileExpanded.get()) {
                it.refreshViewsStates()
            }
        }
    }

    fun getLayoutManager(context: Context) =
        LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)

    fun getDecorations(context: Context) =
        listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
}
