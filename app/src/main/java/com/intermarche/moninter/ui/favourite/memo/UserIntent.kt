package com.intermarche.moninter.ui.favourite.memo

import com.intermarche.moninter.domain.favourite.memo.MemoItem

sealed class UserIntent {
    object LoadMemo : UserIntent()
    data class InsertNewMemo(val memo: String) : UserIntent()
    data class DeleteMemo(val position: Int) : UserIntent()
    data class RenameMemoRequest(val position: Int) : UserIntent()
    data class RenameMemo(val memoItem: MemoItem) : UserIntent()
}
