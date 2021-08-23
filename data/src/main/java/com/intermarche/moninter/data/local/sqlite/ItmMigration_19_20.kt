package com.intermarche.moninter.data.local.sqlite

class ItmMigration_19_20 : SQLiteMigration(19, 20) {
    override fun migrate(): List<String> {
        return listOf(
                "ALTER TABLE 'product_category' ADD COLUMN 'image_grid_url' TEXT"
        )
    }
}