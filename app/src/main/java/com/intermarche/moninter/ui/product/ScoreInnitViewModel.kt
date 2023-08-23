package com.intermarche.moninter.ui.product

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.ImageViewCompat
import androidx.databinding.BindingAdapter
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableFloat
import com.bumptech.glide.Glide
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.product.QualityLabel
import com.intermarche.moninter.domain.product.ScoreAdditiveLevel
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.SortTypeLabels.ALPHABETIC
import com.intermarche.moninter.domain.product.SortTypeLabels.ORDER
import com.intermarche.moninter.domain.product.details.Additive
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.domain.product.details.ScoreInnitType
import com.intermarche.moninter.domain.product.details.ScoreInnitType.CUSTOM
import com.intermarche.moninter.domain.product.details.getEcoScoreImage
import com.intermarche.moninter.domain.product.details.getEcoScoreSmallImage
import com.intermarche.moninter.domain.product.details.isAvoidableScore
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.tools.wording.WordingService
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.databinding.setStroke
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.isNullOrEmpty
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import timber.log.Timber
import kotlin.math.roundToInt

@Suppress("LongParameterList", "TooManyFunctions")
class ScoreInnitViewModel(
    val productScoreInnit: ProductScoreInnit,
    val scoreInnitType: ScoreInnitType,
    private val explanationInnitClicked: (() -> Unit)?,
    private val explanationEcoscoreClicked: (() -> Unit)?,
    val goToSmartConsoPreferences: (() -> Unit)?,
    private val onAdditiveClicked: (() -> Unit)?,
    private val scoreLevelsRepository: ScoreLevelsRepository,
    val userSession: UserSession,
    private val goToPreferencesNutritionInnit: (() -> Unit)?,
    private val goToAdditivesExplanation: (() -> Unit)?,
    private val tagManager: TagManager,
) {
    companion object {
        const val bioInnit: String = "${BuildConfig.CDN_URL}BIO.png"
        const val intialQualificationToShow = 3
    }

    val isExpanded: ObservableField<Boolean> = ObservableField(true)
    val score: ObservableFloat = ObservableFloat(productScoreInnit.score / 100)
    val scoreFormatted: ObservableField<String> =
        ObservableField(productScoreInnit.formattedScore())
    val label: ObservableField<String> = ObservableField(
        productScoreInnit.scoreLevel?.labelHeader
            ?: "",
    )
    val barsColors: ObservableField<IntArray> = ObservableField()
    val indicatorColor: ObservableField<Int?> = ObservableField()

    val ecoScoreSmallImageUrl: ObservableString =
        ObservableString("${BuildConfig.CDN_URL}${productScoreInnit.getEcoScoreSmallImage()}")
    val ecoScoreImageUrl: ObservableString =
        ObservableString("${BuildConfig.CDN_URL}${productScoreInnit.getEcoScoreImage()}")
    val ecoScoreVisibility: ObservableBoolean =
        ObservableBoolean(productScoreInnit.ecoScore?.firstOrNull()?.isLetter() ?: false)
    val avoidablesVisibility: ObservableBoolean = ObservableBoolean(false)
    val avoidables: ObservableField<String> = ObservableField("").apply {
        addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(
                sender: androidx.databinding.Observable?,
                propertyId: Int,
            ) {
                avoidablesVisibility.set(this@apply.get()?.isNotBlank() ?: false)
            }
        })
    }

    fun isAvoidableScore() = productScoreInnit.isAvoidableScore()

    fun onScoreInnitExplanationClicked() {
        explanationInnitClicked?.invoke()
    }

    fun onEcoscoreExplanationClicked() {
        explanationEcoscoreClicked?.invoke()
    }

    fun goToSmartConsoPreferencesClicked(view: View?) {
        view?.context?.let {
            tagManager.tagEvent(
                appellant = it.getString(R.string.interaction_more_info_innit),
                eventLabel = it.getString(
                    R.string.interaction_score_innit_perso_score_product_detail,
                ),
            )
        }
        goToSmartConsoPreferences?.invoke()
    }

    fun goToAdditivesExplanation() {
        goToAdditivesExplanation?.invoke()
    }

    private var labelDescription: String
    val additiveViewModels: ObservableArrayList<AutobindedViewModel> = ObservableArrayList()
    val qualificationViewModels: ObservableArrayList<AutobindedViewModel> = ObservableArrayList()

    init {
        setBarsColors()
        labelDescription = productScoreInnit.scoreLevel?.labelDescription ?: ""
        setAdditives()
        setAvoidables()
        setProductInnitQualification()
    }

    private fun setProductInnitQualification() {
        if (scoreInnitType == CUSTOM) {
            productScoreInnit.productInnitQualifications?.let { qualifcations ->
                if (qualifcations.isNotEmpty()) {
                    scoreLevelsRepository.getLabelsByKey(
                        qualifcations.map { it.key }.toIntArray(),
                        sortTypeLabels = ORDER,
                    )
                        .subscribeOn(Schedulers.io())
                        .flatMapObservable {
                            Observable.fromIterable(
                                it.mapIndexed { index: Int, innitLabel: QualityLabel ->
                                    val display: String =
                                        qualifcations.firstOrNull { item -> innitLabel.key == item.key }?.details?.let { details ->
                                            if (details.isNotBlank()) {
                                                String.format(
                                                    WordingService.getStringByName(
                                                        innitLabel.display,
                                                    ) ?: "",
                                                    details,
                                                )
                                            } else {
                                                ""
                                            }
                                        } ?: innitLabel.display
                                    ProductInnitQualificationViewModel(
                                        label = display,
                                        pictoUrl = "${BuildConfig.CDN_URL}${innitLabel.picto}.png",
                                        first = index == 0,
                                    ).apply {
                                        isVisible.set(index < intialQualificationToShow)
                                    }
                                },
                            )
                        }
                        .filter {
                            it.label.isNotBlank()
                        }
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                            {
                                qualificationViewModels.add(it)
                            },
                            {
                                Timber.e(it.toString())
                            },
                            {
                                if (qualificationViewModels.size > intialQualificationToShow) {
                                    qualificationViewModels.add(
                                        ProductInnitExpendQualificationViewModel(
                                            totalNumberQualification = qualificationViewModels.size,
                                            onClickListener = { isExpanded ->
                                                if (isExpanded) {
                                                    qualificationViewModels.filterIsInstance<ProductInnitQualificationViewModel>()
                                                        .forEach { itemViewModel ->
                                                            itemViewModel.isVisible.set(true)
                                                        }
                                                } else {
                                                    qualificationViewModels.filterIsInstance<ProductInnitQualificationViewModel>()
                                                        .forEachIndexed { index, itemViewModel ->
                                                            itemViewModel.isVisible.set(
                                                                index < intialQualificationToShow,
                                                            )
                                                        }
                                                }
                                            },
                                        ),
                                    )
                                }
                            },
                        )
                }
            }
        }
    }

    fun hasAdditives() = productScoreInnit.additives?.isNotEmpty() ?: false

    private fun setAvoidables() {
        if (scoreInnitType == CUSTOM) {
            productScoreInnit.avoidables?.map { it.key }?.toIntArray()?.let { keys ->
                if (keys.isNotEmpty()) {
                    scoreLevelsRepository.getLabelsByKey(keys = keys, sortTypeLabels = ALPHABETIC)
                        .subscribeOn(Schedulers.io())
                        .map { list ->
                            list.joinToString(", ") { it.display }
                        }
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe({
                            avoidables.set(it)
                        }, {
                            Timber.e(it.toString())
                            avoidables.set("")
                        })
                }
            }
        } else {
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
                    Pair<ScoreAdditiveLevel, List<Additive>>(
                        scoreAdditiveLevel,
                        productScoreInnit.additives.filter { it.rating.key == scoreAdditiveLevel.key },
                    )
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
                list.filter {
                    val max = it.max ?: -1
                    max > 0
                }.mapNotNull { it.color }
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

    fun onScoreInnitClicked(view: View): Boolean {
        return if (BuildConfig.DEBUG) {
            goToPreferencesNutritionInnit?.invoke()
            true
        } else {
            false
        }
    }
}

fun ProductScoreInnit.formattedScore() = "${score.roundToInt()}"

@BindingAdapter("resolveSmileyInit")
fun loadSmileyInit(view: ImageView, productScoreInnit: ProductScoreInnit?) {
    productScoreInnit?.let {
        Glide.with(view).load("${BuildConfig.CDN_URL}${it.keyRating}.png").into(view)
    }
}

@BindingAdapter("resolveInnitBackgroundColor")
fun setInnitBackgroundColor(view: ImageView, productScoreInit: ProductScoreInnit?) {
    val background = view.background
    val color = productScoreInit?.getScoreColor()
        ?: ContextCompat.getColor(view.context, R.color.grey500)
    if (background is GradientDrawable) {
        background.setColor(color)
    }
}

@BindingAdapter("resolveScoreTextColor")
fun setScoreTextViewColor(textView: TextView, productScoreInnit: ProductScoreInnit?) {
    val scoreColor = productScoreInnit?.getScoreColor()
        ?: ContextCompat.getColor(textView.context, R.color.default_text_color)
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

@BindingAdapter("colorIndicator")
fun setColorIndicator(view: ImageView, color: Int?) {
    view.context?.let { context ->
        (
            ResourcesCompat.getDrawable(
                context.resources,
                R.drawable.innit_gauge_indicator,
                null,
            ) as? LayerDrawable
            )?.apply {
            color?.let {
                (this.findDrawableByLayerId(R.id.init_indicator_color) as? GradientDrawable)?.setColor(
                    color,
                )
                view.setImageDrawable(this)
            }
        }
    }
}

fun ProductScoreInnit?.getScoreColor(): Int? {
    return this?.scoreLevel?.color?.let {
        Color.parseColor(it)
    }
}
