package com.intermarche.moninter.data.local.sqlite

import com.google.common.truth.Truth
import org.junit.Test

class SQLiteMigrationTest {
    @Test
    fun should_to_string() {
        Truth.assertThat(TestMigration(2, 6).toString()).isEqualTo("MIGRATION_2_6")
    }
}

class TestMigration(startVersion: Int, endVersion: Int) : SQLiteMigration(startVersion, endVersion) {
    override fun migrate() = listOf<String>()
}