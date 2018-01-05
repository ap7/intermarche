package com.intermarche.moninter.domain.versioning

import com.google.common.truth.Truth
import org.junit.Test

class AppVersionInfosRulesTest {

    @Test
    fun should_update_optional() {
        val infos = AppVersionInfos(AppVersionInfos.Status.OPTIONAL_UPDATE, "version", "url", null)
        Truth.assertThat(infos.isUpdateAvailable).isTrue()
    }

    @Test
    fun should_update_mandatory() {
        val infos = AppVersionInfos(AppVersionInfos.Status.MANDATORY_UPDATE, "version", "url", null)
        Truth.assertThat(infos.isUpdateAvailable).isTrue()
    }

    @Test
    fun should_not_update_blocked() {
        val infos = AppVersionInfos(AppVersionInfos.Status.BLOCKED, "version", "url", null)
        Truth.assertThat(infos.isUpdateAvailable).isFalse()
    }

    @Test
    fun should_not_update_up_to_date() {
        val infos = AppVersionInfos(AppVersionInfos.Status.UP_TO_DATE, "version", "url", null)
        Truth.assertThat(infos.isUpdateAvailable).isFalse()
    }

}