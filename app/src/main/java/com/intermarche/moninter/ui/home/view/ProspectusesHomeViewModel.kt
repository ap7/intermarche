package com.intermarche.moninter.ui.home.view

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.databinding.BindingAdapter
import androidx.databinding.Observable
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.LayoutManager
import com.bumptech.glide.Glide
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.home.KeyHomeItems
import com.intermarche.moninter.domain.home.KeyHomeItems.PROSPECTUS
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.home.HomeItemViewModel
import com.intermarche.moninter.ui.home.UiHomeProspectus
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.widget.GATagConstraintLayout
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.expand
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.removeOnClickListener
import com.intermarche.moninter.utils.show


class ProspectusesHomeViewModel(val onProspectusSelected: MutableLiveData<Pair<UiHomeProspectus, Int>>, val onRetryProspectusSelected: () -> Unit, override val layout: Int = R.layout.home_prospectus, override val variable: Int = BR.model, override val keyCustomisation: KeyHomeItems = PROSPECTUS) : HomeItemViewModel {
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
            listProspectusHomeItemViewModel.addAll(prospectusList.mapIndexed { index, uiHomeProspectus ->
                ProspectusHomeItemViewModel(uiHomeProspectus, index, onProspectusSelected)

            })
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



class ProspectusHomeItemViewModel(val uiHomeProspectus: UiHomeProspectus, val index: Int, val onProspectusSelected: MutableLiveData<Pair<UiHomeProspectus, Int>>, override val layout: Int = R.layout.home_prospectus_list_item, override val variable: Int = BR.model) : AutobindedViewModel {
    fun onClick() {
        onProspectusSelected.value = Pair(uiHomeProspectus, index)
    }
}
