package com.intermarche.moninter.data.local.config

import android.arch.persistence.room.Dao
import android.arch.persistence.room.Insert
import android.arch.persistence.room.OnConflictStrategy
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
