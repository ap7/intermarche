package com.intermarche.moninter.domain.versioning

import com.google.common.truth.Truth
import org.junit.Test

class AppVersionInfosRulesTest {

    @Test
    fun should_update_available() {
        val infos = AppVersionInfos("version", AppVersionInfos.UpdateInfos(false, "", "", ""))
        Truth.assertThat(infos.isUpdateAvailable).isTrue()
    }

    @Test
    fun should_not_update_available() {
        val infos = AppVersionInfos("version", null)
        Truth.assertThat(infos.isUpdateAvailable).isFalse()
    }

    @Test
    fun should_update_mandatory() {
        val infos = AppVersionInfos("version", AppVersionInfos.UpdateInfos(true, "", "", ""))
        Truth.assertThat(infos.isUpdateMandatory).isTrue()
    }

    @Test
    fun should_not_update_mandatory() {
        val infos = AppVersionInfos("version", AppVersionInfos.UpdateInfos(false, "", "", ""))
        Truth.assertThat(infos.isUpdateMandatory).isFalse()
    }

    @Test
    fun should_not_update_mandatory_when_not_available() {
        val infos = AppVersionInfos("version", null)
        Truth.assertThat(infos.isUpdateMandatory).isFalse()
    }
}