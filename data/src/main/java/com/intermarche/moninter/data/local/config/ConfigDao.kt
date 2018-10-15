package com.intermarche.moninter.data.local.config

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ConfigDao {

    @Query("SELECT value FROM config WHERE key = :key")
    fun getValue(key: String): String?

    @Query("DELETE FROM config WHERE key = :key")
    fun delete(key: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdate(config: ConfigEntity)
}
