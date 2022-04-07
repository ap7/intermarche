package com.intermarche.moninter.domain.landing

import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.domain.mobileLanding.MobileLandingRepository
import io.reactivex.Single

class MobileLandingUseCase(private val mobileLandingRepository: MobileLandingRepository) {
    companion object {
        const val LOCAL_PRODUCER_MOBILE_LANDING_KEY = "localProducer"
    }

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

    fun hasLocalProducerMobileLanding(): Single<Boolean> {
        return mobileLandingRepository.getMobileLanding()
            .map {
                it.containsKey(LOCAL_PRODUCER_MOBILE_LANDING_KEY)
            }
    }
}
