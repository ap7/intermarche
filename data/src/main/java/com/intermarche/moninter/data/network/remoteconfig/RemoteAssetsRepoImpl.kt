package com.intermarche.moninter.data.network.remoteconfig

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.intermarche.moninter.domain.remoteconfig.RemoteAssetsRepo
import io.reactivex.Observable
import io.reactivex.subjects.PublishSubject

class RemoteAssetsRepoImpl : RemoteAssetsRepo {

    override fun fetchRemoteAsset(path: String): Observable<Uri> {
        val publisher: PublishSubject<Uri> = PublishSubject.create()
        FirebaseStorage.getInstance().reference.child(path).downloadUrl.addOnSuccessListener {
            publisher.onNext(it)
        }.addOnFailureListener {
            publisher.onError(it)
        }
        return publisher
    }

}