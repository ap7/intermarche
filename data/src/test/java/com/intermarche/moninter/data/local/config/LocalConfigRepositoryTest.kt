package com.intermarche.moninter.data.local.config

import android.app.Application
import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.data.local.MonInterDatabase
import com.intermarche.moninter.data.utils.createDatabase
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [Build.VERSION_CODES.P])
class LocalConfigRepositoryTest {

    private lateinit var db: MonInterDatabase
    private lateinit var repository: LocalConfigRepository

    @Before
    fun before() {
        db = createDatabase()
        repository = LocalConfigRepository(db.configDao())
    }

    @After
    fun after() {
        db.close()
    }

    @Test
    fun should_save_config() {
        // When
        repository.saveConfig(CONFIGURATION_KEY, "value")
        // Then
        val value = repository.getConfigValue(CONFIGURATION_KEY)
        Truth.assertThat(value).isNotNull()
        Truth.assertThat(value).isEqualTo("value")
    }

    @Test
    fun should_get_config_value() {
        // Given
        repository.saveConfig(CONFIGURATION_KEY, "value")
        // When
        val value = repository.getConfigValue(CONFIGURATION_KEY)
        // Then
        Truth.assertThat(value).isEqualTo("value")
    }

    @Test
    fun should_delete_config_value() {
        // Given
        repository.saveConfig(CONFIGURATION_KEY, "value")
        // When
        repository.deleteConfig(CONFIGURATION_KEY)
        // Then
        Truth.assertThat(repository.getConfigValue(CONFIGURATION_KEY)).isNull()
    }
}

private val CONFIGURATION_KEY = ConfigurationKey.LAST_PRODUCT_CATEGORY_RESPONSE_HASH
