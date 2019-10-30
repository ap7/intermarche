package com.intermarche.moninter.analytics.trackers.google

enum class CHEKOUT_STEP(val step: Int) {
    CART(1), TUNNEL_STEP_1(step = 2), PAIMENT(step = 5), RECAP(step = 4)
}
