package com.intermarche.moninter.data.local

import android.arch.persistence.room.Database
import android.arch.persistence.room.RoomDatabase
import android.arch.persistence.room.TypeConverter
import android.arch.persistence.room.TypeConverters
import com.intermarche.moninter.data.local.cart.ShoppingCartEventDao
import com.intermarche.moninter.data.local.cart.ShoppingCartEventEntity
import com.intermarche.moninter.data.local.cart.ShoppingCartItemDao
import com.intermarche.moninter.data.local.cart.ShoppingCartItemEntity
import com.intermarche.moninter.data.local.config.ConfigDao
import com.intermarche.moninter.data.local.config.ConfigEntity
import com.intermarche.moninter.data.local.product.ProductEntity
import com.intermarche.moninter.data.local.product.ProductEntityDao
import com.intermarche.moninter.data.local.product.category.ProductCategoryDao
import com.intermarche.moninter.data.local.product.category.ProductCategoryEntity
import org.threeten.bp.LocalDateTime
import org.threeten.bp.format.DateTimeFormatter


@TypeConverters(Converters::class)
@Database(entities = [
    ShoppingCartEventEntity::class,
    ProductCategoryEntity::class,
    ConfigEntity::class,
    ProductEntity::class,
    ShoppingCartItemEntity::class
],
          version = MonInterDatabase.VERSION)

abstract class MonInterDatabase : RoomDatabase(), DaoProvider {
    companion object {
        const val VERSION = 10
    }
}

interface DaoProvider {
    fun shoppingCartEventDao(): ShoppingCartEventDao
    fun productCategoryDao(): ProductCategoryDao
    fun configDao(): ConfigDao
    fun shoppingCartItemDao(): ShoppingCartItemDao
    fun productDao(): ProductEntityDao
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