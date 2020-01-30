package com.intermarche.moninter.data.network.home

import android.content.res.AssetManager
import com.google.gson.GsonBuilder
import com.intermarche.moninter.domain.home.TGTGLink
import com.intermarche.moninter.domain.home.TGTGRepository
import io.reactivex.Single
import java.io.FileNotFoundException
import java.io.InputStream

class TGTGRepositoryImpl(val assetManager: AssetManager, val tgtgFileName : String) : TGTGRepository {

    override fun getTGTGLinks(): Single<List<TGTGLink>> {
        return try {
            val tgtgJson = getJsonFromFile(assetManager, tgtgFileName)
            val tgtgLinks = GsonBuilder().create().fromJson(tgtgJson,Array<TGTGLink>::class.java).toList()
            Single.just(tgtgLinks)
        } catch (exception: FileNotFoundException) {
            Single.error(exception)
        }
    }

    private fun getJsonFromFile(assetManager: AssetManager, tgtgFileName : String): String {
        val inputStream: InputStream = assetManager.open(tgtgFileName)
        return inputStream.bufferedReader().use { it.readText() }
    }
}
