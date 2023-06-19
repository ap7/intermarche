package com.intermarche.moninter.data.local.product.category

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.intermarche.moninter.data.network.product.category.ContributionTileJson

class ContributionTileTypeConverter {
    private val gson by lazy {
        Gson()
    }

    @TypeConverter
    fun contributionTileToString(tiles: List<ContributionTileJson>?): String {
        return tiles?.let {
            gson.toJson(it)
        }.orEmpty()
    }

    @TypeConverter
    fun stringToContributionTileJson(tileJson: String?): List<ContributionTileJson> {
        return tileJson.takeUnless { it.isNullOrBlank() }?.let {
            val objectType = object : TypeToken<ArrayList<ContributionTileJson>>() {}.type
            gson.fromJson(tileJson, objectType)
        } ?: emptyList()
    }
}
