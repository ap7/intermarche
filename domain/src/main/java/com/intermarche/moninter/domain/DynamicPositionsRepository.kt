package com.intermarche.moninter.domain

import io.reactivex.Single

interface DynamicPositionsRepository {
    fun getSmartConsoIncentiveBlockPortion(): Single<Int>
}
