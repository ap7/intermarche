package com.intermarche.moninter.data.local.product

import android.arch.persistence.room.Dao
import android.arch.persistence.room.Insert
import android.arch.persistence.room.OnConflictStrategy
import android.arch.persistence.room.Query

@Dao
interface ProductEntityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdate(entity: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdate(entities: Collection<ProductEntity>)

    @Query("SELECT * FROM pro_product")
    fun getAll(): List<ProductEntity>
}