package com.intermarche.moninter.domain.shopAnimations

import io.reactivex.Single
import timber.log.Timber

class GetOrderRecapAnimationsInteractor(private val shopAnimationsRepository: ShopAnimationsRepository) {

    fun execute(orderId: String): Single<List<ShopAnimation>> = shopAnimationsRepository
            .getOrderRecapAnimations(orderId)
            .doOnError { Timber.e(it) }
            .onErrorReturn { emptyList() }
}