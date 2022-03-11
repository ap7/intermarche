package com.intermarche.moninter.ui.widget

import android.view.View
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.R

class CartFooterViewModel(
    var price: LiveData<Double>,
    val count: LiveData<Int>,
    val savings: LiveData<Double>,
    val nextTextId: MutableLiveData<Int> = MutableLiveData(R.string.next),
    val isValid: LiveData<Boolean>,
    val isLoading: LiveData<Boolean>,
    var clickAction: (() -> Unit)?
) {
    fun onClickNext(view: View?) {
        if (isLoading.value == false && isValid.value == true) {
            clickAction?.invoke()
        }
    }
}
