package com.intermarche.moninter.domain.favourite.memo

import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Completable
import io.reactivex.Single

class UserMemoCrudUseCase(private val memoRepository: UserMemoRepository) {
    fun getUserMemos(accountId: String): Single<List<MemoItem>> {
        return memoRepository.getAllUserMemo(accountId)
            .subscribeOn(ItmSchedulers.io())
    }

    fun updateUserMemo(memoItem: MemoItem): Completable {
        return memoRepository.insertUserMemo(memoItem)
            .subscribeOn(ItmSchedulers.io())
    }

    fun removeUserMemos(memoItems: List<MemoItem>): Completable {
        return memoRepository.removeUserMemo(memoItems)
            .subscribeOn(ItmSchedulers.io())
    }

    fun insertUserMemo(accountId: String, value: String): Completable {
        return memoRepository.insertUserMemo(
            MemoItem(
                timeStamp = System.currentTimeMillis(),
                value = value,
                done = false,
                accountId = accountId,
            ),
        )
            .subscribeOn(ItmSchedulers.io())
    }
}
