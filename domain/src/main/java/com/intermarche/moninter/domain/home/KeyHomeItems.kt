package com.intermarche.moninter.domain.home

import com.intermarche.moninter.domain.home.KeyHomeItems.COMMANDES
import com.intermarche.moninter.domain.home.KeyHomeItems.GALLERIES
import com.intermarche.moninter.domain.home.KeyHomeItems.LOYALTY
import com.intermarche.moninter.domain.home.KeyHomeItems.PROSPECTUS
import com.intermarche.moninter.domain.home.KeyHomeItems.RAYONS
import com.intermarche.moninter.domain.home.KeyHomeItems.SHOPANIMATION

data class HomeCustomisationItem(var isEnabled: Boolean, val keyLocal: KeyHomeItems)

object HomeCustomisation {
    val items: MutableList<HomeCustomisationItem> = mutableListOf()

    init {
        firstSate()
    }

    fun firstSate() {
        items.clear()
        items.add(HomeCustomisationItem(isEnabled = true, keyLocal = COMMANDES))
        items.add(HomeCustomisationItem(isEnabled = true, keyLocal = LOYALTY))
        items.add(HomeCustomisationItem(true, PROSPECTUS))
        items.add(HomeCustomisationItem(true, RAYONS))
        items.add(HomeCustomisationItem(true, GALLERIES))
        items.add(HomeCustomisationItem(isEnabled = true, keyLocal = SHOPANIMATION))
    }
}


enum class KeyHomeItems {
    RAYONS, PROSPECTUS, GALLERIES, SHOPANIMATION, COMMANDES, LOYALTY
}