package com.intermarche.moninter.ui.favourite.memo

import android.annotation.SuppressLint
import android.content.Context
import android.view.View
import androidx.core.content.ContextCompat
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.favourite.memo.MemoItem
import com.intermarche.moninter.domain.favourite.memo.UserMemoCrudUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.favourite.memo.State.MemoState
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class GroceryMemoViewModelViewModelFactory(
    private val userProfile: UserProfile,
    private val userMemoCrudUseCase: UserMemoCrudUseCase
) : Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return GroceryMemoViewModel(
            userProfile = userProfile,
            userMemoCrudUseCase = userMemoCrudUseCase
        ) as T
    }
}

class GroceryMemoViewModel(
    private val userProfile: UserProfile,
    private val userMemoCrudUseCase: UserMemoCrudUseCase
) : ViewModel() {
    val isFeatFlipplingIsEnabled = FeatureFlippingConfig.isOcrEnabled()

    private val _state = MutableLiveData<State>()
    val state: LiveData<State> = _state

    private val _event = MutableLiveData<UserEvent>()
    val event: LiveData<UserEvent> = _event

    private var accountId = userProfile.getAuthProfile()?.accountId
    val compositeDisposable = CompositeDisposable()
    fun getDecorations(context: Context): Collection<ItemDecoration> = listOf(
        DividerItemDecoration(context, RecyclerView.VERTICAL).apply {
            ContextCompat.getDrawable(context, R.drawable.recyclerview_memo_horizontal_divider)
                ?.let {
                    setDrawable(it)
                }
        }
    )

    fun getLayoutManager(context: Context): LinearLayoutManager {
        return LinearLayoutManager(context, RecyclerView.VERTICAL, false)
    }

    private fun loadItems() {
        accountId?.let { safeAccountId ->
            userMemoCrudUseCase.getUserMemos(safeAccountId)
                .observeOn(ItmSchedulers.mainThread())
                .map { memos ->
                    val lastItems = _state.value?.items

                    memos.map { memoItem ->
                        val isAlreadySelected =
                            lastItems?.firstOrNull { it.memoItem.timeStamp == memoItem.timeStamp }?.isSelected?.get()
                                ?: false
                        MemoItemViewHolder(
                            memoItem,
                            onChecked = ::onMemoChecked,
                            onSelectedItemChanged = {
                                _state.value?.handelItemsSelectionChange()
                            },
                            isAlreadySelected = isAlreadySelected
                        )
                    }
                }
                .doOnSubscribe {
                    _state.value = State.LoadingState(_state.value?.items ?: emptyList())
                }
                .subscribe({ list ->
                    _state.value = MemoState(list)
                }, {
                })
        }
    }

    @SuppressLint("CheckResult")
    private fun deleteItem(memoItems: List<MemoItem>) {
        userMemoCrudUseCase.removeUserMemos(memoItems)
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
            }, {
            })
    }

    @SuppressLint("CheckResult")
    private fun onMemoChecked(memoItem: MemoItem) {
        _state.value?.onMemoChecked()

        compositeDisposable += userMemoCrudUseCase.updateUserMemo(memoItem)
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({
            }, {
                Timber.e(it.toString())
            })
    }

    fun onSearchMemos() {
        _state.value?.items?.filter { it.isSelected.get() }?.map { it.memoItem.value }?.let {
            _event.value = UserEvent.GoToSearch(it)
        }
    }

    fun onSelectedAllClicked(@Suppress("UNUSED_PARAMETER") view: View) {
        _state.value?.selectAllChecked?.get()?.let {
            if (it) selectAllItemMemo() else unselectAllItemMemo()
        }
    }

    private fun selectAllItemMemo() {
        _state.value?.items?.filter { !it.isSelected.get() && !it.done.get() }?.forEach {
            it.isSelected.set(true)
        }
    }

    /**
     *  For each item that is selected and not done, cancel its selection
     */
    private fun unselectAllItemMemo() {
        _state.value?.items?.filter { it.isSelected.get() && !it.done.get() }?.forEach {
            it.isSelected.set(false)
        }
    }

    fun onEditedClicked() {
        _event.value = UserEvent.MemoInputRequest(null)
    }

    fun onDeletedAllMemoSelected(@Suppress("UNUSED_PARAMETER") view: View) {
        state.value?.items?.toMutableList()?.let { listViewHolder ->
            val itemSelected = listViewHolder.filter { item -> item.isSelected.get() }
            deleteItem(itemSelected.map { it.memoItem })
            val timeStampsSelected = itemSelected.map { it.memoItem.timeStamp }
            _state.value =
                MemoState(listViewHolder.filter { it.memoItem.timeStamp !in timeStampsSelected })
        }
    }

    fun dispatchUserIntent(userIntent: UserIntent) {
        when (userIntent) {
            is UserIntent.InsertNewMemo -> {
                if (!(
                    _state.value?.items
                        ?: emptyList()
                    ).map { it.memoItem }
                    .any { memoItem ->
                        memoItem.value == userIntent.memo
                    }
                ) {
                    accountId?.let { safeAccountId ->
                        compositeDisposable += userMemoCrudUseCase.insertUserMemo(
                            safeAccountId,
                            userIntent.memo
                        )
                            .observeOn(AndroidSchedulers.mainThread())
                            .subscribe({
                                loadItems()
                            }, {
                            })
                    }
                }
            }
            UserIntent.LoadMemo -> {
                loadItems()
            }
            is UserIntent.DeleteMemo -> {
                state.value?.items?.toMutableList()?.let {
                    val item = it[userIntent.position].memoItem
                    deleteItem(listOf(item))
                    it.removeAt(userIntent.position)
                    _state.value = MemoState(it)
                }
            }
            is UserIntent.RenameMemoRequest -> {
                try {
                    _state.value?.items?.get(userIntent.position)?.let {
                        _event.value = UserEvent.MemoInputRequest(memoItem = it.memoItem)
                    }
                } catch (e: IndexOutOfBoundsException) {
                    Timber.e(e.toString())
                }
            }
            is UserIntent.RenameMemo -> {
                _state.value?.items?.toMutableList()?.let { list ->
                    if (list.none { it.memoItem.value == userIntent.memoItem.value }) {
                        val indexOfItem =
                            list.indexOfFirst { item -> item.memoItem.timeStamp == userIntent.memoItem.timeStamp }
                        if (indexOfItem >= 0) {
                            list[indexOfItem] =
                                list[indexOfItem].copy(memoItem = userIntent.memoItem)
                            _state.value = MemoState(list)
                        }
                    }
                    userMemoCrudUseCase.updateUserMemo(memoItem = userIntent.memoItem)
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe({
                        }, {
                            Timber.e(it.toString())
                        })
                }
            }
        }
    }

    fun onOCRClicked() {
        _event.value = UserEvent.OCRRequest()
    }

    override fun onCleared() {
        compositeDisposable.clear()
        super.onCleared()
    }
}
