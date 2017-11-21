package com.intermarche.moninter.data.local

import android.arch.persistence.room.Database
import android.arch.persistence.room.RoomDatabase
import android.arch.persistence.room.TypeConverter
import android.arch.persistence.room.TypeConverters
import org.threeten.bp.LocalDateTime
import org.threeten.bp.format.DateTimeFormatter

@TypeConverters(Converters::class)
@Database(entities = arrayOf(ShoppingCartEventEntity::class, ProductEntity::class, ShoppingCartItemEntity::class),
          version = 1)
abstract class MonInterDatabase : RoomDatabase() {
    abstract fun shoppingCartEventDao(): ShoppingCartEventDao
    abstract fun shoppingCartItemDao(): ShoppingCartItemDao
    abstract fun productDao():ProductEntityDao
}

class Converters {

    @TypeConverter
    fun localeDateTimeToString(localDateTime: LocalDateTime): String {
        return localDateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
    }

    @TypeConverter
    fun stringToLocaleDate(dateTime: String): LocalDateTime {
        return LocalDateTime.parse(dateTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
    }
}