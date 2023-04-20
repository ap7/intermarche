package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.checkout.deliveries.deliveriesFixtures
import com.intermarche.moninter.domain.checkout.deliveries.setItmAmount

// CheckoudData has var, build a new value each time is more safe
val checkoutDataFixtures get() = CheckoutData(
    deliveries = deliveriesFixtures.setItmAmount(20.0)
)
