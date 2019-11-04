package com.intermarche.moninter.data.cart

import android.content.Context
import android.provider.Settings.Global
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.intermarche.moninter.data.cart.DaoCartEventType.CLEAR
import com.intermarche.moninter.data.cart.DaoCartEventType.COMMENT
import com.intermarche.moninter.data.cart.DaoCartEventType.QUANTITY
import com.intermarche.moninter.data.cart.DaoCartEventType.QUANTITY_MKP
import com.intermarche.moninter.data.cart.DaoCartEventType.SNAPSHOT
import com.intermarche.moninter.data.cart.DaoCartEventType.SUBSTITUTION
import com.intermarche.moninter.domain.cart.SynchronizedItems.DetailsPaniers
import com.intermarche.moninter.utils.toEpochMilli
import com.intermarche.moninter.utils.toZonedDateTime
import io.reactivex.Completable
import io.reactivex.Single
import org.threeten.bp.ZonedDateTime

/**
 *
 */
class LocalShoppingCartDao(private val wrappedDao: ShoppingCartItemsDao, context: Context) {


    companion object {
        private const val SUBSTITUTABLE = "substitutable"
        private const val CART_DETAILS = "cart_details"
        private const val LAST_SNAPSHOT_DATE = "last snapshot date"
        private const val SNAPSHOT_PRICE = "snapshot price"
        private const val PRICE_FACTOR = 10000.0
        private const val CART_ID = "cart identifier"
    }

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

    val snapshotPrice: Double?
        get() = if (sharedPref.contains(SNAPSHOT_PRICE)) {
            sharedPref.getLong(SNAPSHOT_PRICE, 0L) / PRICE_FACTOR
        } else {
            null
        }

    val detailsPanier: DetailsPaniers?
        get() {
            val detailsPaniersJson = sharedPref.getString(CART_DETAILS, "")
            return detailsPaniersJson?.let {
                if (it.isEmpty()) {
                    null
                } else {
                    val gson = Gson()
                    gson.fromJson(it, DetailsPaniers::class.java)
                }
            } ?: kotlin.run {
                null
            }
        }

    var cartId: String?
        get() = sharedPref.getString(CART_ID, null)
        set(value) {
            sharedPref.edit().putString(CART_ID, value).apply()
        }

    fun insert(event: DaoCartEvent) = Completable.create { emitter ->
        wrappedDao.insertAll(event)
        emitter.onComplete()
    }


    fun getAllEvents(): Single<List<DaoCartEvent>> = Single.create { emitter ->
        val sortedEvents = wrappedDao.getAllEvents()
                .sortedWith(Comparator { event1, event2 ->
                    when {
                        event1.type == SNAPSHOT && event2.type == SNAPSHOT -> event1.id.compareTo(event2.id)
                        event1.type == SNAPSHOT -> -1
                        event2.type == SNAPSHOT -> 1
                        else -> event1.id.compareTo(event2.id)
                    }
                })
        emitter.onSuccess(sortedEvents)
    }

    fun removeQuantityEvents() {
        wrappedDao.removeQuantityEvents()
    }

    fun replaceSnapshot(validatedEventIds: List<Long>,
                        newEvents: List<DaoCartEvent>,
                        lastSnapshotDate: ZonedDateTime?,
                        substitutionStatus: Boolean,
                        snapshotPrice: Double?,
                        detailsPaniers: DetailsPaniers?,
                        isUserConnected: Boolean,
                        basketId: String?) = Completable.create { emitter ->

        wrappedDao.replaceSnapshot(validatedEventIds, newEvents, isUserConnected)
        writeDetailsPaniers(detailsPaniers)
        writeLastSnapshotDate(lastSnapshotDate)
        writeSubstitutable(substitutionStatus)
        writeSnapshotPrice(snapshotPrice)
        if (basketId != null) cartId=basketId
        emitter.onComplete()
    }

    fun clear(): Completable = Completable.create { emitter ->
        wrappedDao.deleteAll()
        sharedPref.edit().clear().apply()
        emitter.onComplete()
    }


    private fun writeSubstitutable(substitutable: Boolean) {
        sharedPref.edit().putBoolean(SUBSTITUTABLE, substitutable).apply()
    }

    private fun writeLastSnapshotDate(lastSnapshotDate: ZonedDateTime?) {
        sharedPref.edit().putLong(LAST_SNAPSHOT_DATE, lastSnapshotDate?.toEpochMilli()
                ?: -1).apply()
    }


    fun writeSnapshotPrice(snapshotPrice: Double?) {
        if (snapshotPrice == null) {
            sharedPref.edit().remove(SNAPSHOT_PRICE).apply()
        } else {
            sharedPref.edit().putLong(SNAPSHOT_PRICE, (snapshotPrice * PRICE_FACTOR).toLong()).apply()
        }
    }

    fun writeDetailsPaniers(detailsPaniers: DetailsPaniers?) {
        detailsPaniers?.let {
            val gson = Gson()
            val detailsPaniersJson = gson.toJson(it)
            sharedPref.edit().putString(CART_DETAILS, detailsPaniersJson).apply()
        } ?: kotlin.run {
            sharedPref.edit().putString(CART_DETAILS, "").apply()

        }

    }


}


@Dao
abstract class ShoppingCartItemsDao {
    @Insert(onConflict = OnConflictStrategy.FAIL)
    abstract fun insertAll(event: DaoCartEvent)

