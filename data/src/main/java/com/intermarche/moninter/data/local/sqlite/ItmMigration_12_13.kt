package com.intermarche.moninter.data.local.sqlite

class ItmMigration_12_13 : SQLiteMigration(12, 13) {
    override fun migrate(): List<String> {
        return listOf(
                "ALTER TABLE 'dao_cart_event' ADD COLUMN 'comment' TEXT "
        )
    }
}
