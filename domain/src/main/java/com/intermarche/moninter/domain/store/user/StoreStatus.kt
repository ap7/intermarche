package com.intermarche.moninter.domain.store.user

import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.store.Store

sealed class StoreStatus

/**
 * Store is present and determined completely.
 */
data class StorePresent(val store: Store, val loyaltyException: LoyaltyException? = null) :
    StoreStatus()

/**
 * User should choose between local-chosen store and distant server-chosen store
 */
data class UserShouldChooseBetween(
    val stores: List<Store>,
    val loyaltyException: LoyaltyException? = null
) : StoreStatus()

/**
 * User should choose a store on store selector.
 */
object UserShouldChoose : StoreStatus()

/**
 * Something wrong happened.
 */
class StoreStatusUnknown(val throwable: Throwable) : StoreStatus()

/* *********************************************
 * Status to store or throw exception
 * *********************************************/
@Throws(StoreStatusException::class)
fun StoreStatus.toStoreOrException(): Store = (this as? StorePresent)?.store
    ?: throw StoreStatusException(this)

fun StoreStatus.toStore(): Store? = (this as? StorePresent)?.store

/* *********************************************
 * Exception wrapper
 * *********************************************/
class StoreStatusException(val storeStatus: StoreStatus) :
    Exception("Store is not present. User action is expected : $storeStatus")

fun StoreStatus.getStoreMessageHome(): String? {
    return if (this is StorePresent) {
        this.store.storeNewsList?.firstOrNull()?.message
    } else {
        null
    }
}
