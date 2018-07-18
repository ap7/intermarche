package com.intermarche.moninter.data.local.sqlite;

class ItmMigration_8_9 : SQLiteMigration(8, 9) {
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
                        "is_substitutable INTEGER NOT NULL," +
                        "type TEXT NOT NULL," +
                        "image_url TEXT," +
                        "private_data TEXT," +
                        "is_cumbersome INTEGER NOT NULL," +
                        "universe_id INTEGER NOT NULL," +
                        "shelve_id INTEGER NOT NULL," +
                        "family_id INTEGER NOT NULL," +
                        "is_available_store INTEGER NOT NULL, " +
                        "PRIMARY KEY(product_id))")

            add("DROP TABLE shopping_cart_event")
            add("CREATE TABLE IF NOT EXISTS shopping_cart_event (" +
                        " product_id TEXT NOT NULL," +
                        " private_data TEXT," +
                        " diff INTEGER NOT NULL," +
                        " date TEXT NOT NULL," +
                        " accepts_substitution INTEGER NOT NULL," +
                        " needs_valorization INTEGER NOT NULL," +
                        " PRIMARY KEY(product_id, date))")

            add("DROP TABLE sci_shopping_cart_item")
            add("CREATE TABLE IF NOT EXISTS sci_shopping_cart_item (" +
                        " product_id TEXT NOT NULL," +
                        " quantity INTEGER NOT NULL," +
                        " acceptsSubstitution INTEGER NOT NULL," + //TODO rename to accepts_substitution (for consistency) in the next migration
                        " PRIMARY KEY(product_id))")


        }
    }
}
