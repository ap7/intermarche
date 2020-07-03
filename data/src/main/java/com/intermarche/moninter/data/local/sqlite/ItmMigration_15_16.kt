package com.intermarche.moninter.data.local.sqlite

class ItmMigration_15_16 : SQLiteMigration(15, 16) {
    override fun migrate(): List<String> {
        return listOf(
                "ALTER TABLE 'product_category' ADD COLUMN 'image_home_url' TEXT"
        )
    }
}