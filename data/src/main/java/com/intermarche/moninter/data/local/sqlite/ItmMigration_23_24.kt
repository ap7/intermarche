package com.intermarche.moninter.data.local.sqlite

@Suppress("ClassNaming", "MagicNumber")
class ItmMigration_23_24 : SQLiteMigration(23, 24) {
    override fun migrate(): List<String> {
        return listOf(
            "ALTER TABLE 'product_category' ADD COLUMN 'editorial_tiles' TEXT"
        )
    }
}
