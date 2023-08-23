package com.intermarche.moninter.system

import com.intermarche.moninter.domain.versionstatus.VersionStatusModel
import com.intermarche.moninter.domain.versionstatus.VersionStatusRepo
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class AppVersionStatusManagerTest {

    @Mock
    lateinit var statusRepo: VersionStatusRepo

    @Test
    fun test_app_in_maintenance() {
        val versionStatusManger = AppVersionStatusManager(statusRepo)
        val currentVersion = "6.0.0"
        val versionStatusModel = VersionStatusModel(
            blockedVersions = listOf("6.0.0"),
            deprecatedVersions = listOf("6.0.0"),
            maintenance = "1",
        )

        assertEquals(
            versionStatusManger.checkConfig(currentVersion, versionStatusModel),
            AppVersionStatusManager.ApplicationVersionStatusEnum.IN_MAINTENANCE,
        )
    }

    @Test
    fun test_app_deprecated() {
        val versionStatusManger = AppVersionStatusManager(statusRepo)
        val currentVersion = "6.0.0"
        val versionStatusModel = VersionStatusModel(
            blockedVersions = listOf(),
            deprecatedVersions = listOf("6.0.0"),
            maintenance = "0",
        )

        assertEquals(
            versionStatusManger.checkConfig(currentVersion, versionStatusModel),
            AppVersionStatusManager.ApplicationVersionStatusEnum.DEPRECATED,
        )
    }

    @Test
    fun test_app_blocked() {
        val versionStatusManger = AppVersionStatusManager(statusRepo)
        val currentVersion = "6.0.0"
        val versionStatusModel = VersionStatusModel(
            blockedVersions = listOf("6.0.0"),
            deprecatedVersions = listOf(),
            maintenance = "0",
        )

        assertEquals(
            versionStatusManger.checkConfig(currentVersion, versionStatusModel),
            AppVersionStatusManager.ApplicationVersionStatusEnum.BLOCKED,
        )
    }

    @Test
    fun test_app_up_to_date() {
        val versionStatusManger = AppVersionStatusManager(statusRepo)
        val currentVersion = "6.0.0"
        val versionStatusModel = VersionStatusModel(
            blockedVersions = listOf("5.0.0"),
            deprecatedVersions = listOf("5.0.0"),
            maintenance = "0",
        )

        assertEquals(
            versionStatusManger.checkConfig(currentVersion, versionStatusModel),
            AppVersionStatusManager.ApplicationVersionStatusEnum.NONE,
        )
    }

    @Test
    fun test_app_deprecated_with_version_suffix() {
        val versionStatusManger = AppVersionStatusManager(statusRepo)
        val currentVersion = "6.0.0#RC12"
        val versionStatusModel = VersionStatusModel(
            blockedVersions = listOf(),
            deprecatedVersions = listOf("6.0.0"),
            maintenance = "0",
        )

        assertEquals(
            versionStatusManger.checkConfig(currentVersion, versionStatusModel),
            AppVersionStatusManager.ApplicationVersionStatusEnum.DEPRECATED,
        )
    }

    @Test
    fun test_app_blocked_with_version_suffix() {
        val versionStatusManger = AppVersionStatusManager(statusRepo)
        val currentVersion = "6.0.0#RC12"
        val versionStatusModel = VersionStatusModel(
            blockedVersions = listOf("6.0.0"),
            deprecatedVersions = listOf("5.0.0"),
            maintenance = "0",
        )

        assertEquals(
            versionStatusManger.checkConfig(currentVersion, versionStatusModel),
            AppVersionStatusManager.ApplicationVersionStatusEnum.BLOCKED,
        )
    }
}
