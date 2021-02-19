package com.intermarche.moninter.data.network.loyalty

import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.domain.stickers.StickersOperationsRepository
import io.reactivex.Single

class NetworkStickersOperationsRepository(private val loyaltyApi: LoyaltyApi
): StickersOperationsRepository {
    override fun getOperations(): Single<List<StickersOperation>> {
        return loyaltyApi.getStickers()
                .map { it.toDomain() }
    }
}