package com.intermarche.moninter.ui.widget

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.CartFooterViewBinding

class CartFooterView : FrameLayout {
    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )

    private val price: MutableLiveData<Double> = MutableLiveData(0.0)
    private val count: MutableLiveData<Int> = MutableLiveData(0)
    private val savings: MutableLiveData<Double> = MutableLiveData(0.0)
    private val isValid: MutableLiveData<Boolean> = MutableLiveData(true)
    private val isLoading: MutableLiveData<Boolean> = MutableLiveData(false)

    private val viewModel = CartFooterViewModel(
        price,
        count,
        savings,
        MutableLiveData(R.string.next),
        isValid,
        isLoading,
        null
    )
    private val binding: CartFooterViewBinding =
        CartFooterViewBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        binding.viewModel = viewModel
        binding.executePendingBindings()
    }

    fun setLifecycleOwner(lifecycleOwner: LifecycleOwner) {
        binding.lifecycleOwner = lifecycleOwner
    }

    fun setTotalPrice(price: Double) {
        this.price.value = price
    }

    fun setTotalProducts(count: Int) {
        this.count.value = count
    }

    fun setEconomies(ecoPrice: Double) {
        this.savings.value = ecoPrice
    }

    fun setNextText(nextTextResource: Int, clickAction: (() -> Unit)?) {
        viewModel.nextTextId.value = nextTextResource
        viewModel.clickAction = clickAction
        binding.viewModel = viewModel
        binding.executePendingBindings()
    }

    fun setNextText(nextTextResource: Int) {
        viewModel.nextTextId.value = nextTextResource
    }

    fun setValid(isValid: Boolean) {
        this.isValid.value = isValid
    }

    fun setNextAction(clickAction: (() -> Unit)?) {
        viewModel.clickAction = clickAction
    }

    fun setLoading(isLoading: Boolean) {
        this.isLoading.value = isLoading
    }
}
