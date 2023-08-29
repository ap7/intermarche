package com.intermarche.moninter.startup

import android.content.Context
import androidx.startup.Initializer
import com.intermarche.moninter.app.data.ProductCategoryRefreshStrategy
import com.intermarche.moninter.di.DaggerComponentInjector
import javax.inject.Inject

class ProductCategoryRefreshStrategyInitializer : Initializer<ProductCategoryRefreshStrategy> {
    @Inject
    lateinit var productCategoryRefreshStrategy: ProductCategoryRefreshStrategy

    override fun create(context: Context): ProductCategoryRefreshStrategy {
        DaggerComponentInjector.appComponent().inject(this)
        return productCategoryRefreshStrategy
    }

    override fun dependencies(): MutableList<Class<out Initializer<*>>> {
        return mutableListOf(DaggerStartup::class.java, ConsentManagerInitializer::class.java)
    }
}
