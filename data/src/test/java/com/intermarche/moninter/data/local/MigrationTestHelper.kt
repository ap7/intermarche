package com.intermarche.moninter.data.local

import androidx.room.Room
import androidx.room.RoomDatabase.MigrationContainer
import androidx.room.migration.bundle.DatabaseBundle
import androidx.room.migration.bundle.EntityBundle
import androidx.room.migration.bundle.FieldBundle
import androidx.room.migration.bundle.ForeignKeyBundle
import androidx.room.migration.bundle.IndexBundle
import androidx.room.migration.bundle.PrimaryKeyBundle
import androidx.room.migration.bundle.SchemaBundle
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Column
import androidx.room.util.TableInfo.ForeignKey
import androidx.room.util.TableInfo.Index
import com.intermarche.moninter.data.local.sqlite.SQLiteMigration
import com.intermarche.moninter.data.local.sqlite.toRoomMigration
import org.junit.rules.ExternalResource
import java.io.Closeable
import java.io.File
import java.sql.Connection
import java.sql.DriverManager
import java.sql.ResultSet
import java.util.TreeMap

class MigrationHelper(private val dbName: String) : ExternalResource() {

    private lateinit var jdbcHelper: JdbcDatabaseHelper

    override fun before() {
        val migrationFolder = File("build/db-migration").apply { mkdirs() }
        val dbFile = File(migrationFolder, dbName).apply { delete() }
        jdbcHelper = JdbcDatabaseHelper(dbFile)
    }

    override fun after() {
        jdbcHelper.close()
    }

    fun runMigrationsAndValidate(
        dbToUpgrade: DatabaseBundle,
        toVersion: Int,
        validateDroppedTables: Boolean,
        vararg migrations: SQLiteMigration,
    ) {
        runMigrations(dbToUpgrade, toVersion, *migrations)
        validateMigration(loadSchema(toVersion).database, validateDroppedTables)
    }

    fun createDatabase(version: Int): DatabaseBundle {
        val schema = loadSchema(version)
        schema.database.buildCreateQueries().forEach { sql -> jdbcHelper.execute(sql) }
        return schema.database
    }

    fun executeQuery(sql: String) = jdbcHelper.execute(sql)

    private fun runMigrations(
        dbToUpgrade: DatabaseBundle,
        toVersion: Int,
        vararg migrations: SQLiteMigration,
    ) {
        val roomMigrationMapping = migrations.associateBy { it.toRoomMigration() }
        val migrationContainer =
            MigrationContainer().apply { addMigrations(*roomMigrationMapping.keys.toTypedArray()) }
        val roomMigrations = migrationContainer.findMigrationPath(dbToUpgrade.version, toVersion)
        roomMigrations?.map(roomMigrationMapping::get)?.flatMap { it!!.migrate() }
            ?.forEach { jdbcHelper.execute(it) }
    }

    private fun validateMigration(
        expectedDatabase: DatabaseBundle,
        validateDroppedTables: Boolean,
    ) {
        val tables = expectedDatabase.entitiesByTableName
        val diffErrors = arrayListOf<Pair<TableInfo, TableInfo>>()
        tables.values.forEach { entity ->
            val expected = entity.toTableInfo()
            val found = jdbcHelper.read(entity.tableName)
            if (expected != found) {
                diffErrors.add(expected to found)
            }
        }
        if (diffErrors.isNotEmpty()) {
            val errorStringBuilder = StringBuilder("Migration failed")
            diffErrors.forEach { (expected, found) ->
                errorStringBuilder.append("\n\n\n\nexpected:$expected \n\nfound:$found")
            }
            errorStringBuilder.append("\n\n\n\n")
            throw IllegalStateException(errorStringBuilder.toString())
        }
        if (validateDroppedTables) {
            // now ensure tables that should be removed are removed.
            jdbcHelper.executeQuery(
                "SELECT name FROM sqlite_master WHERE type='table'" +
                    " AND name NOT IN('${Room.MASTER_TABLE_NAME}', " +
                    "'android_metadata', 'sqlite_sequence')",
            ).use {
                it.forEach { rs ->
                    val tableName = rs.getString("name")
                    if (!tables.containsKey(tableName)) {
                        throw IllegalStateException("Migration failed. Unexpected table $tableName")
                    }
                }
            }
        }
    }

    private fun loadSchema(version: Int): SchemaBundle {
        val schemaStream =
            Thread.currentThread().contextClassLoader.getResourceAsStream(
                "schemas/${MonInterDatabase::class.java.canonicalName}/$version.json",
            )
        return SchemaBundle.deserialize(schemaStream)
    }

    class JdbcDatabaseHelper(file: File) : Closeable {

        private val connection: Connection

        init {
            Class.forName("org.sqlite.JDBC")
            connection = DriverManager.getConnection("jdbc:sqlite:${file.absolutePath}")
                .apply { autoCommit = false }
        }

        fun executeQuery(sql: String): ResultSet = connection.executeQuery(sql)

        fun execute(sql: String) = connection.execute(sql)

        fun read(tableName: String): TableInfo = connection.read(tableName)

        override fun close() {
            connection.close()
        }
    }
}

private fun EntityBundle.toTableInfo(): TableInfo {
    return TableInfo(tableName, toColumnMap(), foreignKeys.toForeignKeys(), indices.toIndices())
}

private fun EntityBundle.toColumnMap(): Map<String, TableInfo.Column> {
    return fields
        .map { field ->
            TableInfo.Column(
                field.columnName,
                field.affinity,
                field.isNonNull,
                primaryKey.findPosition(field),
            )
        }
        .associateBy { column -> column.name }
}

