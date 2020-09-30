package com.intermarche.moninter.ui.tagdebug

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.TagDebug
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel

class TagDebugViewModel(private val tagManager: TagManager) : ViewModel() {
    val debugList = ObservableArrayList<TagDebugModel>()
    val isDebuggerSelected = ObservableBoolean(false)
    val selectedDebugger = MutableLiveData<String?>()
    var itemClickLive = MutableLiveData<LiveData<Pair<String, List<String>>>>()

    val error = ObservableField<EmptyStateViewModel>()

    val colorIndicators = listOf("#FFD8D8D8", "#281F9849", "#FFBBD3FF", "#FFFFCFD4")

    fun getTagManager(): TagManager {
        return tagManager
    }

    fun selectDebugger(vararg tagDebug: TagDebug<out Any>) {
        debugList.clear()
        //Merge debuggers
        var colorIndex = 0
        tagDebug.forEach { debugger ->
            selectedDebugger.value = debugger.debugger
            debugList.addAll(debugger.getTags().map {
                TagDebugModel(it, colorIndicators[colorIndex]).also { tagDebugModel ->
                    itemClickLive.value = tagDebugModel.itemClickLive
                }
            })
            if (colorIndex == 2) {
                colorIndex = 0
            } else {
                colorIndex++
            }
        }

        //Sort By Date
        debugList.sortBy {
            it.tag.first
        }

        if (debugList.isEmpty()){
            error.set(EmptyStateViewModel(
                    titleRes = R.string.tag_detail_empty,
                    actions = listOf(
                            ActionViewModel(string.close_dialog, {
                                error.set(null)
                                isDebuggerSelected.set(false)
                            })
                    )
            ))
        }

        isDebuggerSelected.set(true)
    }

    fun deSelectDebugger() {
        selectedDebugger.value = null
        error.set(null)
        isDebuggerSelected.set(false)
    }


}

class TagDebugViewModelFactory(private val tagManager: TagManager) {
    fun supply(): TagDebugViewModel {

        return TagDebugViewModel(tagManager)
    }
}