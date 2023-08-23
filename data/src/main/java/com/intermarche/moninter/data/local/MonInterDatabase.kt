package com.intermarche.moninter.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.intermarche.moninter.data.cart.DaoCartEvent
import com.intermarche.moninter.data.cart.DaoCartEventTypeConverters
import com.intermarche.moninter.data.cart.ShoppingCartItemsDao
import com.intermarche.moninter.data.local.config.ConfigDao
import com.intermarche.moninter.data.local.config.ConfigEntity
import com.intermarche.moninter.data.local.product.category.ContributionTileTypeConverter
import com.intermarche.moninter.data.local.product.category.ProductCategoryDao
import com.intermarche.moninter.data.local.product.category.ProductCategoryEntity
import com.intermarche.moninter.data.search.UserQuery
import com.intermarche.moninter.data.search.UserQueryDao
import com.intermarche.moninter.domain.cart.CatalogType
import org.threeten.bp.LocalDateTime
import org.threeten.bp.format.DateTimeFormatter

@TypeConverters(
    Converters::class,
    DaoCartEventTypeConverters::class,
    DaoCatalogTypeConverters::class,
    ContributionTileTypeConverter::class,
)
@Database(
    entities = [
        ProductCategoryEntity::class,
        ConfigEntity::class,
        UserQuery::class,
        DaoCartEvent::class,
    ],
    version = MonInterDatabase.VERSION,
)
abstract class MonInterDatabase : RoomDatabase(), DaoProvider {
    companion object {
        const val VERSION = 24
    }
}

interface DaoProvider {
    fun productCategoryDao(): ProductCategoryDao
    fun configDao(): ConfigDao
    fun shoppingCartItemsDao(): ShoppingCartItemsDao
    fun userQueryDao(): UserQueryDao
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

class DaoCatalogTypeConverters {
    @TypeConverter
    fun enumToString(enum: CatalogType?): String? = enum?.name

    @TypeConverter
    fun stringToEnum(string: String?): CatalogType? {
        if (string != null) {
            return CatalogType.valueOf(string)
        } else {
            return null
        }
    }
}
