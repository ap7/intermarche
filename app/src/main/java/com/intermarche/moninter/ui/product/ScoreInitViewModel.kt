package com.intermarche.moninter.ui.product

import android.content.Context
import android.graphics.Color
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import androidx.databinding.ObservableField
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.details.ProductScoreInit
import com.intermarche.moninter.ui.product.ScoreInitViewModel.Companion.getScoreInitRangeByScore
import com.intermarche.moninter.utils.go

class ScoreInitViewModel(val productScoreInit: ProductScoreInit, private val transitionCallback: (() -> Unit)?) {
    companion object {
        val scoreInitRanges = listOf(
                ScoreInitRange(R.color.red_init, 20.0F, 0.0F, R.drawable.ic_smiley_red_dark),
                ScoreInitRange(R.color.orange_dark_init, 40.0F, 20.0F, R.drawable.ic_smiley_orange_dark),
                ScoreInitRange(R.color.orange_light_init, 60.0F, 40.0F, R.drawable.ic_smiley_orange_light),
                ScoreInitRange(R.color.green_light_init, 80.0F, 60.0F, R.drawable.ic_smiley_green_light),
                ScoreInitRange(R.color.green_dark_init, 100.01F, 80.0F, R.drawable.ic_smiley_green_dark)
        )

        fun getScoreInitRangeByScore(score: Float?): ScoreInitRange? {
            return score?.let {
                scoreInitRanges.firstOrNull { score >= it.min && score < it.max }
            }

        }
    }

    val isExpanded: ObservableField<Boolean> = ObservableField(false)
    val score: Float = productScoreInit.score / 100
    val scoreFormatted: ObservableField<String> = ObservableField(productScoreInit.formattedScore())
    val label: ObservableField<String> = ObservableField(productScoreInit.label ?: "")
    fun onScoreHeaderClicked() {
        transitionCallback?.invoke()
        isExpanded.set(isExpanded.get() != true)
    }

    fun getBarsColors(): IntArray {
        return scoreInitRanges.map { it.color }.toIntArray()
    }

}

fun ProductScoreInit.formattedScore() = this.score.toInt().toString()

@BindingAdapter("resolveSmileyInit")
fun loadSmileyInit(view: ImageView, productScoreInit: ProductScoreInit?) {
    val scoreInitRangeSmiley = getScoreInitRangeByScore(productScoreInit?.score)?.smiley
    Glide.with(view).load(productScoreInit?.picto
                                  ?: scoreInitRangeSmiley).apply(RequestOptions().apply {
        this.error(scoreInitRangeSmiley?.let {
            ContextCompat.getDrawable(view.context, it)
        })
    }).into(view)

}

@BindingAdapter("resolveScoreTextColor")
fun setScoreTextViewColor(textView: TextView, productScoreInit: ProductScoreInit?) {
    val scoreColor = productScoreInit?.getScoreColor(textView.context)
            ?: ContextCompat.getColor(textView.context, R.color.black)

    textView.setTextColor(scoreColor)
}

@BindingAdapter("resolveScoreBorderColor")
fun setScoreBorderColor(view: View, productScoreInit: ProductScoreInit?) {
    productScoreInit?.getScoreColor(view.context)
            ?.let {
                view.setBackgroundColor(it)
            } ?: view.go()
}

fun ProductScoreInit?.getScoreColor(context: Context): Int? {
    val scoreInitRangeColor = getScoreInitRangeByScore(this?.score)?.color
    return scoreInitRangeColor?.let {
        ContextCompat.getColor(context, it)
    }
}

data class ScoreInitRange(val color: Int, val max: Float, val min: Float, val smiley: Int)
