package com.intermarche.moninter.data.local.sqlite

import com.google.common.truth.Truth
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito
import org.sqlite.database.sqlite.SQLiteProgram

class MonInterSqliteProgramTest {

    private lateinit var program: SQLiteProgram
    private lateinit var monInterSqlProgram: MonInterSqliteProgram

    @Before
    fun before() {
        program = mock()
        monInterSqlProgram = MonInterSqliteProgram(program)
    }

    @Test
    fun should_call_bind_long() {
        // Given
        val intArgument = ArgumentCaptor.forClass(Int::class.java)
        val longArgument = ArgumentCaptor.forClass(Long::class.java)
        // When
        monInterSqlProgram.bindLong(10, 20)
        // Then
        Mockito.verify(program).bindLong(intArgument.capture(), longArgument.capture())
        Truth.assertThat(intArgument.value).isEqualTo(10)
        Truth.assertThat(longArgument.value).isEqualTo(20)
    }

    @Test
    fun should_bind_string() {
        // Given
        val intArgument = ArgumentCaptor.forClass(Int::class.java)
        val stringArgument = ArgumentCaptor.forClass(String::class.java)
        // When
        monInterSqlProgram.bindString(10, "valeur")
        // Then
        Mockito.verify(program).bindString(intArgument.capture(), stringArgument.capture())
        Truth.assertThat(intArgument.value).isEqualTo(10)
        Truth.assertThat(stringArgument.value).isEqualTo("valeur")
    }

    @Test
    fun should_bind_double() {
        // Given
        val intArgument = ArgumentCaptor.forClass(Int::class.java)
        val doubleArgument = ArgumentCaptor.forClass(Double::class.java)
        // When
        monInterSqlProgram.bindDouble(10, 20.12)
        // Then
        Mockito.verify(program).bindDouble(intArgument.capture(), doubleArgument.capture())
        Truth.assertThat(intArgument.value).isEqualTo(10)
        Truth.assertThat(doubleArgument.value).isEqualTo(20.12)
    }

    @Test
    fun should_bind_blob() {
        // Given
        val intArgument = ArgumentCaptor.forClass(Int::class.java)
        val byteArrayArgument = ArgumentCaptor.forClass(ByteArray::class.java)
        // When
        monInterSqlProgram.bindBlob(10, ByteArray(12))
        // Then
        Mockito.verify(program).bindBlob(intArgument.capture(), byteArrayArgument.capture())
        Truth.assertThat(intArgument.value).isEqualTo(10)
        Truth.assertThat(byteArrayArgument.value).isEqualTo(ByteArray(12))
    }

    @Test
    fun should_bind_null() {
        // Given
        val intArgument = ArgumentCaptor.forClass(Int::class.java)
        // When
        monInterSqlProgram.bindNull(10)
        // Then
        Mockito.verify(program).bindNull(intArgument.capture())
        Truth.assertThat(intArgument.value).isEqualTo(10)
    }

    @Test
    fun should_clear_bindings() {
        // When
        monInterSqlProgram.clearBindings()
        // Then
        then(program).should(once()).clearBindings()
    }

    @Test
    fun should_close() {
        // When
        monInterSqlProgram.close()
        // Then
        then(program).should(once()).close()
    }
}