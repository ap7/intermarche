package com.intermarche.moninter.data.local.product

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ProductEntityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdate(entity: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdate(entities: Collection<ProductEntity>)

    @Query("SELECT * FROM product")
    fun getAll(): List<ProductEntity>
}