package com.intermarche.moninter.domain.remoteconfig.remotePilotPdv

import android.annotation.SuppressLint
import com.intermarche.moninter.domain.remoteconfig.PilotPdv
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.ext.rx.ItmSchedulers
import timber.log.Timber

class GetRemotePilotPdvUseCase(private val remotePilotPdvRepo: RemotePilotPdvRepo) {
    private var pilotPdv: PilotPdv? = null

    @SuppressLint("CheckResult")
    fun execute() {
        remotePilotPdvRepo.getPilotPdvList()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               pilotPdv = it
                           }, { Timber.e(it) })
    }

    fun getPilotPdv() = pilotPdv
}