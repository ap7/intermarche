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
        ItmMigration_1_2(),
        ItmMigration_2_3(),
        ItmMigration_3_4(),
        ItmMigration_4_5(),
        ItmMigration_5_6(),
        ItmMigration_6_7(),
        ItmMigration_7_8(),
        ItmMigration_8_9(),
        ItmMigration_9_10(),
        ItmMigration_10_11(),
        ItmMigration_11_12(),
        ItmMigration_12_13(),
        ITmMigration_13_14(),
        ItmMigration_14_15(),
        ItmMigration_15_16(),
        ItmMigration_16_17(),
        ItmMigration_17_18(),
        ItmMigration_18_19(),
        ItmMigration_19_20(),
        ItmMigration_20_21(),
        ItmMigration_21_22(),
        ItmMigration_22_23(),
        ItmMigration_23_24()
    )
}
