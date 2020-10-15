package com.intermarche.moninter.ui.product

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.databinding.BindingAdapter
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import com.bumptech.glide.Glide
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.product.ScoreAdditiveLevel
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.details.Additive
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.domain.product.details.SCORE_INNIT_TYPE
import com.intermarche.moninter.domain.product.details.SCORE_INNIT_TYPE.CUSTOM
import com.intermarche.moninter.domain.product.details.SCORE_INNIT_TYPE.STANDARD
import com.intermarche.moninter.ui.product.ScoreInnitViewModel.Companion.scoreInnitCDNUrl
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.databinding.setStroke
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.isNullOrEmpty
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import timber.log.Timber


class ScoreInnitViewModel(val productScoreInnit: ProductScoreInnit,val scoreInnitType: SCORE_INNIT_TYPE, private val explanationClicked: (() -> Unit)?, val goToSmartConsoPreferences :(() -> Unit)?,private val onAdditiveClicked: (() -> Unit)?, private val scoreLevelsRepository: ScoreLevelsRepository, val userSession: UserSession) {
    companion object {
        const val scoreInnitCDNUrl: String = "https://cdn.intermarche.com/pastilles"
        const val bioInnit: String = "https://cdn.intermarche.com/pictos/BIO.png"
    }

    val isExpanded: ObservableField<Boolean> = ObservableField(true)
    val score: Float = productScoreInnit.score / 100
    val scoreFormatted: ObservableField<String> = ObservableField(productScoreInnit.formattedScore())
    val label: ObservableField<String> = ObservableField(productScoreInnit.scoreLevel?.labelHeader
                                                                 ?: "")
    val barsColors: ObservableField<IntArray> = ObservableField()
    val indicatorColor: ObservableField<Int?> = ObservableField()

    val avoidablesVisibility :ObservableBoolean = ObservableBoolean(false)
    val avoidables: ObservableField<String> = ObservableField("").apply {
        addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: androidx.databinding.Observable?, propertyId: Int) {
                avoidablesVisibility.set(this@apply.get()?.isNotBlank()?:false)
            }
        })
    }

    fun onScoreExplanationClicked() {
        explanationClicked?.invoke()
    }

    fun goToSmartConsoPreferencesClicked(){
        goToSmartConsoPreferences?.invoke()
    }
    private var labelDescription: String
    val additiveViewModels: ObservableArrayList<AutobindedViewModel> = ObservableArrayList<AutobindedViewModel>()

    init {
        setBarsColors()
        labelDescription = productScoreInnit.scoreLevel?.labelDescription ?: ""
        setAdditives()
        setAvoidables()

    }

    private fun setAvoidables(){
        if (scoreInnitType==CUSTOM) {
            productScoreInnit.avoidables?.let { keys ->
                if (keys.isNotEmpty()) {
                    scoreLevelsRepository.getLabelsByKey(keys=keys,sorted = false)
                            .subscribeOn(Schedulers.io())
                            .map { list ->
                                list.map { it.display }.joinToString(", ")
                            }
                            .observeOn(AndroidSchedulers.mainThread())
                            .subscribe({
                                           avoidables.set(it)
                                       },{
                                           Timber.e(it.toString())
                                           avoidables.set("")
                                       })
                }
            }
        }else{
            avoidables.set("")
        }

    }
    @SuppressLint("CheckResult")
    fun setAdditives() {
        if (!productScoreInnit.additives.isNullOrEmpty()) {
            scoreLevelsRepository.getScoreAdditiveLevel()
                    .flatMapObservable {
                        return@flatMapObservable Observable.fromIterable(it)
                    }
                    .map { scoreAdditiveLevel ->
                        Pair<ScoreAdditiveLevel, List<Additive>>(scoreAdditiveLevel, productScoreInnit.additives.filter { it.rating.key == scoreAdditiveLevel.key })
                    }

                    .filter { !it.second.isNullOrEmpty() }
                    .map {
                        AdditiveViewModel(it.first, it.second, onClicked = onAdditiveClicked)
                    }
                    .doOnSubscribe {
                        additiveViewModels.clear()
                    }
                    .subscribe({
                                   additiveViewModels.add(it)
                               }, {

                               }, {
                                   if (additiveViewModels.isEmpty()) {
                                       additiveViewModels.add(NoneAdditiveViewModel())
                                   }
                               })
        } else {
            additiveViewModels.clear()
            additiveViewModels.add(NoneAdditiveViewModel())

        }
    }

    @SuppressLint("CheckResult")
    fun setBarsColors() {
        scoreLevelsRepository.getScoreLevels()
                .map { list ->
                    list.mapNotNull { it.color }
                            .map { Color.parseColor(it) }
                }
                .map {
                    it.toIntArray()
                }
                .subscribe({
                               barsColors.set(it)
                               indicatorColor.set(productScoreInnit.getScoreColor())
                           }, {
                               Timber.e(it.toString())
                           })
    }


}

fun ProductScoreInnit.formattedScore() = "${this.score.toInt()}"


@BindingAdapter("resolveSmileyInit")
fun loadSmileyInit(view: ImageView, productScoreInnit: ProductScoreInnit?) {
    productScoreInnit?.let {
        Glide.with(view).load("$scoreInnitCDNUrl/${it.keyRating}.png").into(view)
    }
}

@BindingAdapter("resolveInnitBackgroundColor")
fun setInnitBackgroundColor(view: ImageView, productScoreInit: ProductScoreInnit?) {
    val background = view.background
    val color = productScoreInit?.getScoreColor()
            ?: ContextCompat.getColor(view.context, R.color.grey_text)
    if (background is GradientDrawable) {
        background.setColor(color)
    }
}

@BindingAdapter("resolveScoreTextColor")
fun setScoreTextViewColor(textView: TextView, productScoreInnit: ProductScoreInnit?) {
    val scoreColor = productScoreInnit?.getScoreColor()
            ?: ContextCompat.getColor(textView.context, R.color.black)
    textView.setTextColor(scoreColor)
}

@BindingAdapter("resolveScoreBorderColor")
fun setScoreBorderColor(view: View, productScoreInnit: ProductScoreInnit?) {
    productScoreInnit?.getScoreColor()
            ?.let {
                view.setBackgroundColor(it)
            } ?: view.go()
}

@BindingAdapter("resolveScoreStrokeColor")
fun setScoreStrokeColor(view: View, productScoreInnit: ProductScoreInnit?) {
    productScoreInnit?.getScoreColor()?.let { color ->
        setStroke(view, color)
    }
}

@BindingAdapter("resolveScoreSolidColor")
fun setScoreSolidColor(view: ImageView, productScoreInnit: ProductScoreInnit?) {
    productScoreInnit?.getScoreColor()?.let { color ->
        ImageViewCompat.setImageTintList(view, ColorStateList.valueOf(color))
    }
}

@BindingAdapter("setImageViewTintColorFromScore")
fun setImageViewTintColorFromScore(view: ImageView, color: Int?) {
    color?.let { safeColor ->
        ImageViewCompat.setImageTintList(view, ColorStateList.valueOf(safeColor))
    }
}

fun ProductScoreInnit?.getScoreColor(): Int? {
    return this?.scoreLevel?.color?.let {
        Color.parseColor(it)
    }
}

