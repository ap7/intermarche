package com.intermarche.moninter.ui.product

import android.animation.ValueAnimator
import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableFloat
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

data class ProductInnitQualificationViewModel(
    var first: Boolean = false,
    val label: String,
    val pictoUrl: String,
    val isVisible: ObservableBoolean = ObservableBoolean(false),
    override val layout: Int = R.layout.product_innit_qualification_item,
    override val variable: Int = BR.model,
) : AutobindedViewModel

class ProductInnitExpendQualificationViewModel(
    val totalNumberQualification: Int,
    val onClickListener: (Boolean) -> Unit,
    override val layout: Int = R.layout.product_innit_qualification_expand_item,
    override val variable: Int = BR.model,
) : AutobindedViewModel {
    val isExpend = ObservableBoolean(false).apply {
        this.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                val arrowAnimation =
                    ValueAnimator.ofFloat(
                        rotationArrow.get(),
                        if (this@apply.get()) ROTATION_270 else ROTATION_90,
                    )
                arrowAnimation.addUpdateListener { valueAnimator ->
                    (valueAnimator.animatedValue as? Float)?.let {
                        rotationArrow.set(it)
                    }
                }
                arrowAnimation.start()
            }
        })
    }

    val rotationArrow = ObservableFloat(90F)

    fun onClick() {
        isExpend.set(!isExpend.get())
        onClickListener.invoke(isExpend.get())
    }
}

private const val ROTATION_270 = 270F
private const val ROTATION_90 = 90F
