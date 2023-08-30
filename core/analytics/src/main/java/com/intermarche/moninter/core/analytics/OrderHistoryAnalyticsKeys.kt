package com.intermarche.moninter.core.analytics

object OrderHistoryAnalyticsKeys {
    const val INTERACTION_MORE_MENU_MON_COMPTE = "interaction_more_menu_mon_compte"

    sealed class MoreMenuAction(val key: String) {
        object DownloadInvoice : MoreMenuAction("telecharger_facture")
        object PackageTracking : MoreMenuAction("suivi_colis")
        object AddToCalendar : MoreMenuAction("ajouter_au_calendrier")
        object VendorPage : MoreMenuAction("voir_page_vendeur")
    }
}
