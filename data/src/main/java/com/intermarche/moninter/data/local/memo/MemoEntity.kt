package com.intermarche.moninter.data.local.memo

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "memo_item")
data class MemoEntity(
    val value: String,
    val accountId: String,
    val done: Boolean,
    @PrimaryKey() val timeStamp: Long
)
