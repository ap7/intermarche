package com.intermarche.moninter.data.local.sqlite

import com.intermarche.moninter.data.local.MonInterDatabase

class Transaction(private val db: MonInterDatabase) {
    fun run(block: () -> Unit) {
        db.runInTransaction(block)
    }
}
