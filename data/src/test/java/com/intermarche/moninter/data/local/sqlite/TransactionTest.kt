package com.intermarche.moninter.data.local.sqlite

import com.intermarche.moninter.data.local.MonInterDatabase
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TransactionTest {

    @Test
    fun should_run_db_transaction() {
        //Given
        val db = mock<MonInterDatabase>()
        // When
        Transaction(db).run(mock())
        // Then
        then(db).should(once()).runInTransaction(any())
    }
}