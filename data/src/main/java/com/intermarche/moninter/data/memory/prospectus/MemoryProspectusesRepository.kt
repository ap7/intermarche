package com.intermarche.moninter.data.memory.prospectus

import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import io.reactivex.Single
import org.threeten.bp.ZonedDateTime

class MemoryProspectusRepository() : ProspectusRepository {

    override fun getProspectuses(storeId: String): Single<List<Prospectus>> = filledList()

    private fun emptyList() = Single.create<List<Prospectus>> { emitter -> emitter.onSuccess(listOf<Prospectus>()) }
    private fun filledList() = Single.create<List<Prospectus>> { emitter -> emitter.onSuccess((1..5).map { prospectus() }) }
    private fun error() = Single.error<Exception>(Exception())
}

private fun prospectus() = Prospectus(name = "Le plus grand des petits déjeuners",
                              thumbnailUrl = "http://webresizer.com/images2/bird1_before.jpg",
                              validityStartDate = ZonedDateTime.now().minusDays(5),
                              validityEndDate = ZonedDateTime.now().plusDays(5),
                              catalogUrl = "http://google.fr")