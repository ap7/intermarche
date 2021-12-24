package com.intermarche.moninter.ui.favourite.memo

import android.app.Activity
import android.content.Intent
import com.intermarche.moninter.domain.favourite.memo.MemoItem
import com.intermarche.moninter.ui.favourite.memo.search.MemoSearchActivity
import com.intermarche.moninter.ui.favourite.ocr.OCRActivity
import com.intermarche.moninter.utils.goTo
import timber.log.Timber

sealed class UserEvent {
    abstract fun action(context: Activity)
    class GoToSearch(private val memos: List<String>) : UserEvent() {
        override fun action(context: Activity) {
            context.goTo(MemoSearchActivity.createIntent(context, memos = memos))
        }
    }

    class MemoInputRequest(private val memoItem: MemoItem?) : UserEvent() {
        override fun action(context: Activity) {
            context.goTo(
                MemoInputActivity.createIntent(context, memoItem = memoItem),
                MemoInputActivity.REQUEST_MEMO_INPUT
            )
        }
    }

    class OCRRequest : UserEvent() {
        override fun action(context: Activity) {
            context.goTo(Intent(context, OCRActivity::class.java), OCRActivity.REQUEST_OCR)
            Timber.d("UserEvent: OCRRequest -> goto OCRActivity")
        }
    }
}
