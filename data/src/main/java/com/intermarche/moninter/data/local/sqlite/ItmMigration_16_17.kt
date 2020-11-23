package com.intermarche.moninter.data.local.sqlite

class ItmMigration_16_17 : SQLiteMigration(16, 17) {
    override fun migrate(): List<String> {
        return listOf(
                "ALTER TABLE 'dao_cart_event' ADD COLUMN 'item_id' TEXT",
                "ALTER TABLE 'dao_cart_event' ADD COLUMN 'item_parent_id' TEXT",
                "ALTER TABLE 'dao_cart_event' ADD COLUMN 'catalog' TEXT",
                "ALTER TABLE 'dao_cart_event' ADD COLUMN 'seller_id' TEXT"
        )
    }
}