package com.intermarche.moninter.data.local.config

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "config")
data class ConfigEntity(
        @PrimaryKey @ColumnInfo(name = "key") val key: String,
        @ColumnInfo(name = "value") val value: String
)