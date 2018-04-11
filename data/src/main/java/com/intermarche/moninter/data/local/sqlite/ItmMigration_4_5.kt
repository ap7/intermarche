package com.intermarche.moninter.data.local.sqlite

class ItmMigration_4_5 : SQLiteMigration(4, 5) {
    override fun migrate(): List<String> {
        return listOf(

                "CREATE TABLE IF NOT EXISTS `shopping_cart_event` (" +
                        "`product_id` TEXT NOT NULL," +
                        " `private_data` TEXT," +
                        " `diff` INTEGER NOT NULL," +
                        " `date` TEXT NOT NULL," +
                        " `needs_valorization` INTEGER NOT NULL DEFAULT 0," +
                        " PRIMARY KEY(`product_id`, `date`))",

                "INSERT INTO shopping_cart_event(" +
                        "product_id," +
                        "private_data," +
                        "diff," +
                        "date," +
                        "needs_valorization) " +

                        "SELECT " +

                        "product_id," +
                        "private_data," +
                        "diff," +
                        "date," +
                        "0 " +

                        "FROM sce_shopping_cart_event",

                "DROP TABLE sce_shopping_cart_event")
    }
}

