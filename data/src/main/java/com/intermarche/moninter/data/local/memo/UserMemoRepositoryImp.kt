package com.intermarche.moninter.data.local.memo

import com.intermarche.moninter.domain.favourite.memo.MemoItem
import com.intermarche.moninter.domain.favourite.memo.UserMemoRepository
import io.reactivex.Completable
import io.reactivex.Single

class UserMemoRepositoryImp(private val userMemoDao: MemoDao) : UserMemoRepository {
    override fun getAllUserMemo(accountId: String): Single<List<MemoItem>> {
        return userMemoDao.getAllUserMemo(accountId)
                .map {
                    it.map { memoEntity ->
                        memoEntity.toDomaine()
                    }
                }
    }

    override fun insertUserMemo(memoItem: MemoItem): Completable {
        return userMemoDao.insertMemo(memoItem.toEntity())
    }

    override fun removeUserMemo(memoItems: List<MemoItem>): Completable {
        return userMemoDao.removeMemo(*memoItems.map { it.toEntity() }.toTypedArray())
    }
}
