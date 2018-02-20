package com.intermarche.moninter.data.local.sqlite

class ItmMigration_2_3 : SQLiteMigration(2, 3) {
    override fun migrate(): List<String> {
        return arrayListOf<String>().apply {

            add("UPDATE pro_product SET volume=1 WHERE volume IS NULL")
            add("UPDATE pro_product SET stock=9999 WHERE stock IS NULL")

            add("CREATE TABLE IF NOT EXISTS product (" +
                        "product_id TEXT NOT NULL," +
                        "brand TEXT," +
                        "label TEXT NOT NULL," +
                        "conditioning TEXT NOT NULL," +
                        "volume INTEGER NOT NULL," +
                        "initial_price REAL NOT NULL," +
                        "min_quantity INTEGER NOT NULL," +
                        "max_quantity INTEGER NOT NULL," +
                        "quantity_interval INTEGER NOT NULL," +
                        "stock INTEGER NOT NULL," +
                        "type TEXT NOT NULL," +
                        "price_unit_label TEXT NOT NULL," +
                        "unit_ratio INTEGER NOT NULL," +
                        "image_url TEXT," +
                        "private_data TEXT," +
                        "PRIMARY KEY(product_id))")

            add("INSERT INTO product(" +
                        "product_id," +
                        "brand," +
                        "label," +
                        "conditioning," +
                        "volume," +
                        "initial_price," +
                        "min_quantity," +
                        "max_quantity," +
                        "quantity_interval," +
                        "stock,type," +
                        "price_unit_label," +
                        "unit_ratio," +
                        "image_url," +
                        "private_data) " +

                        "SELECT " +

                        "product_id," +
                        "brand," +
                        "label," +
                        "conditioning," +
                        "volume," +
                        "price," +
                        "min_quantity," +
                        "max_quantity," +
                        "quantity_interval," +
                        "stock,type," +
                        "measure_unit_calculated_label," +
                        "measure_unit_calculated_ratio," +
                        "image_url," +
                        "private_data " +

                        "FROM pro_product"
            )

            add("DROP TABLE pro_product")
        }
    }
}
