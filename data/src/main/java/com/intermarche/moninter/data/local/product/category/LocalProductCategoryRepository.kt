package com.intermarche.moninter.data.local.product.category

import com.intermarche.moninter.data.local.config.ConfigurationKey
import com.intermarche.moninter.data.local.config.LocalConfigRepository
import com.intermarche.moninter.data.local.sqlite.Transaction
import com.intermarche.moninter.data.network.product.category.ProductCategoryJson
import com.intermarche.moninter.domain.product.category.ProductCategory
import io.reactivex.Observable

class LocalProductCategoryRepository(
    private val transaction: Transaction,
    private val categoryDao: ProductCategoryDao,
    private val configRepository: LocalConfigRepository,
) {

    fun getLastHash(): String? {
        return configRepository.getConfigValue(ConfigurationKey.LAST_PRODUCT_CATEGORY_RESPONSE_HASH)
    }

    @Throws(Exception::class)
    fun saveCategories(hash: String, categories: List<ProductCategoryJson>) {
        transaction.run {
            configRepository.saveConfig(ConfigurationKey.LAST_PRODUCT_CATEGORY_RESPONSE_HASH, hash)
            categoryDao.replaceAll(categories.toEntities())
        }
    }

    fun clear() {
        transaction.run {
            configRepository.deleteConfig(ConfigurationKey.LAST_PRODUCT_CATEGORY_RESPONSE_HASH)
            categoryDao.deleteAll()
        }
    }

    fun observeRootCategories(): Observable<List<ProductCategory>> {
        return categoryDao.getRootCategories()
            .map { categories -> categories.map { it.toCategory() } }.toObservable()
    }

    fun observeCategories(parent: ProductCategory): Observable<List<ProductCategory>> {
        return categoryDao.getCategories(parent.id)
            .map { categories -> categories.map { it.toCategory() } }.toObservable()
    }

    fun observeCategories(): Observable<List<ProductCategory>> {
        return categoryDao.getCategories().map { categories -> categories.map { it.toCategory() } }
            .toObservable()
    }

    fun observeCategoryEntities(): Observable<List<ProductCategoryEntity>> {
        return categoryDao.getCategories().toObservable()
    }
}
