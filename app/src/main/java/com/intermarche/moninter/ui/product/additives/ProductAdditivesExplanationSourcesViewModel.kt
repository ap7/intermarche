package com.intermarche.moninter.ui.product.additives

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.intermarche.moninter.domain.product.AdditiveDetail

class ProductAdditivesExplanationSourcesViewModelFactory {
    fun supply(additive: AdditiveDetail) = ProductAdditivesExplanationSourcesViewModel(additive)
}

class ProductAdditivesExplanationSourcesViewModel(private val additive: AdditiveDetail) :
    ViewModel() {

    val observableAdditivesSources = ObservableArrayList<ProductAdditiveSourcesViewHolder>().apply {
        additive.sources?.map {
            ProductAdditiveSourcesViewHolder(it)
        }?.let {
            addAll(it)
        }
    }

    fun getLayoutManager(context: Context) =
        LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)

    fun getDecorations(context: Context) =
        listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
}
