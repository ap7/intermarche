package com.intermarche.moninter.ui.favourite.memo

import android.app.Activity
import com.intermarche.moninter.domain.favourite.memo.MemoItem
import com.intermarche.moninter.ui.favourite.memo.search.MemoSearchActivity
import com.intermarche.moninter.utils.goTo

sealed class UserEvent {
    abstract fun action(context: Activity)
    data class GoToSearch(private val memos: List<String>) : UserEvent() {
        override fun action(context: Activity) {
            context.goTo(MemoSearchActivity.createIntent(context, memos = memos))
        }
    }

    data class MemoInputRequest(private val memoItem: MemoItem?) : UserEvent() {
        override fun action(context: Activity) {
            context.goTo(
                MemoInputActivity.createIntent(context, memoItem = memoItem),
                MemoInputActivity.REQUEST_MEMO_INPUT,
            )
        }
    }
}
