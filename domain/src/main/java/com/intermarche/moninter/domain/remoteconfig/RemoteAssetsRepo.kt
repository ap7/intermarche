package com.intermarche.moninter.domain.remoteconfig

import android.net.Uri
import io.reactivex.Observable

interface RemoteAssetsRepo {
    fun fetchRemoteAsset(path: String): Observable<Uri>
}
