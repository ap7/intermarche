package com.intermarche.moninter.data.local.sqlite

class ItmMigration1819 : SQLiteMigration(18, 19) {
    override fun migrate(): List<String> {
        return listOf(
            "ALTER TABLE 'product_category' ADD COLUMN 'is_present_alcohol_product' INTEGER",
        )
    }
}
