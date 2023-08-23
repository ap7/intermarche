package com.intermarche.moninter.data.remotedatabase

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

class RemoteDataBaseContract(baseUrl: String) {

    private val firebaseDatabase =
        FirebaseDatabase.getInstance(baseUrl)

    fun observeValue(key: String): SharedFlow<Map<*, *>?> {
        val mutableSharedFlow: MutableSharedFlow<Map<*, *>?> = MutableSharedFlow(
            replay = 1,
            extraBufferCapacity = 1,
            onBufferOverflow = BufferOverflow.DROP_OLDEST,
        )

        firebaseDatabase.getReference(key).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                mutableSharedFlow.tryEmit(snapshot.value as? Map<*, *>)
            }

            override fun onCancelled(error: DatabaseError) {
                mutableSharedFlow.tryEmit(null)
            }
        })
        return mutableSharedFlow
    }
}
