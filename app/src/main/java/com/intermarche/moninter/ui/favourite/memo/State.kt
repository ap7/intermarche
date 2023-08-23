package com.intermarche.moninter.ui.favourite.memo

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel

sealed class State(val items: List<MemoItemViewHolder>, val loading: Boolean) {

    val countItems = items.count()
    val countSelectedItems: ObservableInt = ObservableInt(getItemsSelectedCount())
    val selectAllChecked: ObservableBoolean = ObservableBoolean(false)
    val selectedAllVisible: ObservableBoolean = ObservableBoolean(resolveSelectedAllVisibility())
    val emptyStateViewModel: EmptyStateViewModel? = if (!loading) {
        if (items.isEmpty()) {
            EmptyStateViewModel(
                titleRes = R.string.favourite_shopping_empty_lists_title,
                imageRes = R.drawable.ic_shopping_empty_list_error,
                infoRes = R.string.favourite_memo_empty_state_description,
            )
        } else {
            null
        }
    } else {
        null
    }

    val searchEnabled = ObservableBoolean(resolveSearchVisibility())
    val deleteButtonEnabled = ObservableBoolean(resolveSearchVisibility())

    fun onMemoChecked() {
        searchEnabled.set(resolveSearchVisibility())
        deleteButtonEnabled.set(resolveSearchVisibility())
        countSelectedItems.set(getItemsSelectedCount())
        selectedAllVisible.set(resolveSelectedAllVisibility())
        if (isAllItemsToSelect()) {
            selectAllChecked.set(true)
        } else {
            if (selectAllChecked.get()) {
                selectAllChecked.set(false)
            }
        }
    }

    fun handelItemsSelectionChange() {
        searchEnabled.set(resolveSearchVisibility())
        deleteButtonEnabled.set(resolveSearchVisibility())
        countSelectedItems.set(getItemsSelectedCount())
        selectedAllVisible.set(resolveSelectedAllVisibility())
        if (isAllItemsToSelect()) {
            selectAllChecked.set(true)
        } else {
            if (selectAllChecked.get()) {
                selectAllChecked.set(false)
            }
        }
    }

    private fun isAllItemsToSelect() = items.filter { !it.done.get() }.all { it.isSelected.get() }
    private fun resolveSearchVisibility(): Boolean {
        return if (items.all { it.done.get() }) return false else items.any { it.isSelected.get() }
    }

    private fun resolveSelectedAllVisibility(): Boolean {
        return if (items.all { it.done.get() }) {
            selectAllChecked.set(false)
            return false
        } else {
            true
        }
    }

    private fun getItemsSelectedCount() =
        items.filter { !it.done.get() }.count { it.isSelected.get() }

    data class MemoState(val itemsLoaded: List<MemoItemViewHolder>) :
        State(items = itemsLoaded, loading = false)

    data class LoadingState(val lastItemsLoaded: List<MemoItemViewHolder>) :
        State(lastItemsLoaded, true)
}
