package com.intermarche.moninter.data.local.config

import android.arch.persistence.room.ColumnInfo
import android.arch.persistence.room.Entity
import android.arch.persistence.room.PrimaryKey

@Entity(tableName = "config")
data class ConfigEntity(
        @PrimaryKey @ColumnInfo(name = "key") val key: String,
        @ColumnInfo(name = "value") val value: String
)