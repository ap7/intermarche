package com.intermarche.moninter.data.local

class Transaction(private val db: MonInterDatabase) {
    fun run(block: () -> Unit) {
        db.runInTransaction(block)
    }
}
