package com.intermarche.moninter.domain.home

import com.intermarche.moninter.domain.home.KeyHomeItems.GALLERIES
import com.intermarche.moninter.domain.home.KeyHomeItems.GAS_PRICES
import com.intermarche.moninter.domain.home.KeyHomeItems.LOYALTY
import com.intermarche.moninter.domain.home.KeyHomeItems.PROSPECTUS
import com.intermarche.moninter.domain.home.KeyHomeItems.RAYONS
import com.intermarche.moninter.domain.home.KeyHomeItems.SHOPANIMATION
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.subjects.BehaviorSubject


object HomeCustomisation {
    val items: MutableList<KeyHomeItems> = mutableListOf()

    val onChange: BehaviorSubject<Boolean> = BehaviorSubject.createDefault(false)

    init {
        firstSate()
        onChange.onNext(true)
    }

    fun firstSate() {
        items.clear()
        items.add(LOYALTY)
        items.add(PROSPECTUS)
        items.add(RAYONS)
        items.add(GALLERIES)
        if (FeatureFlippingConfig.isFicheCarburantEnabled()) {
            items.add(GAS_PRICES)
        }
        items.add(SHOPANIMATION)
    }
}


enum class KeyHomeItems {
    RAYONS, PROSPECTUS, GALLERIES, SHOPANIMATION, LOYALTY, GAS_PRICES
}