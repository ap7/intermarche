package com.intermarche.moninter.domain.landing

import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.domain.mobileLanding.MobileLandingRepository
import io.reactivex.Single

class MobileLandingUseCase(private val mobileLandingRepository: MobileLandingRepository) {

    fun getMobileLandingDataByKey(key: String): Single<List<MobileLandingItem>> {
        return mobileLandingRepository.getMobileLanding().flatMap {
            val result = if (it.containsKey(key)) {
                it[key] ?: arrayListOf()
            } else {
                arrayListOf()
            }
            Single.just(result)
        }
    }
}
