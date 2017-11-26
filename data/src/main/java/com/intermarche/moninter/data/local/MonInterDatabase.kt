package com.intermarche.moninter.data.local

import android.arch.persistence.room.Database
import android.arch.persistence.room.RoomDatabase
import android.arch.persistence.room.TypeConverter
import android.arch.persistence.room.TypeConverters
import com.intermarche.moninter.data.local.config.ConfigDao
import com.intermarche.moninter.data.local.config.ConfigEntity
import com.intermarche.moninter.data.local.product.category.ProductCategoryDao
import com.intermarche.moninter.data.local.product.category.ProductCategoryEntity
import org.threeten.bp.LocalDateTime
import org.threeten.bp.format.DateTimeFormatter

@TypeConverters(Converters::class)
@Database(entities = arrayOf(ShoppingCartEventEntity::class, ProductCategoryEntity::class, ConfigEntity::class, ProductEntity::class, ShoppingCartItemEntity::class),
          version = 2)
abstract class MonInterDatabase : RoomDatabase() {
    abstract fun shoppingCartEventDao(): ShoppingCartEventDao
    abstract fun productCategoryDao(): ProductCategoryDao
    abstract fun configDao(): ConfigDao
    abstract fun shoppingCartItemDao(): ShoppingCartItemDao
    abstract fun productDao(): ProductEntityDao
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