package com.intermarche.moninter.analytics

// Contact seller
internal const val SCREEN_FETCH_DISCUSSIONS_ERROR =
    "screen_contact_seller_fetch_discussions_error"
internal const val SCREEN_SEND_MESSAGE_ERROR = "screen_contact_seller_send_message_error"
internal const val SCREEN_QUIT_FORM_MESSAGE = "screen_contact_seller_quit_form_message"
internal const val SCREEN_OVERLAY_SEARCH_TECHNICAL_NAME = "screen_autocomplete_search_result"
internal const val SCREEN_OVERLAY_SEARCH_PREFIX = "overlay_product_autocompletion_"

const val SCREEN_EVENT_PROFESSIONAL_STEP = "creation_compte_identifiants_professionnel"
const val SCREEN_EVENT_PARTICULAR_STEP = "creation_compte_identifiants_particulier"
const val SCREEN_EVENT_CONFIRMATION = "creation_compte_confirmation"
const val SCREEN_EVENT_SUCCESS = "creation_compte_activation"
const val SCREEN_EVENT_ALREADY_ACTIVATED =
    "creation_compte_error_already_activated" // not on tag.json (new and old)
const val SCREEN_EVENT_DRIVE_STEP = "screen_drive_timeslot"
const val SCREEN_EVENT_LIVRAISON_STEP =
    "screen_livraison_timeslot" // not on tag.json (new and old)
const val SCREEN_EVENT_LIVRAISON_DOMICILE_STEP =
    "screen_livraison_domicile_timeslot" // not on tag.json (new and old)
const val SCREEN_EVENT_CHECKOUT_DRIVE_STEP = "screen_payment_drive_timeslot"
const val SCREEN_EVENT_CHECKOUT_LIVRAISON_STEP =
    "screen_payment_livraison_timeslot" // not on new tag.json
const val SCREEN_EVENT_CHECKOUT_LIVRAISON_DOMICILE_STEP =
    "screen_payment_livraison_domicile_timeslot" // not on tag.json (new and old)

const val SCREEN_SAVINGS = "screen_my_savings"
const val SCREEN_SAVINGS_NO_CARD = "screen_my_savings_no_loyalty"
const val SCREEN_SPENDABLE_NO_CARD = "screen_my_spendable_money_no_card"
const val SCREEN_SPENDABLE_NO_MONEY = "screen_my_spendable_money_no_money"
const val SCREEN_SPENDABLE = "screen_my_spendable_money"
const val SCREEN_REPORTS_EMPTY = "screen_details_conso_empty"
const val SCREEN_REPORTS_STANDART = "screen_details_conso_pref"
const val SCREEN_REPORTS_CUSTOM = "screen_details_conso_pref_custom"

const val SCREEN_REPORTS_DETAILS_CUSTOM = "ma_consommation_en_detail_sans_personnalisation"
const val SCREEN_REPORTS_DETAILS_0 = "ma_consommation_en_detail_0_conso"
const val SCREEN_REPORTS_DETAILS_ERROR = "ma_consommation_en_detail_erreur"
const val SCREEN_REPORTS_DETAILS_PRODUCTS_0 = "ma_consommation_en_detail_produits_0"
const val SCREEN_REPORTS_DETAILS_PRODUCTS = "ma_consommation_en_detail_produits"
const val SCREEN_REPORTS_DETAILS_PRODUCTS_ALT =
    "ma_consommation_en_detail_produits_similaires"
const val SCREEN_REPORTS_DETAILS_PRODUCTS_ALT_0 =
    "ma_consommation_en_detail_produits_similaires_0"
const val SCREEN_SCAN_RESULT_AVAILABLE = "screen_scan_result_available"
const val SCREEN_SCAN_RESULT_SOON = "screen_scan_result_availablesoon"
const val SCREEN_SCAN_RESULT_UNAVAILABLE = "screen_scan_result_unavailable"
const val SCREEN_TUTO_BETA_SMART_CONSO = "mon_score_innit_beta"
const val SCREEN_TUTO_SCROLL_SMART_CONSO = "mon_score_innit_tuto_scroll"
const val SCREEN_TUTO_THEMES_SMART_CONSO = "mon_score_innit_tuto_themes"
const val SCREEN_RECAP_SMART_CONSO_START_QUESTIONNAIRE = "mon_score_innit_commencer"
const val SCREEN_RECAP_SMART_CONSO_CONTINUE_QUESTIONNAIRE = "mon_score_innit_continuer"
const val SCREEN_RECAP_SMART_CONSO_END_QUESTIONNAIRE = "mon_score_innit_modifier"
const val SCREEN_RECAP_SMART_CONSO_START_QUESTIONNAIRE_EVENT_LABEL = "commencer"
const val SCREEN_RECAP_SMART_CONSO_CONTINUE_QUESTIONNAIRE_EVENT_LABEL = "continuer"
const val SCREEN_RECAP_SMART_CONSO_END_QUESTIONNAIRE_EVENT_LABEL = "modifier"
const val SCREEN_QUESTIONNAIRE_50 = "mon_score_innit_mi_parcours"
const val SCREEN_QUESTIONNAIRE_100 = "mon_score_innit_fin_parcours"

