package com.intermarche.moninter.data.local.sqlite

class ItmMigration_11_12 : SQLiteMigration(11, 12) {
    override fun migrate(): List<String> {
        return listOf(
            "ALTER TABLE 'dao_cart_event' ADD COLUMN 'amount' REAL"
        )
    }
}
