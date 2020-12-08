package com.intermarche.moninter.data.local.sqlite

class ItmMigration_17_18 : SQLiteMigration(17, 18) {
    override fun migrate(): List<String> {
        return listOf(
                "ALTER TABLE 'dao_cart_event' ADD COLUMN 'last_quantity' INTEGER"
        )
    }
}