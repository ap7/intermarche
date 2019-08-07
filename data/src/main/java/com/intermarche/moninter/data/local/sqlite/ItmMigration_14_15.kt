package com.intermarche.moninter.data.local.sqlite

class ItmMigration_14_15 : SQLiteMigration(12, 13) {
    override fun migrate(): List<String> {
        return listOf(
                "ALTER TABLE 'dao_cart_event' ADD COLUMN 'quantity_global' INTEGER ",
                "ALTER TABLE 'dao_cart_event' ADD COLUMN 'offer_id' TEXT "
         )
    }
}
