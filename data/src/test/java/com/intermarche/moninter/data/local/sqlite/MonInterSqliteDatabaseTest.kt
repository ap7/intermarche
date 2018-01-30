package com.intermarche.moninter.data.local.sqlite

import android.content.ContentValues
import android.util.Pair
import com.google.common.truth.Truth
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito
import org.sqlite.database.sqlite.SQLiteDatabase

class MonInterSqliteDatabaseTest {

    private lateinit var db: SQLiteDatabase
    private lateinit var monInterDb: MonInterSqliteDatabase

    @Before
    fun before() {
        db = mock()
        monInterDb = MonInterSqliteDatabase(db)
    }

    @Test
    fun should_set_max_size() {
        // Given
        given(db.setMaximumSize(any())).willReturn(21)
        val longArgument = ArgumentCaptor.forClass(Long::class.java)
        // When
        val returnValue = monInterDb.setMaximumSize(10)
        // Then
        Mockito.verify(db).setMaximumSize(longArgument.capture())
        Truth.assertThat(longArgument.value).isEqualTo(10)
        Truth.assertThat(returnValue).isEqualTo(21)
    }

    @Test
    fun should_insert() {
        // Given
        given(db.insertWithOnConflict(any(), any(), any(), any())).willReturn(21)
        val tableArgument = ArgumentCaptor.forClass(String::class.java)
        val nullColumnArgument = ArgumentCaptor.forClass(String::class.java)
        val intArgument = ArgumentCaptor.forClass(Int::class.java)
        val contentValuesArgument = ArgumentCaptor.forClass(ContentValues::class.java)
        val contentValuesMock = mock<ContentValues>()
        // When
        val returnValue = monInterDb.insert("table", 12, contentValuesMock)
        // Then
        Mockito.verify(db).insertWithOnConflict(tableArgument.capture(), nullColumnArgument.capture(), contentValuesArgument.capture(), intArgument.capture())
        Truth.assertThat(tableArgument.value).isEqualTo("table")
        Truth.assertThat(intArgument.value).isEqualTo(12)
        Truth.assertThat(contentValuesArgument.value).isEqualTo(contentValuesMock)
        Truth.assertThat(returnValue).isEqualTo(21)
    }

    @Test
    fun should_enable_write_ahead_logging() {
        // Given
        given(db.enableWriteAheadLogging()).willReturn(true)
        // Then
        Truth.assertThat(monInterDb.enableWriteAheadLogging()).isTrue()
    }

    @Test
    fun should_disabled_write_ahead_logging() {
        // When
        monInterDb.disableWriteAheadLogging()
        // Then
        then(db).should(once()).disableWriteAheadLogging()
    }

    @Test
    fun should_be_database_integrity_ok() {
        // Given
        given(db.isDatabaseIntegrityOk()).willReturn(true)
        // Then
        Truth.assertThat(monInterDb.isDatabaseIntegrityOk).isTrue()
    }

    @Test
    fun should_enable_write_ahead_logging_enabled() {
        // Given
        given(db.isWriteAheadLoggingEnabled()).willReturn(true)
        // Then
        Truth.assertThat(monInterDb.isWriteAheadLoggingEnabled).isTrue()
    }

    @Test
    fun should_compile_statement() {
        // Given
        given(db.compileStatement(any())).willReturn(mock())
        val stringArgument = ArgumentCaptor.forClass(String::class.java)
        // When
        monInterDb.compileStatement("sql")
        // Then
        Mockito.verify(db).compileStatement(stringArgument.capture())
        Truth.assertThat(stringArgument.value).isEqualTo("sql")
    }

    @Test
    fun should_be_db_locked_by_current_thread() {
        // Given
        given(db.isDbLockedByCurrentThread()).willReturn(true)
        // Then
        Truth.assertThat(monInterDb.isDbLockedByCurrentThread).isTrue()
    }

    @Test
    fun should_set_page_size() {
        // Given
        val longArgument = ArgumentCaptor.forClass(Long::class.java)
        // When
        monInterDb.setPageSize(12)
        // Then
        Mockito.verify(db).setPageSize(longArgument.capture())
        Truth.assertThat(longArgument.value).isEqualTo(12)
    }

    @Test
    fun should_end_transaction() {
        // When
        monInterDb.endTransaction()
        // Then
        then(db).should(once()).endTransaction()
    }

    @Test
    fun should_begin_transaction() {
        // When
        monInterDb.beginTransaction()
        // Then
        then(db).should(once()).beginTransaction()
    }

    @Test
    fun should_get_max_size() {
        // Given
        given(db.getMaximumSize()).willReturn(21)
        // Then
        Truth.assertThat(monInterDb.maximumSize).isEqualTo(21)
    }

    @Test
    fun should_be_open() {
        // Given
        given(db.isOpen()).willReturn(true)
        // Then
        Truth.assertThat(monInterDb.isOpen).isTrue()
    }

    @Test
    fun should_get_attached_dbs() {
        // Given
        val expected = mutableListOf(Pair("first", "second"))
        given(db.getAttachedDbs()).willReturn(expected)
        // Then
        Truth.assertThat(monInterDb.attachedDbs).isEqualTo(expected)
    }

    @Test
    fun should_get_version() {
        // Given
        given(db.getVersion()).willReturn(3)
        // Then
        Truth.assertThat(monInterDb.version).isEqualTo(3)
    }

