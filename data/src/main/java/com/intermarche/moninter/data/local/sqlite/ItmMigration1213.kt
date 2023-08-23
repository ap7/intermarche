package com.intermarche.moninter.data.local.sqlite

class ItmMigration1213 : SQLiteMigration(12, 13) {
    override fun migrate(): List<String> {
        return listOf(
            "ALTER TABLE 'dao_cart_event' ADD COLUMN 'comment' TEXT ",
        )
    }
}
