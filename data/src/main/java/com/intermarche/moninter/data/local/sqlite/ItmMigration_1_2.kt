package com.intermarche.moninter.data.local.sqlite

class ItmMigration_1_2 : SQLiteMigration(1, 2) {
    override fun migrate(): List<String> {
        return arrayListOf<String>().apply {
            add("CREATE TABLE IF NOT EXISTS `product_category` (`category_id` INTEGER NOT NULL, `name` TEXT NOT NULL, `image_url` TEXT, `product_count` INTEGER NOT NULL, `has_children` INTEGER NOT NULL, `parent_category_id` INTEGER, `sequence` INTEGER NOT NULL, PRIMARY KEY(`category_id`), FOREIGN KEY(`parent_category_id`) REFERENCES `product_category`(`category_id`) ON UPDATE NO ACTION ON DELETE NO ACTION )")
            add("CREATE  INDEX `index_product_category_parent_category_id` ON `product_category` (`parent_category_id`)")
            add("CREATE  INDEX `index_product_category_sequence` ON `product_category` (`sequence`)")

            add("CREATE TABLE IF NOT EXISTS `config` (`key` TEXT NOT NULL, `value` TEXT NOT NULL, PRIMARY KEY(`key`))")
        }

    }
}