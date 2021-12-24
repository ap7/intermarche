package com.intermarche.moninter.ui.home.view

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.LayoutManager
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.home.KeyHomeItems
import com.intermarche.moninter.domain.home.KeyHomeItems.PROSPECTUS
import com.intermarche.moninter.ui.home.HomeItemViewModel
import com.intermarche.moninter.ui.home.UiHomeProspectus
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class ProspectusesHomeViewModel(
    val onProspectusSelected: MutableLiveData<Pair<UiHomeProspectus, Int>>,
    val onRetryProspectusSelected: () -> Unit,
    override val layout: Int = R.layout.home_prospectus,
    override val variable: Int = BR.model,
    override val keyCustomisation: KeyHomeItems = PROSPECTUS
) : HomeItemViewModel {
    val isEmptyState = ObservableBoolean()
    val listProspectusHomeItemViewModel = ObservableArrayList<ProspectusHomeItemViewModel>()
    val isErrorState = ObservableBoolean()
    val isLoading = ObservableBoolean()

    fun getLayoutManager(context: Context): LayoutManager {
        return LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
    }

    fun bindProspectuses(prospectusList: List<UiHomeProspectus>) {
        if (prospectusList.isEmpty()) {
            isEmptyState.set(true)
            isErrorState.set(false)
            listProspectusHomeItemViewModel.clear()
            isLoading.set(false)
        } else {
            listProspectusHomeItemViewModel.clear()
            listProspectusHomeItemViewModel.addAll(
                prospectusList.mapIndexed { index, uiHomeProspectus ->
                    ProspectusHomeItemViewModel(uiHomeProspectus, index, onProspectusSelected)
                }
            )
            isErrorState.set(false)
            isEmptyState.set(false)
            isLoading.set(false)
        }
    }

    fun onRetryError() {
        onRetryProspectusSelected.invoke()
    }

    fun onLoading() {
        isLoading.set(true)
        isEmptyState.set(false)
        isErrorState.set(false)
    }

    fun onError() {
        isEmptyState.set(false)
        isLoading.set(false)
        listProspectusHomeItemViewModel.clear()
        isErrorState.set(true)
    }
}

class ProspectusHomeItemViewModel(
    val uiHomeProspectus: UiHomeProspectus,
    val index: Int,
    val onProspectusSelected: MutableLiveData<Pair<UiHomeProspectus, Int>>,
    override val layout: Int = R.layout.home_prospectus_list_item,
    override val variable: Int = BR.model
) : AutobindedViewModel {
    fun onClick() {
        onProspectusSelected.value = Pair(uiHomeProspectus, index)
    }
}
