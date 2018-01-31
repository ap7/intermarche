package com.intermarche.moninter.data.utils

import android.arch.persistence.room.Room
import android.content.Context
import com.intermarche.moninter.data.local.DaoProvider
import com.intermarche.moninter.data.local.MonInterDatabase
import com.intermarche.moninter.data.local.cart.ShoppingCartEventDao
import com.intermarche.moninter.data.local.cart.ShoppingCartItemDao
import com.intermarche.moninter.data.local.config.ConfigDao
import com.intermarche.moninter.data.local.product.ProductEntityDao
import com.intermarche.moninter.data.local.product.category.ProductCategoryDao
import org.junit.rules.ExternalResource

class DatabaseRule(private val getContext: () -> Context) : ExternalResource(), DaoProvider {

    private lateinit var db: MonInterDatabase

    override fun shoppingCartEventDao(): ShoppingCartEventDao = db.shoppingCartEventDao()

    override fun shoppingCartItemDao(): ShoppingCartItemDao = db.shoppingCartItemDao()

    override fun productDao(): ProductEntityDao = db.productDao()

    override fun productCategoryDao(): ProductCategoryDao = db.productCategoryDao()

    override fun configDao(): ConfigDao = db.configDao()

    override fun before() {
        db = Room.inMemoryDatabaseBuilder(getContext(), MonInterDatabase::class.java)
                .allowMainThreadQueries()
                .build()
    }

    override fun after() {
        db.close()
    }
}