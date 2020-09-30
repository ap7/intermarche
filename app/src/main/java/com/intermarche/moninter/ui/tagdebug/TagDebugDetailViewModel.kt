package com.intermarche.moninter.ui.tagdebug

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableField
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes

class TagDebugDetailViewModel : ViewModel() {

    var tagSent: ObservableArrayList<TagDebugDetailModel> = ObservableArrayList()
    var closeLive = MutableLiveData<Boolean>()

    val error = ObservableField<EmptyStateViewModel>()

    fun updateList(tags: List<String>) {
        tagSent.clear()
        if (tags.isNotEmpty()) {
            tagSent.addAll(tags.map { TagDebugDetailModel(it) })
        } else {
            error.set(EmptyStateViewModel(
                    titleRes = R.string.tag_detail_empty,
                    actions = listOf(
                            ActionViewModel(string.close_dialog, {
                                closeLive.value = true
                            })
                    )
            ))
        }
    }

}

class TagDebugDetailViewModelFactory() {
    fun supply(): TagDebugDetailViewModel {
        return TagDebugDetailViewModel()
    }
}