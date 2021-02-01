package com.intermarche.moninter.ui.widget

import android.view.View
import androidx.lifecycle.LiveData
import androidx.lifecycle.Transformations

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.utils.PriceFormatter
import java.util.*

class CartFooterViewModel(
        price: LiveData<Double>,
        val count: LiveData<Int>,
        savings: LiveData<Double>,
        // Should be a val. Call binding.executePendingBindings if it updated.
        var nextTextId: Int = R.string.next,
        val isValid: LiveData<Boolean>,
        val isLoading: LiveData<Boolean>,
        var clickAction: (() -> Unit)?
) {
    val price: LiveData<String> = Transformations.map(price) {
        PriceFormatter.format(Locale.getDefault(), currency, it)
    }
    val isSavingsVisible = Transformations.map(savings) { it > 0.0 }
    val savings = Transformations.map(savings) {
        PriceFormatter.format(Locale.getDefault(), currency, it)
    }

    fun onClickNext(view: View?) {
        if (isLoading.value == false && isValid.value == true) {
            clickAction?.invoke()
        }
    }
}
