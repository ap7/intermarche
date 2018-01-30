package com.intermarche.moninter.data.local.sqlite

import android.arch.persistence.db.SimpleSQLiteQuery
import android.arch.persistence.db.SupportSQLiteDatabase
import android.arch.persistence.db.SupportSQLiteOpenHelper
import android.arch.persistence.db.SupportSQLiteProgram
import android.arch.persistence.db.SupportSQLiteQuery
import android.arch.persistence.db.SupportSQLiteStatement
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteTransactionListener
import android.os.CancellationSignal
import android.util.Pair
import org.sqlite.database.sqlite.SQLiteCursor
import org.sqlite.database.sqlite.SQLiteDatabase
import org.sqlite.database.sqlite.SQLiteOpenHelper
import org.sqlite.database.sqlite.SQLiteProgram
import org.sqlite.database.sqlite.SQLiteStatement
import java.util.Locale

class MonInterSQliteOpenHelper(context: Context,
                               dbName: String?,
                               callback: SupportSQLiteOpenHelper.Callback) : SupportSQLiteOpenHelper {

    private val openHelper = OpenHelper(context, dbName, callback)

    override fun getDatabaseName(): String = openHelper.databaseName
    override fun getWritableDatabase(): SupportSQLiteDatabase = MonInterSqliteDatabase(openHelper.writableDatabase)
    override fun getReadableDatabase(): SupportSQLiteDatabase = MonInterSqliteDatabase(openHelper.readableDatabase)
    override fun close() = openHelper.close()
    override fun setWriteAheadLoggingEnabled(enabled: Boolean) = openHelper.setWriteAheadLoggingEnabled(enabled)

    class OpenHelper(context: Context,
                     dbName: String?,
                     private val callback: SupportSQLiteOpenHelper.Callback)
        : SQLiteOpenHelper(context, dbName?.let { context.getDatabasePath(it).path }, null, callback.version) {

        override fun onCreate(db: SQLiteDatabase) {
            callback.onCreate(MonInterSqliteDatabase(db))
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            callback.onUpgrade(MonInterSqliteDatabase(db), oldVersion, newVersion)
        }

        override fun onConfigure(db: SQLiteDatabase) {
            callback.onConfigure(MonInterSqliteDatabase(db))
        }

        override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            callback.onDowngrade(MonInterSqliteDatabase(db), oldVersion, newVersion)
        }

        override fun onOpen(db: SQLiteDatabase) {
            callback.onOpen(MonInterSqliteDatabase(db))
        }
    }
}

class MonInterSqliteStatement(private val statement: SQLiteStatement) : SupportSQLiteStatement {
    override fun bindLong(index: Int, value: Long) = statement.bindLong(index, value)
    override fun simpleQueryForLong(): Long = statement.simpleQueryForLong()
    override fun bindString(index: Int, value: String?) = statement.bindString(index, value)
    override fun bindDouble(index: Int, value: Double) = statement.bindDouble(index, value)
    override fun simpleQueryForString(): String = statement.simpleQueryForString()
    override fun clearBindings() = statement.clearBindings()
    override fun execute() = statement.execute()
    override fun executeInsert(): Long = statement.executeInsert()
    override fun bindBlob(index: Int, value: ByteArray?) = statement.bindBlob(index, value)
    override fun executeUpdateDelete(): Int = statement.executeUpdateDelete()
    override fun close() = statement.close()
    override fun bindNull(index: Int) = statement.bindNull(index)
}

class MonInterSqliteProgram(private val program: SQLiteProgram) : SupportSQLiteProgram {
    override fun bindBlob(index: Int, value: ByteArray?) = program.bindBlob(index, value)
    override fun bindLong(index: Int, value: Long) = program.bindLong(index, value)
    override fun bindString(index: Int, value: String?) = program.bindString(index, value)
    override fun bindDouble(index: Int, value: Double) = program.bindDouble(index, value)
    override fun close() = program.close()
    override fun bindNull(index: Int) = program.bindNull(index)
    override fun clearBindings() = program.clearBindings()
}

class MonInterSqliteDatabase(private val db: SQLiteDatabase) : SupportSQLiteDatabase {

    companion object {
        private val CONFLICT_VALUES = arrayOf("", " OR ROLLBACK ", " OR ABORT ", " OR FAIL ", " OR IGNORE ", " OR REPLACE ")
    }

    override fun setMaximumSize(numBytes: Long): Long = db.setMaximumSize(numBytes)

    override fun insert(table: String?, conflictAlgorithm: Int, values: ContentValues?): Long {
        return db.insertWithOnConflict(table, null, values, conflictAlgorithm)
    }

