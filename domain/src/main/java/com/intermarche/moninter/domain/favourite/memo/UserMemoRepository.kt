package com.intermarche.moninter.domain.favourite.memo

import io.reactivex.Completable
import io.reactivex.Single

interface UserMemoRepository {

    fun getAllUserMemo(accountId: String): Single<List<MemoItem>>
    fun insertUserMemo(memoItem: MemoItem): Completable
    fun removeUserMemo(memoItems: List<MemoItem>): Completable
}
