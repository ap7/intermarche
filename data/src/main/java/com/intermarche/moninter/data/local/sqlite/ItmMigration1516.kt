package com.intermarche.moninter.data.local.sqlite

class ItmMigration1516 : SQLiteMigration(15, 16) {
    override fun migrate(): List<String> {
        return listOf(
            "ALTER TABLE 'product_category' ADD COLUMN 'image_home_url' TEXT",
        )
    }
}