    override fun enableWriteAheadLogging(): Boolean = db.enableWriteAheadLogging()

    override fun isDatabaseIntegrityOk(): Boolean = db.isDatabaseIntegrityOk

    override fun isWriteAheadLoggingEnabled(): Boolean = db.isWriteAheadLoggingEnabled

    override fun disableWriteAheadLogging() = db.disableWriteAheadLogging()

    override fun compileStatement(sql: String?): SupportSQLiteStatement = MonInterSqliteStatement(db.compileStatement(sql))

    override fun beginTransactionWithListenerNonExclusive(transactionListener: SQLiteTransactionListener?) {
        db.beginTransactionWithListenerNonExclusive(transactionListener?.let { MonInterSQLiteTransactionListener(it) })
    }

    override fun isDbLockedByCurrentThread(): Boolean = db.isDbLockedByCurrentThread

    override fun setPageSize(numBytes: Long) {
        db.pageSize = numBytes
    }

    override fun query(query: String?): Cursor = query(SimpleSQLiteQuery(query))

    override fun query(query: String?, bindArgs: Array<out Any>?): Cursor {
        return query(SimpleSQLiteQuery(query, bindArgs))
    }

    override fun query(supportQuery: SupportSQLiteQuery): Cursor {
        return db.rawQueryWithFactory({ db, masterQuery, editTable, query ->
                                          supportQuery.bindTo(MonInterSqliteProgram(query))
                                          SQLiteCursor(masterQuery, editTable, query)
                                      }, supportQuery.sql, arrayOf(), null)
    }

    override fun query(supportQuery: SupportSQLiteQuery, cancellationSignal: CancellationSignal?): Cursor {
        return db.rawQueryWithFactory({ db, masterQuery, editTable, query ->
                                          supportQuery.bindTo(MonInterSqliteProgram(query))
                                          SQLiteCursor(masterQuery, editTable, query)
                                      }, supportQuery.sql, arrayOf(), null, cancellationSignal)
    }

    override fun endTransaction() = db.endTransaction()

    override fun getMaximumSize(): Long = db.maximumSize

    override fun setLocale(locale: Locale?) = db.setLocale(locale)

    override fun beginTransaction() = db.beginTransaction()

    override fun update(table: String?, conflictAlgorithm: Int, values: ContentValues?, whereClause: String?, whereArgs: Array<out Any>?): Int {
        return db.updateWithOnConflict(table, values, whereClause, whereArgs as Array<out String>?, conflictAlgorithm)
    }

    override fun isOpen(): Boolean = db.isOpen

    override fun getAttachedDbs(): MutableList<Pair<String, String>> = db.attachedDbs

    override fun getVersion(): Int = db.version

    override fun execSQL(sql: String?) = db.execSQL(sql)

    override fun execSQL(sql: String?, bindArgs: Array<out Any>?) = db.execSQL(sql, bindArgs)

    override fun yieldIfContendedSafely(): Boolean = db.yieldIfContendedSafely()
    override fun yieldIfContendedSafely(sleepAfterYieldDelay: Long): Boolean = db.yieldIfContendedSafely(sleepAfterYieldDelay)

    override fun close() = db.close()

    override fun delete(table: String?, whereClause: String?, whereArgs: Array<out Any>?): Int {
        return db.delete(table, whereClause, whereArgs as Array<out String>?)
    }

    override fun needUpgrade(newVersion: Int): Boolean = db.needUpgrade(newVersion)

    override fun setMaxSqlCacheSize(cacheSize: Int) = db.setMaxSqlCacheSize(cacheSize)

    override fun setForeignKeyConstraintsEnabled(enable: Boolean) = db.setForeignKeyConstraintsEnabled(enable)

    override fun beginTransactionNonExclusive() = db.beginTransactionNonExclusive()

    override fun setTransactionSuccessful() = db.setTransactionSuccessful()

    override fun setVersion(version: Int) {
        db.version = version
    }

    override fun beginTransactionWithListener(transactionListener: SQLiteTransactionListener?) {
        db.beginTransactionWithListener(transactionListener?.let { MonInterSQLiteTransactionListener(it) })
    }

    override fun inTransaction(): Boolean = db.inTransaction()

    override fun isReadOnly(): Boolean = db.isReadOnly

    override fun getPath(): String = db.path

    override fun getPageSize(): Long = db.pageSize

    class MonInterSQLiteTransactionListener(private val listener: SQLiteTransactionListener) : org.sqlite.database.sqlite.SQLiteTransactionListener {
        override fun onCommit() = listener.onCommit()
        override fun onRollback() = listener.onRollback()
        override fun onBegin() = listener.onBegin()
    }
}