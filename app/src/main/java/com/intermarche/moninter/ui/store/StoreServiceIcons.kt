package com.intermarche.moninter.ui.store

import android.support.annotation.DrawableRes
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store

/**
 * Glue between model store service and Picto display rule.
 */
@DrawableRes fun Store.Service.getIcon(): Int = when (serviceCode) {
    "bou" -> R.drawable.ic_service_boucherie // Boucherie trad
    "let" -> R.drawable.ic_service_boite_lettres // Boîte aux lettres
    "opt" -> R.drawable.ic_service_opticien // Opticien
    "gpl" -> R.drawable.ic_service_station_gpl // GPLc
    "hif" -> R.drawable.ic_service_hifi_electromenager // Espace hifi / électroménager
    "gaz" -> R.drawable.ic_service_gaz // Gaz bouteille
    "cult" -> R.drawable.ic_service_culture_loisir // Espace culture / loisirs
    "lad" -> R.drawable.ic_service_livraison // Livraison à domicile
    "phk" -> R.drawable.ic_service_photocopies // Photocopies
    "loc" -> R.drawable.ic_service_location_utilitaire // Location utilitaires
    "gal" -> R.drawable.ic_service_galerie_marchande // Galerie marchande
    "ptc" -> R.drawable.ic_service_point_chaud // Snacking
    "pha" -> R.drawable.ic_service_pharmacie // Pharmacie
    "ccpro" -> R.drawable.ic_service_carte_carburant_pro // Carte carburant pro
    "bil" -> R.drawable.ic_service_billet // Billetterie spectacle
    "coi" -> R.drawable.ic_service_coiffeur // Coiffeur
    "kio" -> R.drawable.ic_service_bijoux // Kiosque d'Or
    "pri" -> R.drawable.ic_service_pressing // Pressing
    "lavp" -> R.drawable.ic_service_lavage_voiture_pression // Lavage auto haute pression
    "lce" -> R.drawable.ic_service_livraison_ecommerce // Livraison à domicile e-commerce
    "inpost" -> R.drawable.ic_service_consigne // Consigne Inpost
    "ess" -> R.drawable.ic_service_station // Station-service
    "fid" -> R.drawable.ic_fidelity_advantage // Carte de fidélité
    "cor" -> R.drawable.ic_service_cordonnier // Cordonnerie
    "ess24" -> R.drawable.ic_service_station_24 // Station ouverte 24 / 24
    "cle" -> R.drawable.ic_service_cles // Reproduction de clés
    "poi" -> R.drawable.ic_service_poisson // Poissonnerie trad
    "pat" -> R.drawable.ic_service_patisserie // Boulangerie / pâtisserie
    "ret" -> R.drawable.ic_service_pieton3 // Drive piéton
    "bis" -> R.drawable.ic_service_bistrot // Bistrot du Marché
    "locld" -> R.drawable.ic_service_location_long_duree // Location véhicule longue durée
    "drv" -> R.drawable.ic_service_drive_new // Drive
    "dpho" -> R.drawable.ic_service_photo_dev // Développement photo
    "LOCATION-VEHICULE-COURTE-DUREE" -> R.drawable.ic_service_location_long_duree // Location véhicule courte durée
    "LA-FRANÇAISE-DES-JEUX" -> R.drawable.ic_service_francaise_des_jeux // La Française des jeux
    "SERVICE-UZ'IT-LLD" -> R.drawable.ic_service_uzit // Service Uz'it LLD
    "SAV-BAZAR-TECHNIQUE" -> R.drawable.ic_service_sav // SAV bazar technique
    "TICKETS-RESTAURANT" -> R.drawable.ic_service_tickets_resto // Tickets restaurant
    "HOTSPOT-WIFI" -> R.drawable.ic_service_wifi // Hotspot wifi
    "BIJOUTERIE" -> R.drawable.ic_service_bijoux // Bijouterie
    "PARAPHARMACIE" -> R.drawable.ic_service_pharmacie // Parapharmacie
    "PARKING-FAMILLE" -> R.drawable.ic_service_parking_famille // Parking Famille
    "CHARCUT_TRAITEUR" -> R.drawable.ic_service_charcuterie // Charcuterie traiteur trad
    "MP_MC" -> R.drawable.ic_service_colis // Moyen colis
    "MP_GC" -> R.drawable.ic_service_colis // Grand colis
    "MP_TPC" -> R.drawable.ic_service_colis // Très petit colis
    "bra" -> R.drawable.ic_service_brasserie // Brasserie
    "dis" -> R.drawable.ic_service_billet // Distributeur de billets
    "pil" -> R.drawable.ic_service_piles_usagees // Espace collecte
    "amx" -> R.drawable.ic_service_store_carte_paiement_amex // American Express
    "fleu" -> R.drawable.ic_service_fleuriste // Fleurs et plantes
    "photoid" -> R.drawable.ic_service_photo_identite // Photos d'identité
    "lavr" -> R.drawable.ic_service_lavage_voiture_rouleau // Lavage auto rouleaux
    "pre" -> R.drawable.ic_service_presse // Presse
    "FR_IM_T_L_PHONIE" -> R.drawable.ic_service_telephone // téléphonie
    "LOCATION-DE-MATERIEL" -> R.drawable.ic_service_location_materiel // Location de matériel
    "COVOITURAGE" -> R.drawable.ic_service_covoiturage // Covoiturage
    "FINANCEMENT" -> R.drawable.ic_service_financement // Financement
    "SELF-SCANNING" -> R.drawable.ic_service_self_checkout // Self scanning
    "RECYCLAGE-DE-BOUTEILLES" -> R.drawable.ic_service_recyclage_bouteilles // Recyclage de bouteilles
    "MP_PC" -> R.drawable.ic_service_colis // Petit colis
    "MP_HG1" -> R.drawable.ic_service_colis // Hors gabarit 1
    "lav" -> R.drawable.ic_service_laverie // Laverie automatique
    "FR_IM_LIVRAISONS_FLE" -> R.drawable.ic_service_fleuriste // Livraisons Fleurs
    "GARDE-DE-COURSES" -> R.drawable.ic_service_garde_des_courses // Garde de courses
    "TOILETTES" -> R.drawable.ic_service_toilets // Toilettes
    "ADBLUE" -> R.drawable.ic_service_adblue // AdBlue
    "BORNE_CHARGE_ELEC" -> R.drawable.ic_service_borne_recharge_electrique // Borne recharge électrique
    "GAZ_24" -> R.drawable.ic_service_gaz_24 // Gaz bouteille 24 / 24
    "POINT-RETRAIT-COLIS" -> R.drawable.ic_service_colis // Point retrait colis
    "SAV-CYCLE" -> R.drawable.ic_service_sav // SAV cycle
    "POINT-LA-POSTE-RELAIS" -> R.drawable.ic_service_poste_relais // Point La Poste Relais
    "FRUITS_LEG" -> R.drawable.ic_service_maraicher // Fruits et légumes trad
    "MP_HG2" -> R.drawable.ic_service_colis // Hors gabarit 2
    "NAVETTE-DE-MOBILITE" -> R.drawable.ic_service_navette_mobilite // Navette de mobilité
    "CHEQUES-CADEAUX" -> R.drawable.ic_service_cheques_cadeau // Chèques cadeaux
    "SAV-PIECES-DETACHEES-PLEIN-AIR-ET-TECH." -> R.drawable.ic_service_sav // SAV pièces détachées plein air et tech.
    "PAIEMENT-SANS-CONTACT" -> R.drawable.ic_service_paiement_sans_contact // Paiement sans contact
    "ACCUEIL" -> R.drawable.ic_service_home // Accueil
    "ESPACE-DE-JEUX-ENFANTS" -> R.drawable.ic_service_espace_de_jeux // Espace de jeux enfants

// Unmanaged cases
    "KOURSAVELO", "FR_IM_GSA_2", "BE_IM_A_JBC_BEIM", "FR_IM_SERVICE_IM", "KIT-DE-DEMENAGEMENT", "GARANTIE-SERENITE" -> 0 // ???
    else -> 0
}