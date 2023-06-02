package com.intermarche.moninter.data.local.sqlite

@Suppress("ClassNaming", "MagicNumber")
class ItmMigration_22_23 : SQLiteMigration(22, 23) {
    override fun migrate(): List<String> {
        return listOf(
            "ALTER TABLE 'dao_cart_event' ADD COLUMN 'sponsorship_tag' TEXT"
        )
    }
}
