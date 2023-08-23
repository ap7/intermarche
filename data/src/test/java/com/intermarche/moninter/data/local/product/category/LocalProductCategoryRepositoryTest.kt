package com.intermarche.moninter.data.local.product.category

import android.app.Application
import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth
import com.intermarche.moninter.data.local.MonInterDatabase
import com.intermarche.moninter.data.local.config.LocalConfigRepository
import com.intermarche.moninter.data.local.sqlite.Transaction
import com.intermarche.moninter.data.utils.createDatabase
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [Build.VERSION_CODES.P])
class LocalProductCategoryRepositoryTest {

    private lateinit var db: MonInterDatabase
    private lateinit var repository: LocalProductCategoryRepository
    private lateinit var data: Data

    @JvmField
    @Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Before
    fun before() {
        db = createDatabase()
        repository = LocalProductCategoryRepository(
            Transaction(db),
            db.productCategoryDao(),
            LocalConfigRepository(db.configDao()),
        )
        data = Data()
    }

    @After
    fun after() {
        db.close()
    }

    @Test
    fun should_get_hash() {
        // When
        repository.saveCategories("12", listOf())
        // Then
        Truth.assertThat(repository.getLastHash()).isEqualTo("12")
    }

    @Test
    fun should_observe_root_categories() {
        // Given
        val observer = repository.observeRootCategories().test()
        // When
        repository.saveCategories("12", listOf(data.json.category1))
        // Then
        observer.assertNotComplete()
            .assertNoErrors()
            .assertValueCount(2)
            .assertValues(listOf(), listOf(data.domain.category1))
    }

    @Test
    fun should_observe_sub_categories() {
        // Given
        val observer = repository.observeCategories(parent = data.domain.category1).test()
        // When
        repository.saveCategories("12", listOf(data.json.category1))
        // Then
        observer.assertNotComplete()
            .assertNoErrors()
            .assertValueCount(2)
            .assertValues(listOf(), listOf(data.domain.category2))
    }

    @Test
    fun should_observe_categories() {
        // Given
        val observer = repository.observeCategories().test()
        // When
        repository.saveCategories("12", listOf(data.json.category4))
        // Then
        observer.assertNotComplete()
            .assertNoErrors()
            .assertValueCount(2)
            .assertValues(
                listOf(),
                listOf(data.domain.category1, data.domain.category2, data.domain.category4),
            )
    }

    @Test
    fun should_observe_categories_with_shop_id() {
        // Given
        val observer = repository.observeCategories().test()
        // When
        repository.saveCategories("13", listOf(data.json.category5))
        // Then
        observer.assertNotComplete()
            .assertNoErrors()
            .assertValueCount(2)
            .assertValues(
                listOf(),
                listOf(data.domain.category5),
            )
    }

    @Test
    fun should_clear() {
        // Given
        repository.saveCategories("12", listOf(data.json.category1))
        // When
        repository.clear()
        // Then
        repository.observeRootCategories()
            .test()
            .assertValueCount(1)
            .assertValue(listOf())
    }
}
