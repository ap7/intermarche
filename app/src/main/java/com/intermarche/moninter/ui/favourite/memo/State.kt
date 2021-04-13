package com.intermarche.moninter.ui.favourite.memo

import androidx.databinding.Observable
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel

sealed class State(val items: List<MemoItemViewHolder>, val loading: Boolean) {

    val countItems = items.count()
    val countSelectedItems: ObservableInt = ObservableInt(getItemsSelectedCount())

    val selectedAllVisible: ObservableBoolean = ObservableBoolean(resolveSelectedAllVisibility())
    val emptyStateViewModel: EmptyStateViewModel? = if (!loading) {
        if (items.isEmpty()) EmptyStateViewModel(titleRes = R.string.favourite_shopping_empty_lists_title,
                                                 imageRes = R.drawable.ic_shopping_empty_list_error,
                                                 infoRes = R.string.favourite_memo_empty_state_description) else null
    } else null

    val searchVisible = ObservableBoolean(resolveSearchVisibility())

    fun onMemoChecked() {
        searchVisible.set(resolveSearchVisibility())
        countSelectedItems.set(getItemsSelectedCount())
        selectedAllVisible.set(resolveSelectedAllVisibility())
    }

    fun handelItemsSelectionChange() {
        searchVisible.set(resolveSearchVisibility())
        countSelectedItems.set(getItemsSelectedCount())
        selectedAllVisible.set(resolveSelectedAllVisibility())
    }

    private fun resolveSearchVisibility(): Boolean {
        return if (items.all { it.done.get() }) return false else items.any { it.isSelected.get() }
    }

    private fun resolveSelectedAllVisibility(): Boolean {
        return if (items.all { it.done.get() }) return false else items.any {  it.isSelected.get() } && items.any { !it.isSelected.get() && !it.done.get() }
    }


    private fun getItemsSelectedCount() = items.filter { !it.done.get() }.count { it.isSelected.get() }
    data class MemoState(val itemsLoaded: List<MemoItemViewHolder>) : State(items = itemsLoaded, loading = false)
    data class LoadingState(val lastItemsLoaded: List<MemoItemViewHolder>) : State(lastItemsLoaded, true)
}