const val SCREEN_RECAP_SMART_CONSO_QUESTIONNAIRE_FINISHED_EVENT = "questionnaire_completed"

// Account
internal const val SCREEN_ACCOUNT_PROFILE = "screen_account_profile"
internal const val SCREEN_ACCOUNT_PROFILE_MODIFICATION =
    "screen_account_profile_modification"

// AccountCompletion
internal const val SCREEN_ACCOUNT_COMPLETION_POPUP_LAUNCHER =
    "screen_account_completion_popup_launcher"
internal const val SCREEN_ACCOUNT_COMPLETION_POPUP_FORM_QUIT =
    "screen_account_completion_popup_form_quit"

// Custom Offers
const val CUSTOM_OFFERS_ALL = "screen_custom_offers_all"
const val CUSTOM_OFFERS_FAV = "screen_custom_offers_favorites"
const val CUSTOM_OFFERS_EMPTY = "screen_custom_offers_empty"
const val CUSTOM_OFFERS_FAV_EMPTY = "screen_custom_offers_favorites_empty"
const val CUSTOM_OFFERS_ERROR = "screen_custom_offers_error"

const val SCREEN_CART_NO_ECOM = "commandes_mon_panier_magasin_non_ecommerce"
const val SCREEN_CART_EMPTY = "commandes_mon_panier_vide"
const val SCREEN_CART = "commandes_mon_panier"
const val SCREEN_SHOP = "screen_shop"

internal const val SCREEN_PROSPECTUS_PRODUCT_DETAIL = "screen_prospectus_product_detail"

// Store locator V2

internal const val SCREEN_SEARCH_STORE_SCREEN_WITHOUT_LOCAL_PDV =
    "screen_store_search_without_local_pdv"
internal const val SCREEN_SEARCH_STORE_SCREEN_WITH_LOCAL_PDV =
    "screen_store_search_with_local_pdv"
internal const val SCREEN_SEARCH_STORE_RESULT = "screen_search_store_result"
internal const val SCREEN_SEARCH_STORE_ERROR = "screen_search_store_error"
internal const val SCREEN_PRIVATE_STORE_CODE_POPUP = "screen_change_to_private_store"
internal const val SCREEN_CHANGE_LOCAL_STORE = "screen_change_local_store"
internal const val SCREEN_STORE_DETAIL_CHANGE = "screen_search_store_result"
internal const val SCREEN_STORE_DETAIL = "screen_my_store_detail"
internal const val SCREEN_SEARCH_STORE_ZERO_RESULT = "screen_search_store_zero_result"

// Relaunch order
internal const val SCREEN_RELAUNCH_ORDER = "screen_relaunch_order"

const val SCREEN_IMPRESSION_BLOC_HOME_RECEIPT = "impression_bloc_home_tickets_de_caisse"

// Communities
const val SCREEN_COMMUNITIES_CGU = "screen_community_cgu"
const val SCREEN_COMMUNITIES_BUDGET_CHECK = "screen_community_budget_check"
const val SCREEN_COMMUNITIES_BUDGET_FILES = "screen_community_budget_files"
const val SCREEN_COMMUNITIES_FAM_SUCCESS = "screen_community_family_success"
const val SCREEN_COMMUNITIES_BABY_SUCCESS = "screen_community_baby_success"
const val SCREEN_COMMUNITIES_BUDGET_SUCCESS = "screen_community_budget_success"
const val SCREEN_COMMUNITIES_FAM_UNSUB = "screen_community_family_unsubscribe"
const val SCREEN_COMMUNITIES_BUDGET_UNSUB = "screen_community_budget_unsubscribe"
const val SCREEN_COMMUNITIES_BABY_UNSUB = "screen_community_baby_unsubscribe"

// Tickets
const val SCREEN_TICKETS_LIST = "screen_tickets_list"

// Games
const val SCREEN_WINNING_CHALLENGES = "screen_winning_challenges"
const val SCREEN_INSTANT_GAME_PLAY_NO_CARD = "games_instant_play_no_card"
const val SCREEN_INSTANT_GAME_NO_CARD_RESULT = "games_instant_no_card_result"
const val SCREEN_INSTANT_GAME_CARD_CREATED = "games_instant_card_created"
const val SCREEN_INSTANT_GAME_PLAY_CARD = "games_instant_play_card"
const val SCREEN_INSTANT_GAME_PLAY_CARD_RESULT = "games_instant_card_result"
const val SCREEN_INSTANT_GAME_PLAY_CARD_RESULT_NO_MORE = "games_instant_card_result_no_more"
const val SCREEN_INSTANT_GAME_PLAY_CARD_NO_SESSIONS = "games_instant_card_no_sessions"
const val SCREEN_INSTANT_GAME_WIN = "win"
const val SCREEN_INSTANT_GAME_LOSE = "lose"

// rate seller
internal const val SCREEN_MKP_CONFIRM_ORDER_SUCCESS_POPUP =
    "screen_mkp_confirm_order_reception_success_popup"

// Tunnel
const val SCREEN_ADDRESS_RECTIFICATION = "screen_verification_adresse"

const val HOME_PROMOTION_LIST_SCREEN = "bottom_sheet_produits_habituels"
const val HOME_PROMOTION_SLIDER_IMPRESSION =
    "impression_bloc_home_slider_promotions_prospectus"
