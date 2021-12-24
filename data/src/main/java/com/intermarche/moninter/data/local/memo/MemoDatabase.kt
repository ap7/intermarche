package com.intermarche.moninter.data.local.memo

import androidx.room.Database
import androidx.room.RoomDatabase
import com.intermarche.moninter.domain.favourite.memo.MemoItem

@Database(entities = [MemoEntity::class], version = 1, exportSchema = false)
abstract class MemoDatabase : RoomDatabase() {
    abstract fun memoDatabase(): MemoDao
}

fun MemoEntity.toDomaine(): MemoItem {
    return MemoItem(timeStamp = timeStamp, value = value, done = done, accountId = accountId)
}

fun MemoItem.toEntity(): MemoEntity {
    return MemoEntity(timeStamp = timeStamp, value = value, done = done, accountId = accountId)
}
