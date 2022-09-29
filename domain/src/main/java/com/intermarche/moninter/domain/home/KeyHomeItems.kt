package com.intermarche.moninter.domain.home

import androidx.annotation.Keep
import com.intermarche.moninter.domain.home.KeyHomeItems.GALLERIES
import com.intermarche.moninter.domain.home.KeyHomeItems.GAS_PRICES
import com.intermarche.moninter.domain.home.KeyHomeItems.PROMO_SHOPS
import com.intermarche.moninter.domain.home.KeyHomeItems.SHOPANIMATION
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.subjects.BehaviorSubject

object HomeCustomisation {
    var items: MutableList<KeyHomeItems> = firstState()

    private fun firstState(): MutableList<KeyHomeItems> {
        val mutableList = mutableListOf<KeyHomeItems>()
        mutableList.add(PROMO_SHOPS)
        mutableList.add(GALLERIES)
        if (FeatureFlippingConfig.isFicheCarburantEnabled()) {
            mutableList.add(GAS_PRICES)
        }
        mutableList.add(SHOPANIMATION)
        return mutableList
    }

    fun resetCustomisation() {
        items = firstState()
    }

    val onChange: BehaviorSubject<Boolean> = BehaviorSubject.createDefault(true)
}

@Keep
enum class KeyHomeItems {
    PROMO_SHOPS, GALLERIES, SHOPANIMATION, GAS_PRICES
}
