package com.intermarche.moninter.data.local.sqlite;

public class ItmMigration_7_8 : SQLiteMigration(7, 8) {
    override fun migrate(): List<String> {
        return arrayListOf<String>().apply {

            add("DROP TABLE product")
            add("CREATE TABLE IF NOT EXISTS product (" +
                        "product_id TEXT NOT NULL," +
                        "brand TEXT," +
                        "label TEXT NOT NULL," +
                        "conditioning TEXT NOT NULL," +
                        "volume INTEGER NOT NULL," +
                        "initial_price REAL NOT NULL," +
                        "price_per_unit REAL NOT NULL," +
                        "price_unit_label TEXT NOT NULL," +
                        "min_quantity INTEGER NOT NULL," +
                        "max_quantity INTEGER NOT NULL," +
                        "quantity_interval INTEGER NOT NULL," +
                        "stock INTEGER NOT NULL," +
                        "type TEXT NOT NULL," +
                        "image_url TEXT," +
                        "private_data TEXT," +
                        "is_cumbersome INTEGER NOT NULL," +
                        "universe_id INTEGER NOT NULL," +
                        "shelve_id INTEGER NOT NULL," +
                        "family_id INTEGER NOT NULL," +
                        "is_available_store INTEGER NOT NULL, " +
                        "PRIMARY KEY(product_id))")


        }
    }
}
