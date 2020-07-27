package com.intermarche.moninter.ui.product

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import androidx.databinding.ObservableField
import com.bumptech.glide.Glide
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.details.ProductScoreInit
import com.intermarche.moninter.ui.product.ScoreInitViewModel.Companion.scoreInitCDNUrl
import com.intermarche.moninter.utils.go
import timber.log.Timber

class ScoreInitViewModel(val productScoreInit: ProductScoreInit, private val transitionCallback: (() -> Unit)?, private val scoreLevelsRepository: ScoreLevelsRepository) {
    companion object {
        const val scoreInitCDNUrl: String = "https://storage.googleapis.com/stime-red-prod-cdn/smileys"
    }

    val isExpanded: ObservableField<Boolean> = ObservableField(false)
    val score: Float = productScoreInit.score / 100
    val scoreFormatted: ObservableField<String> = ObservableField(productScoreInit.formattedScore())
    val label: ObservableField<String> = ObservableField(productScoreInit.scoreLevel?.labelHeader
                                                                 ?: "")
    val barsColors: ObservableField<IntArray> = ObservableField()

    fun onScoreHeaderClicked() {
        transitionCallback?.invoke()
        isExpanded.set(isExpanded.get() != true)
    }

    var labelDescription: String

    init {
        setBarsColors()
        labelDescription = productScoreInit.scoreLevel?.labelDescription ?: ""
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
                           }, {
                               Timber.e(it.toString())
                           })
    }


}

fun ProductScoreInit.formattedScore() = this.score.toInt().toString()

@BindingAdapter("resolveSmileyInit")
fun loadSmileyInit(view: ImageView, productScoreInit: ProductScoreInit?) {
    productScoreInit?.let {
        Glide.with(view).load("$scoreInitCDNUrl/${it.keyRating}.png").into(view)
    }
}

@BindingAdapter("resolveScoreTextColor")
fun setScoreTextViewColor(textView: TextView, productScoreInit: ProductScoreInit?) {
    val scoreColor = productScoreInit?.getScoreColor()
            ?: ContextCompat.getColor(textView.context, R.color.black)
    textView.setTextColor(scoreColor)
}

@BindingAdapter("resolveScoreBorderColor")
fun setScoreBorderColor(view: View, productScoreInit: ProductScoreInit?) {
    productScoreInit?.getScoreColor()
            ?.let {
                view.setBackgroundColor(it)
            } ?: view.go()
}

fun ProductScoreInit?.getScoreColor(): Int? {
    return this?.scoreLevel?.color?.let {
        Color.parseColor(it)
    }
}

