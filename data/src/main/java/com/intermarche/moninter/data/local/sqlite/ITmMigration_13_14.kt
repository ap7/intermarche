package com.intermarche.moninter.data.local.sqlite

class ITmMigration_13_14 : SQLiteMigration(13, 14) {
    override fun migrate(): List<String> {
        return arrayListOf<String>().apply {

            add(
                "CREATE TABLE IF NOT EXISTS user_query (" +
                    "query TEXT NOT NULL," +
                    "accountId TEXT NOT NULL," +
                    "timestamp INTEGER NOT NULL," +
                    "id INTEGER NOT NULL ," +
                    "PRIMARY KEY(id))"
            )
        }
    }
}
