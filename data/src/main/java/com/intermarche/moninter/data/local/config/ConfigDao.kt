package com.intermarche.moninter.data.local.config

import android.arch.persistence.room.ColumnInfo
import android.arch.persistence.room.Dao
import android.arch.persistence.room.Entity
import android.arch.persistence.room.Insert
import android.arch.persistence.room.OnConflictStrategy
import android.arch.persistence.room.PrimaryKey
import android.arch.persistence.room.Query

@Dao
interface ConfigDao {

    @Query("SELECT value FROM config WHERE key = :key")
    fun getValue(key: String): String?

    @Query("DELETE FROM config WHERE key = :key")
    fun delete(key: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdate(config: ConfigEntity)
}

@Entity(tableName = "config")
data class ConfigEntity(
        @PrimaryKey @ColumnInfo(name = "key") val key: String,
        @ColumnInfo(name = "value") val value: String
)