package com.intermarche.moninter.data.network.home

import android.content.res.AssetManager
import com.google.gson.GsonBuilder
import com.intermarche.moninter.domain.home.TGTGLink
import com.intermarche.moninter.domain.home.TGTGRepository
import io.reactivex.Observable
import io.reactivex.Single
import java.io.FileNotFoundException
import java.io.InputStream

class TGTGRepositoryImplLegacy(val assetManager: AssetManager) : TGTGRepository {

    private val tgtgFileName = "tgtg.json"

    override fun getTGTGLinks(pdvId: String): Observable<TGTGLink> {
        return Observable.fromCallable {
            val tgtgJson = getJsonFromFile(assetManager, tgtgFileName)
            GsonBuilder().create().fromJson(tgtgJson, Array<TGTGLink>::class.java)
        }.map { tgtgList ->
            tgtgList.find { it.itmId == pdvId } ?: error("No link found for $pdvId")
        }
    }

    private fun getJsonFromFile(assetManager: AssetManager, tgtgFileName: String): String {
        val inputStream: InputStream = assetManager.open(tgtgFileName)
        return inputStream.bufferedReader().use { it.readText() }
    }
}
