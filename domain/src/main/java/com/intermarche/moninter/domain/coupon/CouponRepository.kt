package com.intermarche.moninter.domain.coupon

import io.reactivex.Single

interface CouponRepository {

    fun getCoupons(accountId: String): Single<List<StoreCoupons>>
}
