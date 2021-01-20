package com.intermarche.moninter.domain.mobileLanding

import io.reactivex.Single

interface MobileLandingRepository {
    fun getMobileLanding(): Single<Map<String, List<MobileLandingItem>>>
 }
