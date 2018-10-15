package com.intermarche.moninter.data.local.cart

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

@Dao
abstract class ShoppingCartEventDao {

    @Query("SELECT * FROM shopping_cart_event")
    abstract fun getEvents(): List<ShoppingCartEventEntity>

    @Delete
    abstract fun deleteEvents(events: List<ShoppingCartEventEntity>)

    @Query("DELETE FROM shopping_cart_event")
    abstract fun deleteEvents()

    @Insert
    abstract fun insertEvent(event: ShoppingCartEventEntity)

    @Insert
    abstract fun insertAll(events: List<ShoppingCartEventEntity>)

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

    @Transaction
    open fun insertAllAndGet(events: List<ShoppingCartEventEntity>): List<ShoppingCartEventEntity> {
        insertAll(events)
        return getEvents()
    }
}
