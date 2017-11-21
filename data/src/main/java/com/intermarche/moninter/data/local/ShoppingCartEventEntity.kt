package com.intermarche.moninter.data.local

import android.arch.persistence.room.ColumnInfo
import android.arch.persistence.room.Dao
import android.arch.persistence.room.Delete
import android.arch.persistence.room.Entity
import android.arch.persistence.room.Insert
import android.arch.persistence.room.Query
import android.arch.persistence.room.Transaction
import org.threeten.bp.LocalDateTime

@Entity(tableName = "sce_shopping_cart_event",
        primaryKeys = arrayOf("product_id", "date"))
data class ShoppingCartEventEntity(
        @ColumnInfo(name = "product_id") val productId: String,
        @ColumnInfo(name = "private_data") val productPrivateData: String?,
        @ColumnInfo(name = "diff") val quantityDiff: Int,
        @ColumnInfo(name = "date") val date: LocalDateTime)

@Dao
abstract class ShoppingCartEventDao {

    @Query("SELECT * FROM sce_shopping_cart_event")
    abstract fun getEvents(): List<ShoppingCartEventEntity>

    @Delete
    abstract fun deleteEvents(events: List<ShoppingCartEventEntity>)

    @Query("DELETE FROM sce_shopping_cart_event")
    abstract fun deleteEvents()

    @Insert
    abstract fun insertEvent(event: ShoppingCartEventEntity)

    @Transaction
    open fun deleteAndGet(events: List<ShoppingCartEventEntity>): List<ShoppingCartEventEntity> {
        deleteEvents(events)
        return getEvents()
    }

    @Transaction
    open fun deleteAllAndGet(): List<ShoppingCartEventEntity> {
        deleteEvents()
        return getEvents()
    }

    @Transaction
    open fun insertAndGet(event: ShoppingCartEventEntity): List<ShoppingCartEventEntity> {
        insertEvent(event)
        return getEvents()
    }

}