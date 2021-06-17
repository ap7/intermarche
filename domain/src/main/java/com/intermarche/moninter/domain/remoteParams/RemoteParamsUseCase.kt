package com.intermarche.moninter.domain.remoteParams

import io.reactivex.Single

class RemoteParamsUseCase(private val remoteParamsRepository: RemoteParamsRepository) {
    companion object {
        const val ADD_TO_CART_COUNT_KEY = "add_to_cart_count"
    }

    fun getRemoteAddToCartCountToAlert(): Single<Int> {
        return remoteParamsRepository.getRemoteParams()
                .map {
                    it.getInt(ADD_TO_CART_COUNT_KEY)
                }
    }
}