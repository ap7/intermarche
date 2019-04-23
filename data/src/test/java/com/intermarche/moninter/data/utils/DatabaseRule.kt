package com.intermarche.moninter.data.utils

import androidx.room.Room
import android.content.Context
import com.intermarche.moninter.data.cart.ShoppingCartItemsDao
import com.intermarche.moninter.data.local.DaoProvider
import com.intermarche.moninter.data.local.MonInterDatabase
import com.intermarche.moninter.data.local.config.ConfigDao
import com.intermarche.moninter.data.local.product.category.ProductCategoryDao
import com.intermarche.moninter.data.search.UserQueryDao
import org.junit.rules.ExternalResource

class DatabaseRule(private val getContext: () -> Context) : ExternalResource(), DaoProvider {
    override fun userQueryDao(): UserQueryDao {
        return db.userQueryDao()
    }

    private lateinit var db: MonInterDatabase

    override fun shoppingCartItemsDao(): ShoppingCartItemsDao = db.shoppingCartItemsDao()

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