package com.intermarche.moninter.data.local.product.category

import android.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth
import com.intermarche.moninter.data.local.MonInterDatabase
import com.intermarche.moninter.data.local.Transaction
import com.intermarche.moninter.data.local.config.LocalConfigRepository
import com.intermarche.moninter.data.local.createDatabase
import com.intermarche.moninter.data.network.product.category.ProductCategoryJson
import com.intermarche.moninter.domain.product.category.ProductCategory
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LocalProductCategoryRepositoryTest {

    private lateinit var db: MonInterDatabase
    private lateinit var repository: LocalProductCategoryRepository

    @JvmField @Rule val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Before
    fun before() {
        db = createDatabase()
        repository = LocalProductCategoryRepository(Transaction(db),
                                                    db.productCategoryDao(),
                                                    LocalConfigRepository(db.configDao()))
    }

    @After
    fun after() {
        db.close()
    }

    @Test
    fun should_get_hash() {
        // Given
        repository.saveCategories("12", listOf())
        // Then
        Truth.assertThat(repository.getLastHash()).isEqualTo("12")
    }

    @Test
    fun should_observe_root_categories() {
        // Given
        val observer = repository.observeRootCategories().test()
        // When
        repository.saveCategories("12", listOf(json1))
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(2)
                .assertValues(listOf(), listOf(category1))
    }

    @Test
    fun should_observe_sub_categories() {
        // Given
        val observer = repository.observeCategories(parent = category1).test()
        // When
        repository.saveCategories("12", listOf(json1))
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(2)
                .assertValues(listOf(), listOf(category2))
    }
}

private val json2 = ProductCategoryJson(2, "name2", "url2", 2, listOf())
private val json1 = ProductCategoryJson(1, "name1", "url1", 0, listOf(json2))
private val category2 = ProductCategory(2, "name2", "url2", 2, false)
private val category1 = ProductCategory(1, "name1", "url1", 0, true)
