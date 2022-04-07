package com.intermarche.moninter.data.local.sqlite

@Suppress("ClassNaming", "MagicNumber")
class ItmMigration_20_21 : SQLiteMigration(20, 21) {
    override fun migrate(): List<String> {
        return listOf(
            "DELETE FROM dao_cart_event WHERE type = 'CLEAR'"
        )
    }
}
