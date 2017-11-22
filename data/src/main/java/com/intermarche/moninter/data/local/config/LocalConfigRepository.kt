package com.intermarche.moninter.data.local.config

class LocalConfigRepository(private val dao: ConfigDao) {

    fun saveConfig(key: ConfigurationKey, value: String) {
        dao.insertOrUpdate(ConfigEntity(key.value, value))
    }

    fun getConfigValue(key: ConfigurationKey): String? {
        return dao.getValue(key.value)
    }

    fun deleteConfig(key: ConfigurationKey) {
        dao.delete(key.value)
    }
}
