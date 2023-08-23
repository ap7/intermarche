package com.intermarche.moninter.data.local.sqlite

@Suppress("ClassNaming", "MagicNumber")
class ItmMigration2122 : SQLiteMigration(21, 22) {
    override fun migrate(): List<String> {
        return listOf(
            "ALTER TABLE 'product_category' ADD COLUMN 'shop_id' TEXT",
        )
    }
}
