package com.intermarche.moninter.data.scan

import android.content.Context
import com.google.gson.Gson

class ScanHistoryDao(context: Context) {

    companion object {
        private const val LAST_EAN_SCANNED = "last_ean_scanned"
        private const val MAX_SIZE = 10
    }

    private val sharedPref = context.getSharedPreferences("scan_history", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getLastEansScanned(): List<String> {
        val listEans = sharedPref.getString(LAST_EAN_SCANNED, "[]")
        return gson.fromJson(listEans, Array<String>::class.java).toList()
    }

    private fun saveEansScanned(list: List<String>) {
        sharedPref.edit().putString(
            LAST_EAN_SCANNED,
            gson.toJson(list.takeLast(MAX_SIZE)).toString(),
        ).apply()
    }

    fun saveEan(newEan: String) {
        getLastEansScanned().toMutableList().apply {
            if (contains(newEan)) remove(newEan)
            add(newEan)
            saveEansScanned(this)
        }
    }

    fun resetEanScanned() {
        sharedPref.edit().clear().apply()
    }

    fun deleteEan(ean: String) {
        getLastEansScanned().toMutableList().apply {
            remove(ean)
            saveEansScanned(this)
        }
    }
}
