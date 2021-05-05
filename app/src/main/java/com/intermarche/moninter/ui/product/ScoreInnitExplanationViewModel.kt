package com.intermarche.moninter.ui.product

import android.graphics.Color
import androidx.databinding.ObservableArrayList
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.isAvoidableLevel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable

class InnitExplanationViewModelFactory(private val scoreLevelsRepository: ScoreLevelsRepository) {
    fun supply(nutrition: Boolean, customScore: Boolean, bilanConso: Boolean) = if (!nutrition) ScoreInnitExplanationViewModel(scoreLevelsRepository, customScore, bilanConso) else NutritionInnitExplanationViewModel(scoreLevelsRepository)
}

abstract class InnitExplanationViewModel(private val scoreLevelsRepository: ScoreLevelsRepository) : ViewModel() {
    val compositeDisposable = CompositeDisposable()
    val closeDialogClicked = MutableLiveData<Boolean>()
    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    fun onCloseDialogClicked() {
        closeDialogClicked.value = true
    }
}



class ScoreInnitExplanationViewModel(private val scoreLevelsRepository: ScoreLevelsRepository, val customScore: Boolean, val bilanConso: Boolean = false) : InnitExplanationViewModel(scoreLevelsRepository) {
    val levels: ObservableArrayList<AutobindedViewModel> = ObservableArrayList()


    init {
        compositeDisposable.add(scoreLevelsRepository.getScoreLevels()
                                        .flatMapObservable {
                                            Observable.fromIterable(it.reversed())
                                        }
                                        .filter {
                                            it.max != null && it.color != null &&
                                                    ((it.min != null && it.labelHeader != null) ||
                                                            (customScore && it.isAvoidableLevel()))
                                        }
                                        .map {
                                            if (customScore && it.isAvoidableLevel()) {
                                                ScoreInnitExplanationLevelAvoidViewHolder(color = Color.parseColor(it.color),label = it.labelHeader?:"")
                                            } else {
                                                ScoreInnitExplanationLevelViewModel(it.min.toString(), it.max.toString(), color = Color.parseColor(it.color), label = it.labelHeader
                                                        ?: "")
                                            }
                                        }
                                        .doOnSubscribe {
                                            levels.clear()
                                        }
                                        .subscribe({
                                                       levels.add(it)
                                                   }, {

                                                   }))
    }

    fun getTitleDialog() = if (bilanConso) R.string.score_innit_explanation_bilan_header else R.string.score_innit_know_more_title

    fun getWhatIsScoreText() = if (customScore) R.string.score_innit_custom_know_more_desc_1 else R.string.score_innit_standard_know_more_desc_1

    fun getColorText() = if (customScore) R.string.score_innit_custom_know_more_desc_2 else R.string.score_innit_standard_know_more_desc_2

    fun getExplanationText() = if (customScore) R.string.score_innit_custom_know_more_desc_3 else R.string.score_innit_standard_know_more_desc_3

}

class NutritionInnitExplanationViewModel(private val scoreLevelsRepository: ScoreLevelsRepository) : InnitExplanationViewModel(scoreLevelsRepository) {
    val levels: ObservableArrayList<NutritionInnitExplanationLevelViewModel> = ObservableArrayList()

    init {
        compositeDisposable.add(scoreLevelsRepository.getScoreNutritionInitLevel()
                                        .flatMapObservable {
                                            Observable.fromIterable(it.reversed())
                                        }
                                        .filter {
                                            it.color != null && it.labelHeader != null
                                        }
                                        .map {
                                            NutritionInnitExplanationLevelViewModel(Color.parseColor(it.color), it.labelHeader
                                                    ?: "", it.labelDescription ?: "")

                                        }
                                        .doOnSubscribe { levels.clear() }
                                        .subscribe({
                                                       levels.add(it)
                                                   }, {

                                                   }))
    }


}

class ScoreInnitExplanationLevelViewModel(val min: String, val max: String, val label: String, val color: Int, override val layout: Int = R.layout.score_level_explanation_item,
                                          override val variable: Int = BR.model) : AutobindedViewModel

class ScoreInnitExplanationLevelAvoidViewHolder(val color: Int, val label: String, override val layout: Int = R.layout.score_level_explanation_avoid_item,
                                          override val variable: Int = BR.model) : AutobindedViewModel

class NutritionInnitExplanationLevelViewModel(val color: Int, val label: String, val description: String, override val layout: Int = R.layout.nutrition_level_explanation_item,
                                              override val variable: Int = BR.model) : AutobindedViewModel
