package com.intermarche.moninter.data.local.sqlite

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

abstract class SQLiteMigration(val startVersion: Int, val endVersion: Int) {
    abstract fun migrate(): List<String>
    override fun toString(): String = "MIGRATION_${startVersion}_$endVersion"
}

fun SQLiteMigration.toRoomMigration(): Migration {
    return object : Migration(startVersion, endVersion) {
        override fun migrate(database: SupportSQLiteDatabase) = migrate().forEach(database::execSQL)
        override fun toString(): String = this@toRoomMigration.toString()
    }
}

fun provideSQLiteMigrations(): Array<SQLiteMigration> {
    return arrayOf(
        ItmMigration12(),
        ItmMigration23(),
        ItmMigration34(),
        ItmMigration45(),
        ItmMigration56(),
        ItmMigration67(),
        ItmMigration78(),
        ItmMigration89(),
        ItmMigration910(),
        ItmMigration1011(),
        ItmMigration1112(),
        ItmMigration1213(),
        ITmMigration1314(),
        ItmMigration1415(),
        ItmMigration1516(),
        ItmMigration1617(),
        ItmMigration1718(),
        ItmMigration1819(),
        ItmMigration1920(),
        ItmMigration2021(),
        ItmMigration2122(),
        ItmMigration2223(),
        ItmMigration2324(),
    )
}
