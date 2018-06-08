package com.intermarche.moninter.data.network.coupon

import com.intermarche.moninter.data.network.account.management.CouponApi
import com.intermarche.moninter.domain.coupon.CouponRepository
import com.intermarche.moninter.domain.coupon.StoreCoupons
import io.reactivex.Single

class NetworkCouponRepository(private val couponApi: CouponApi) : CouponRepository {

    override fun getCoupons(accountId: String): Single<List<StoreCoupons>> =
            couponApi.getCoupons(accountId).map { list -> list.map { it.toModel() } }

}