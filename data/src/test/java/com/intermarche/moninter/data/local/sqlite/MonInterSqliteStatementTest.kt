package com.intermarche.moninter.data.local.sqlite

import com.google.common.truth.Truth
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.verify
import org.sqlite.database.sqlite.SQLiteStatement

class MonInterSqliteStatementTest {

    private lateinit var statement: SQLiteStatement
    private lateinit var monInterSqliteStatement: MonInterSqliteStatement

    @Before
    fun before() {
        statement = mock()
        monInterSqliteStatement = MonInterSqliteStatement(statement)
    }

    @Test
    fun should_call_bind_long() {
        // Given
        val intArgument = ArgumentCaptor.forClass(Int::class.java)
        val longArgument = ArgumentCaptor.forClass(Long::class.java)
        // When
        monInterSqliteStatement.bindLong(10, 20)
        // Then
        verify(statement).bindLong(intArgument.capture(), longArgument.capture())
        Truth.assertThat(intArgument.value).isEqualTo(10)
        Truth.assertThat(longArgument.value).isEqualTo(20)
    }

    @Test
    fun should_bind_string() {
        // Given
        val intArgument = ArgumentCaptor.forClass(Int::class.java)
        val stringArgument = ArgumentCaptor.forClass(String::class.java)
        // When
        monInterSqliteStatement.bindString(10, "valeur")
        // Then
        verify(statement).bindString(intArgument.capture(), stringArgument.capture())
        Truth.assertThat(intArgument.value).isEqualTo(10)
        Truth.assertThat(stringArgument.value).isEqualTo("valeur")
    }

    @Test
    fun should_bind_double() {
        // Given
        val intArgument = ArgumentCaptor.forClass(Int::class.java)
        val doubleArgument = ArgumentCaptor.forClass(Double::class.java)
        // When
        monInterSqliteStatement.bindDouble(10, 20.12)
        // Then
        verify(statement).bindDouble(intArgument.capture(), doubleArgument.capture())
        Truth.assertThat(intArgument.value).isEqualTo(10)
        Truth.assertThat(doubleArgument.value).isEqualTo(20.12)
    }

    @Test
    fun should_bind_blob() {
        // Given
        val intArgument = ArgumentCaptor.forClass(Int::class.java)
        val byteArrayArgument = ArgumentCaptor.forClass(ByteArray::class.java)
        // When
        monInterSqliteStatement.bindBlob(10, ByteArray(12))
        // Then
        verify(statement).bindBlob(intArgument.capture(), byteArrayArgument.capture())
        Truth.assertThat(intArgument.value).isEqualTo(10)
        Truth.assertThat(byteArrayArgument.value).isEqualTo(ByteArray(12))
    }

    @Test
    fun should_bind_null() {
        // Given
        val intArgument = ArgumentCaptor.forClass(Int::class.java)
        // When
        monInterSqliteStatement.bindNull(10)
        // Then
        verify(statement).bindNull(intArgument.capture())
        Truth.assertThat(intArgument.value).isEqualTo(10)
    }

    @Test
    fun should_simple_query_for_long() {
        // Given
        given(statement.simpleQueryForLong()).willReturn(21)
        // Then
        Truth.assertThat(monInterSqliteStatement.simpleQueryForLong()).isEqualTo(21)
    }

    @Test
    fun should_simple_query_for_string() {
        // Given
        given(statement.simpleQueryForString()).willReturn("valeur")
        // Then
        Truth.assertThat(monInterSqliteStatement.simpleQueryForString()).isEqualTo("valeur")
    }

    @Test
    fun should_clear_bindings() {
        // When
        monInterSqliteStatement.clearBindings()
        // Then
        then(statement).should(once()).clearBindings()
    }

    @Test
    fun should_execute() {
        // When
        monInterSqliteStatement.execute()
        // Then
        then(statement).should(once()).execute()
    }

    @Test
    fun should_execute_insert() {
        // Given
        given(statement.executeInsert()).willReturn(21)
        // Then
        Truth.assertThat(monInterSqliteStatement.executeInsert()).isEqualTo(21)
    }

    @Test
    fun should_execute_update_delete() {
        // Given
        given(statement.executeUpdateDelete()).willReturn(21)
        // Then
        Truth.assertThat(monInterSqliteStatement.executeUpdateDelete()).isEqualTo(21)
    }

    @Test
    fun should_close() {
        // When
        monInterSqliteStatement.close()
        // Then
        then(statement).should(once()).close()
    }
}