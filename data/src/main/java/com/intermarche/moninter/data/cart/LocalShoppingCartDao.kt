package com.intermarche.moninter.data.cart

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.TypeConverter
import com.intermarche.moninter.data.cart.DaoCartEventType.CLEAR
import com.intermarche.moninter.data.cart.DaoCartEventType.SNAPSHOT
import com.intermarche.moninter.utils.toEpochMilli
import com.intermarche.moninter.utils.toZonedDateTime
import io.reactivex.Completable
import io.reactivex.Single
import org.threeten.bp.ZonedDateTime

private const val SUBSTITUTABLE = "substitutable"
private val LAST_SNAPSHOT_DATE = "last snapshot date"

/**
 *
 */
class LocalShoppingCartDao(private val wrappedDao: ShoppingCartItemsDao, context: Context) {

    private val sharedPref = context.getSharedPreferences("cart_snapshot", Context.MODE_PRIVATE)

    val lastSnapshotDate: ZonedDateTime?
        get() {
            val date = sharedPref.getLong(LAST_SNAPSHOT_DATE, -1)
            return if (date > 0) {
                date.toZonedDateTime()
            } else null
        }

    val substitutable: Boolean
        get() = sharedPref.getBoolean(SUBSTITUTABLE, true)

    fun insert(event: DaoCartEvent) = Completable.create { emitter ->
        wrappedDao.insertAll(event)
        emitter.onComplete()
    }

    fun getAllEvents(): Single<List<DaoCartEvent>> = Single.create { emitter ->
        val sortedEvents = wrappedDao.getAllEvents()
                .sortedWith(Comparator { event1, event2 -> when {
                    event1.type == SNAPSHOT && event2.type == SNAPSHOT -> event1.id.compareTo(event2.id)
                    event1.type == SNAPSHOT -> -1
                    event2.type == SNAPSHOT -> 1
                    else -> event1.id.compareTo(event2.id)
                }})
        emitter.onSuccess(sortedEvents)
    }

    fun replaceSnapshot(validatedEventIds: List<Long>, newEvents: List<DaoCartEvent>, lastSnapshotDate: ZonedDateTime?, substitutionStatus: Boolean) = Completable.create { emitter ->
        wrappedDao.replaceSnapshot(validatedEventIds, newEvents)
        writeLastSnapshotDate(lastSnapshotDate)
        writeSubstitutable(substitutionStatus)
        emitter.onComplete()
    }


    fun clear(): Completable = Completable.create { emitter ->
        wrappedDao.deleteAll()
        emitter.onComplete()
    }


    private fun writeSubstitutable(substitutable: Boolean) {
        sharedPref.edit().putBoolean(SUBSTITUTABLE, substitutable).apply()
    }

    private fun writeLastSnapshotDate(lastSnapshotDate: ZonedDateTime?) {
        sharedPref.edit().putLong(LAST_SNAPSHOT_DATE, lastSnapshotDate?.toEpochMilli() ?: -1).apply()
    }
}


@Dao
abstract class ShoppingCartItemsDao {
    @Insert(onConflict = OnConflictStrategy.FAIL)
    abstract fun insertAll(event: DaoCartEvent)

    @Query("SELECT * FROM dao_cart_event ORDER BY id ASC")
    abstract fun getAllEvents(): List<DaoCartEvent>

    @Transaction
    open fun replaceSnapshot(validatedEventIds: List<Long>, newEvents: List<DaoCartEvent>) {
        removeEntriesWithType(SNAPSHOT)
        removeEntries(validatedEventIds)
        insertAll(newEvents)
    }

    /* ****************************************
     * Private methods
     * ****************************************/

    @Query("DELETE FROM dao_cart_event WHERE type = :type")
    protected abstract fun removeEntriesWithType(type: DaoCartEventType)

    @Query("DELETE FROM dao_cart_event WHERE id IN (:entries)")
    protected abstract fun removeEntries(entries: List<Long>)

    @Insert(onConflict = OnConflictStrategy.FAIL)
    protected abstract fun insertAll(event: List<DaoCartEvent>)

    @Query("DELETE FROM dao_cart_event")
    abstract fun deleteAll()

}

@Entity(tableName = "dao_cart_event")
data class DaoCartEvent(
        @ColumnInfo(name = "product_id") val productId: String,
        @ColumnInfo(name = "private_data") val privateData: String,
        @ColumnInfo(name = "product_json") val productJson: String,
        @ColumnInfo(name = "quantity") val quantityDiff: Int,
        @ColumnInfo(name = "accept_substitution") val acceptsSubstitution: Boolean,
        @ColumnInfo(name = "type") val type: DaoCartEventType,
        @ColumnInfo(name = "date") val date: Long,
        @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long = 0)

enum class DaoCartEventType {
    SNAPSHOT,
    QUANTITY,
    SUBSTITUTION,
    CLEAR;
}

object DaoCartEventTypeConverters {
    @JvmStatic
    @TypeConverter
    fun enumToString(enum: DaoCartEventType): String = enum.name

    @JvmStatic
    @TypeConverter
    fun stringToEnum(string: String): DaoCartEventType = DaoCartEventType.valueOf(string)
}
