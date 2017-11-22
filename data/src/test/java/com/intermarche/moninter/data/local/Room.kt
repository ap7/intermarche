package com.intermarche.moninter.data.local

import android.arch.persistence.room.Room
import org.robolectric.RuntimeEnvironment

fun createDatabase(): MonInterDatabase = Room.inMemoryDatabaseBuilder(
        RuntimeEnvironment.application,
        MonInterDatabase::class.java)
        .allowMainThreadQueries()
        .build()