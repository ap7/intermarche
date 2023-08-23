package com.intermarche.moninter.data.network.dmp

import com.intermarche.moninter.domain.dmp.DmpRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Completable

class DmpRepositoryImp(private val dmpApi: DmpApi) : DmpRepository {
    override fun sendTag(uid: String, tag: String, consent: String?, grpd: Boolean): Completable {
        return dmpApi.sendDmpTag(
            wamid = "7480",
            uid = uid,
            tagJson = tag,
            consent = consent,
            gdpr = if (grpd) 1 else 0,
        )
            .subscribeOn(ItmSchedulers.io())
    }
}
