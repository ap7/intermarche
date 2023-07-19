package com.intermarche.moninter.ui.home.v2

import android.content.Context
import androidx.annotation.StringRes
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

abstract class BaseHomeSliderViewModel(
    override val layout: Int = R.layout.home_slider,
    @StringRes val title: Int,
    override val variable: Int = BR.model,
) : AutobindedViewModel {
    val models: ObservableArrayList<AutobindedViewModel> =
        ObservableArrayList<AutobindedViewModel>()
    val isVisible = ObservableBoolean(true)

    fun getLayoutManager(context: Context): RecyclerView.LayoutManager {
        return LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
    }
}