private fun PrimaryKeyBundle.findPosition(field: FieldBundle): Int {
    return columnNames
        .mapIndexed { index, columnName -> index to columnName }
        .find { (_, columnName) -> field.columnName.equals(columnName, ignoreCase = true) }
        ?.let { (index, _) -> index + 1 } ?: 0
}

private fun List<ForeignKeyBundle>?.toForeignKeys(): Set<TableInfo.ForeignKey> {
    if (this == null) {
        return emptySet()
    }
    return fold(hashSetOf()) { set, foreignKeyBundle ->
        set.apply {
            add(
                TableInfo.ForeignKey(
                    foreignKeyBundle.table,
                    foreignKeyBundle.onDelete,
                    foreignKeyBundle.onUpdate,
                    foreignKeyBundle.columns,
                    foreignKeyBundle.referencedColumns,
                ),
            )
        }
    }
}

private fun List<IndexBundle>?.toIndices(): Set<TableInfo.Index> {
    if (this == null) {
        return emptySet()
    }
    return fold(hashSetOf()) { set, bundle ->
        set.apply {
            add(
                TableInfo.Index(
                    bundle.name,
                    bundle.isUnique,
                    bundle.columnNames ?: emptyList(),
                    emptyList(),
                ),
            )
        }
    }
}

fun Connection.read(tableName: String): TableInfo {
    val columns = readColumns(tableName)
    val foreignKeys = readForeignKeys(tableName)
    val indices = readIndices(tableName)
    return TableInfo(tableName, columns, foreignKeys, indices)
}

private fun Connection.readForeignKeys(tableName: String): Set<ForeignKey> {
    val foreignKeyQuery = "PRAGMA foreign_key_list('$tableName')"
    // this seems to return everything in order but it is not documented so better be safe
    val ordered = executeQuery(foreignKeyQuery).use { it.readForeignKeyFieldMappings() }
    return executeQuery(foreignKeyQuery).use {
        it.fold(hashSetOf()) { foreignKeys, cursor ->
            val seq = cursor.getInt("seq")
            if (seq == 0) {
                val id = cursor.getInt("id")
                val myColumns = ArrayList<String>()
                val refColumns = ArrayList<String>()

                ordered.forEach {
                    if (it.mId == id) {
                        myColumns.add(it.from)
                        refColumns.add(it.to)
                    }
                }
                foreignKeys.add(
                    ForeignKey(
                        cursor.getString("table"),
                        cursor.getString("on_delete"),
                        cursor.getString("on_update"),
                        myColumns,
                        refColumns,
                    ),
                )
            }
            foreignKeys
        }
    }
}

private fun ResultSet.readForeignKeyFieldMappings(): List<ForeignKeyWithSequence> {
    return fold(arrayListOf<ForeignKeyWithSequence>()) { result, cursor ->
        result.apply {
            add(
                ForeignKeyWithSequence(
                    cursor.getInt("id"),
                    cursor.getInt("seq"),
                    cursor.getString("from"),
                    cursor.getString("to"),
                ),
            )
        }
    }.apply { sort() }
}

private fun Connection.readColumns(tableName: String): Map<String, Column> {
    return executeQuery("PRAGMA table_info('$tableName')").use {
        it.fold(hashMapOf()) { columns, cursor ->
            val name = cursor.getString("name")
            val type = cursor.getString("type")
            val notNull = 0 != cursor.getInt("notnull")
            val primaryKeyPosition = cursor.getInt("pk")
            columns.apply { put(name, Column(name, type, notNull, primaryKeyPosition)) }
        }
    }
}

private fun Connection.readIndices(tableName: String): Set<Index>? {
    return executeQuery("PRAGMA index_list('$tableName')").use {
        it.fold(hashSetOf()) { indices, cursor ->
            val origin = cursor.getString("origin")
            val name = cursor.getString("name")
            val unique = cursor.getInt("unique") == 1
            indices.apply { if (origin == "c") add(readIndex(name, unique)) }
        }
    }
}

private fun Connection.readIndex(name: String, unique: Boolean): Index {
    return executeQuery("PRAGMA index_xinfo('$name')").use {
        val columns = it.fold(TreeMap<Int, String>()) { results, cursor ->
            val cid = cursor.getInt("cid")
            val seq = cursor.getInt("seqno")
            val columnName = cursor.getString("name")
            results.apply { if (cid >= 0) put(seq, columnName) }
        }.values.toList()
        Index(name, unique, columns)
    }
}

/**
 * Temporary data holder for a foreign key row in the pragma result. We need this to ensure
 * sorting in the generated foreign key object.
 *
 */
internal class ForeignKeyWithSequence(
    val mId: Int,
    val sequence: Int,
    val from: String,
    val to: String,
) : Comparable<ForeignKeyWithSequence> {

    override fun compareTo(o: ForeignKeyWithSequence): Int {
        val idCmp = mId - o.mId
        return if (idCmp == 0) {
            sequence - o.sequence
        } else {
            idCmp
        }
    }
}

private inline fun <R> ResultSet.fold(initial: R, operation: (acc: R, ResultSet) -> R): R {
    while (next()) {
        operation(initial, this)
    }
    return initial
}

private inline fun ResultSet.forEach(f: (ResultSet) -> Unit) {
    while (next()) {
        f(this)
    }
}

private fun Connection.executeQuery(sql: String) = createStatement().executeQuery(sql)

private fun Connection.execute(sql: String) = createStatement().execute(sql)
