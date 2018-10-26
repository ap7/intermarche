package com.intermarche.moninter.data.local.sqlite

class ItmMigration_10_11 : SQLiteMigration(10, 11) {
    override fun migrate(): List<String> {
        return listOf(
            "CREATE TABLE IF NOT EXISTS 'dao_cart_event' ('product_id' TEXT NOT NULL, 'private_data' TEXT NOT NULL, 'product_json' TEXT NOT NULL, 'quantity' INTEGER NOT NULL, 'accept_substitution' INTEGER NOT NULL, 'type' TEXT NOT NULL, 'date' INTEGER NOT NULL, 'id' INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL)",
            "DROP TABLE IF EXISTS 'shopping_cart_event'",
            "DROP TABLE IF EXISTS 'sci_shopping_cart_item'",
            "DROP TABLE IF EXISTS 'product'"
        )
    }
}
