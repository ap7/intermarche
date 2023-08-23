package com.intermarche.moninter.domain.cart

import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

val cartSnapshotFixture = CartSnapshot(
    lastSyncDate = ZonedDateTime.now(ZoneId.of("Europe/Paris")),
    syncedItems = listOf(
        SnapshotItem("ean1", "privateData", true, 2, 100.0, comment = ""),
        SnapshotItem("ean2", "privateData", true, 1, 75.0, comment = ""),
    ),
    price = 175.0,
    detailsPaniers = null,
    acceptSubstitution = true,
)
