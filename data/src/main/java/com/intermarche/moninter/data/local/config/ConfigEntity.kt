package com.intermarche.moninter.data.local.config

import androidx.annotation.Keep
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "config")
@Keep
data class ConfigEntity(
    @PrimaryKey @ColumnInfo(name = "key")
    val key: String,
    @ColumnInfo(name = "value") val value: String,
)
