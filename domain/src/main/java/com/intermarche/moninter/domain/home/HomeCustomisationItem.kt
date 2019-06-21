package com.intermarche.moninter.domain.home

enum class HomeCustomisationItem(val title: String, var isEnabled: Boolean, val keyLocal: String) {
    RAYONS("nos rayons", true, "rayons"),
    LOYALTY("Fidélité", true, "loyalty"),
    PROSPECTUS("Prospectus", true, "prospectus")
}