    @Test
    fun should_exec_sql() {
        // Given
        val stringArgument = ArgumentCaptor.forClass(String::class.java)
        // When
        monInterDb.execSQL("sql")
        // Then
        Mockito.verify(db).execSQL(stringArgument.capture())
        Truth.assertThat(stringArgument.value).isEqualTo("sql")
    }

    @Test
    fun should_exec_sql2() {
        // Given
        val stringArgument = ArgumentCaptor.forClass(String::class.java)
        val arrayArgument = ArgumentCaptor.forClass(Array<Any>::class.java)
        // When
        monInterDb.execSQL("sql", arrayOf("arg"))
        // Then
        Mockito.verify(db).execSQL(stringArgument.capture(), arrayArgument.capture())
        Truth.assertThat(stringArgument.value).isEqualTo("sql")
        Truth.assertThat(arrayArgument.value).isEqualTo(arrayOf("arg"))
    }

    @Test
    fun should_yield_if_contented_safely() {
        // Given
        given(db.yieldIfContendedSafely()).willReturn(true)
        // Then
        Truth.assertThat(monInterDb.yieldIfContendedSafely()).isTrue()
    }

    @Test
    fun should_yield_if_contented_safely2() {
        // Given
        given(db.yieldIfContendedSafely(any())).willReturn(true)
        val longArgument = ArgumentCaptor.forClass(Long::class.java)
        // When
        val returnValue = monInterDb.yieldIfContendedSafely(12)
        // Then
        Truth.assertThat(returnValue).isTrue()
        Mockito.verify(db).yieldIfContendedSafely(longArgument.capture())
        Truth.assertThat(longArgument.value).isEqualTo(12)
    }

    @Test
    fun should_close() {
        // When
        monInterDb.close()
        // Then
        then(db).should(once()).close()
    }

    @Test
    fun should_delete() {
        // Given
        given(db.delete(any(), any(), any())).willReturn(21)
        val tableArgument = ArgumentCaptor.forClass(String::class.java)
        val clauseArgument = ArgumentCaptor.forClass(String::class.java)
        val argsArgument = ArgumentCaptor.forClass(Array<String>::class.java)
        // When
        val returnValue = monInterDb.delete("table", "where", arrayOf("arg"))
        // Then
        Mockito.verify(db).delete(tableArgument.capture(), clauseArgument.capture(), argsArgument.capture())
        Truth.assertThat(tableArgument.value).isEqualTo("table")
        Truth.assertThat(clauseArgument.value).isEqualTo("where")
        Truth.assertThat(argsArgument.value).isEqualTo(arrayOf("arg"))
        Truth.assertThat(returnValue).isEqualTo(21)
    }

    @Test
    fun should_need_upgrade() {
        // Given
        given(db.needUpgrade(any())).willReturn(true)
        val intArgument = ArgumentCaptor.forClass(Int::class.java)
        // When
        val returnValue = monInterDb.needUpgrade(12)
        // Then
        Truth.assertThat(returnValue).isTrue()
        Mockito.verify(db).needUpgrade(intArgument.capture())
        Truth.assertThat(intArgument.value).isEqualTo(12)
    }

    @Test
    fun should_set_max_sql_cache_size() {
        // Given
        val intArgument = ArgumentCaptor.forClass(Int::class.java)
        // When
        monInterDb.setMaxSqlCacheSize(12)
        // Then
        Mockito.verify(db).setMaxSqlCacheSize(intArgument.capture())
        Truth.assertThat(intArgument.value).isEqualTo(12)
    }

    @Test
    fun should_set_foreign_key_constraints_enabled() {
        // Given
        val booleanArgument = ArgumentCaptor.forClass(Boolean::class.java)
        // When
        monInterDb.setForeignKeyConstraintsEnabled(true)
        // Then
        Mockito.verify(db).setForeignKeyConstraintsEnabled(booleanArgument.capture())
        Truth.assertThat(booleanArgument.value).isTrue()
    }

    @Test
    fun should_begin_transaction_non_exclusive() {
        // When
        monInterDb.beginTransactionNonExclusive()
        // Then
        then(db).should(once()).beginTransactionNonExclusive()
    }

    @Test
    fun should_set_transaction_successfull() {
        // When
        monInterDb.setTransactionSuccessful()
        // Then
        then(db).should(once()).setTransactionSuccessful()
    }

    @Test
    fun should_set_version() {
        // Given
        val intArgument = ArgumentCaptor.forClass(Int::class.java)
        // When
        monInterDb.setVersion(12)
        // Then
        Mockito.verify(db).setVersion(intArgument.capture())
        Truth.assertThat(intArgument.value).isEqualTo(12)
    }

    @Test
    fun should_in_transaction() {
        // Given
        given(db.inTransaction()).willReturn(true)
        // Then
        Truth.assertThat(monInterDb.inTransaction()).isTrue()
    }

    @Test
    fun should_be_read_only() {
        // Given
        given(db.isReadOnly).willReturn(true)
        // Then
        Truth.assertThat(monInterDb.isReadOnly).isTrue()
    }

    @Test
    fun should_get_path() {
        // Given
        given(db.path).willReturn("path")
        // Then
        Truth.assertThat(monInterDb.path).isEqualTo("path")
    }

    @Test
    fun should_get_page_size() {
        // Given
        given(db.pageSize).willReturn(12)
        // Then
        Truth.assertThat(monInterDb.pageSize).isEqualTo(12)
    }
}