    @Query("SELECT * FROM dao_cart_event ORDER BY id ASC")
    abstract fun getAllEvents(): List<DaoCartEvent>

    @Transaction
    open fun replaceSnapshot(validatedEventIds: List<Long>, newEvents: List<DaoCartEvent>, isUserConnected: Boolean) {


        if (isUserConnected) {
            removeEntriesWithType(SNAPSHOT)
            removeEntries(validatedEventIds)
            insertAll(newEvents)
        }

    }

    /*
      we should not remove CLEAR event ,
      because if the user is not connected and clear the basket, then connect, the basket should be cleared
     */
    @Transaction
    open fun removeQuantityEvents() {
        removeEntriesWithType(QUANTITY)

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

/**
 * This table represents a polymorphic event-sourcing database.
 * An event is qualified by its type, then depending on the type may have several attributes.
 * The implementation of polymorphism was done into "one table"/"all columns" pattern for simplicity purposes.
 * Maybe this logic could be reconsidered later if too many events kinds are created, but what is important
 * is to keep it ordered to maintain the consistency of the state at each step.
 */
@Entity(tableName = "dao_cart_event")
data class DaoCartEvent(
        /**
         * The identifier of the product that was added (if any)
         */
        @ColumnInfo(name = "product_id") val productId: String,

        /**
         * The private data of the product that was added (if any)
         */
        @ColumnInfo(name = "private_data") val privateData: String,

        /**
         * The json of the product that was operated on (if any)
         */
        @ColumnInfo(name = "product_json") val productJson: String,

        /**
         * The difference of quantity that was requested for this item
         */
        @ColumnInfo(name = "quantity") val quantityDiff: Int,

        /**
         * The status of per-item substitution acceptance
         */
        @ColumnInfo(name = "accept_substitution") val acceptsSubstitution: Boolean,
        /**
         * Amount is present when the price of an item was computed on server side
         */
        @ColumnInfo(name = "amount") val amount: Double?,
        /**
         * The type of event :
         * - SNAPSHOT -> this item was validated on server-side and its price/status is known
         * - QUANTITY -> an operation was done locally to add/remove quantities on this item
         * - SUBSTITUTION -> the substitution status was changed locally
         * - CLEAR -> a request to clear the contents of the cart was emitted locally
         */
        @ColumnInfo(name = "type") val type: DaoCartEventType,

        /**
         * The date of this event, expressed in milliseconds since Epoch
         */
        @ColumnInfo(name = "date") val date: Long,
        @ColumnInfo(name = "comment") val comment: String?,
        @ColumnInfo(name = "quantity_global") val quantityGlobal: Int? = null,
        @ColumnInfo(name = "offer_id") val offerId: String? = null,
        /**
         * Auto-generated increment-only identifier.
         */
        @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long = 0)

/**
 * Create a quantity event.
 */
fun quantityEvent(productId: String, privateData: String, productJson: String, quantityDiff: Int, date: Long, comment: String = "") = DaoCartEvent(
        productId = productId,
        privateData = privateData,
        productJson = productJson,
        quantityDiff = quantityDiff,
        acceptsSubstitution = true,
        amount = null,
        type = QUANTITY,
        comment = comment,
        date = date
)

/**
 * Create a comment event.
 */
fun commentEvent(productId: String, privateData: String, productJson: String, acceptsSubstitution: Boolean, date: Long, comment: String = "") = DaoCartEvent(
        productId = productId,
        privateData = privateData,
        productJson = productJson,
        quantityDiff = 0,
        acceptsSubstitution = acceptsSubstitution,
        amount = null,
        type = COMMENT,
        comment = comment,
        date = date
)

/**
 * Create a snapshot event.
 */
fun snapshotEvent(productId: String, privateData: String, productJson: String, quantityDiff: Int, acceptsSubstitution: Boolean, amount: Double, date: Long, comment: String = "") = DaoCartEvent(
        productId = productId,
        privateData = privateData,
        productJson = productJson,
        quantityDiff = quantityDiff,
        acceptsSubstitution = acceptsSubstitution,
        amount = amount,
        type = SNAPSHOT,
        date = date,
        comment = comment
)

/**
 * Create a quantity event.
 */
fun substitutionEvent(productId: String, privateData: String, productJson: String, acceptsSubstitution: Boolean, date: Long, comment: String = "") = DaoCartEvent(
        productId = productId,
        privateData = privateData,
        productJson = productJson,
        quantityDiff = 0,
        acceptsSubstitution = acceptsSubstitution,
        amount = null,
        type = SUBSTITUTION,
        comment = comment,
        date = date
)

/**
 * Create a clear event.
 */
fun clearEvent(date: Long) = DaoCartEvent(
        productId = "",
        privateData = "",
        productJson = "",
        quantityDiff = 0,
        acceptsSubstitution = true,
        amount = null,
        type = CLEAR,
        comment = "",
        date = date
)

fun quantityMkpEvent(date: Long, offerId: String, quantityDiff: Int, quantityGlobal: Int, productId: String) = DaoCartEvent(
        productId = productId,
        offerId = offerId,
        quantityDiff = quantityDiff,
        quantityGlobal = quantityGlobal,
        privateData = "",
        productJson = "",
        acceptsSubstitution = true,
        amount = null,
        type = QUANTITY_MKP,
        comment = "",
        date = date
)

enum class DaoCartEventType {
    SNAPSHOT,
    QUANTITY,
    SUBSTITUTION,
    COMMENT,
    QUANTITY_MKP,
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
