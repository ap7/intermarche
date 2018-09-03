package com.intermarche.moninter.domain.store.prospectus

data class Prospectus(val pages: List<ProspectusPage>) {
    data class ProspectusPage(val pageImageUrl: String)
}
