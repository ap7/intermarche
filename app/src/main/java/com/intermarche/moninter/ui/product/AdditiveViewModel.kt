package com.intermarche.moninter.ui.product

import android.animation.ValueAnimator
import android.graphics.Color
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableFloat
import androidx.databinding.ObservableInt
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.ScoreAdditiveLevel
import com.intermarche.moninter.domain.product.details.Additive
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class AdditiveViewModel(
    private val scoreAdditiveLevel: ScoreAdditiveLevel,
    private val additives: List<Additive>,
    override val layout: Int = R.layout.product_additive_item,
    override val variable: Int = BR.model,
    private val onClicked: (() -> Unit)?,
) : AutobindedViewModel {

    val count: ObservableInt = ObservableInt(additives.size)
    val label: ObservableString = ObservableString(
        if (additives.size > 1) {
            scoreAdditiveLevel.labelHeaderPlural
                ?: scoreAdditiveLevel.labelHeader ?: ""
        } else {
            scoreAdditiveLevel.labelHeader ?: ""
        },
    )
    val color = Color.parseColor(scoreAdditiveLevel.color)
    val description: ObservableField<String?> = ObservableField(scoreAdditiveLevel.labelDescription)
    val hasDescription: ObservableBoolean =
        ObservableBoolean(!scoreAdditiveLevel.labelDescription.isNullOrBlank())
    val additiveNames: ObservableString =
        ObservableString(additives.joinToString(separator = ", ") { it.name })
    val rotationArrow: ObservableFloat = ObservableFloat(0F)
    val isExpanded: ObservableBoolean = ObservableBoolean(false)
    fun onClick() {
        onClicked?.invoke()
        isExpanded.set(!isExpanded.get())
        ValueAnimator.ofFloat(
            if (isExpanded.get()) rotationArrow.get() else 180F,
            if (isExpanded.get()) 180F else 0F,
        )
            .apply {
                addUpdateListener {
                    val value = it.animatedValue
                    if (value is Float) {
                        rotationArrow.set(value)
                    }
                }
                start()
            }
    }
}

class NoneAdditiveViewModel(
    override val layout: Int = R.layout.product_additive_none_item,
    override val variable: Int = BR.model,
) : AutobindedViewModel
