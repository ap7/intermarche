package com.intermarche.moninter.data.local

import com.intermarche.moninter.data.local.sqlite.provideSQLiteMigrations
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test

class SQLiteMigrationsTest {

    @Rule
    @JvmField
    val helper = MigrationHelper("test.db")

    @Test
    @Ignore
    fun should_migrate_database_structure_successfully() {
        val dbToUpgrade = helper.createDatabase(1)
        helper.runMigrationsAndValidate(
            dbToUpgrade,
            MonInterDatabase.VERSION,
            true,
            *provideSQLiteMigrations(),
        )
    }
}
