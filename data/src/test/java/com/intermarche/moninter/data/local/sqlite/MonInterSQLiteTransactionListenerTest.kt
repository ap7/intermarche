package com.intermarche.moninter.data.local.sqlite

import android.database.sqlite.SQLiteTransactionListener
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import org.junit.Before
import org.junit.Test

class MonInterSQLiteTransactionListenerTest {

    private lateinit var listener: SQLiteTransactionListener
    private lateinit var monInterListener: MonInterSqliteDatabase.MonInterSQLiteTransactionListener

    @Before
    fun before() {
        listener = mock()
        monInterListener = MonInterSqliteDatabase.MonInterSQLiteTransactionListener(listener)
    }

    @Test
    fun should_call_on_commit() {
        // When
        monInterListener.onCommit()
        // Then
        then(listener).should(once()).onCommit()
    }

    @Test
    fun should_call_on_rollback() {
        // When
        monInterListener.onRollback()
        // Then
        then(listener).should(once()).onRollback()
    }

    @Test
    fun should_call_on_begin() {
        // When
        monInterListener.onBegin()
        // Then
        then(listener).should(once()).onBegin()
    }
}