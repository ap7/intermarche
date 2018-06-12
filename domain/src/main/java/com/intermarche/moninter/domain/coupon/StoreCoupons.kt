package com.intermarche.moninter.domain.coupon

/**
 * A store with coupons.
 */
data class StoreCoupons(
        val storeId: String,
        val storeName: String,
        val cityName: String,
        val vocation: String,
        val coupons: List<Coupon>)