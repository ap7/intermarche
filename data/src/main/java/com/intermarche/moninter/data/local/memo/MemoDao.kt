package com.intermarche.moninter.data.local.memo

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import io.reactivex.Completable
import io.reactivex.Flowable
import io.reactivex.Single

@Dao
interface MemoDao {

    @Query("select * from memo_item where accountId=:accountId order by timeStamp DESC ")
    fun getAllUserMemo(accountId: String): Single<List<MemoEntity>>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertMemo(memoEntity: MemoEntity): Completable

    @Delete
    fun removeMemo(vararg memoEntity: MemoEntity): Completable
}