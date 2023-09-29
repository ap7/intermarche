package com.intermarche.moninter.core.analytics

const val ALERT_CARD_CANCELED = "card_canceled" // not on tag.json (new and old)

const val EVENT_LABEL_KEY = "event_label"
const val EVENT_ACTION_KEY = "event_action"
const val EVENT_CATEGORY_KEY = "event_category"
const val EVENT_SCREEN_KEY = "event_screen"

const val INTERACTION_ALERT = "interaction_alert"
const val INTERACT_CHANGE_STORE_EVENT = "interaction_home_pdv_bloc_change_pdv"
const val INTERACT_SHOW_TIME_SLOT_EVENT = "interaction_home_pdv_bloc_view_creneaux"
const val INTERACT_ALTERNATIVE_PRODUCTS_SECTION_EVENT = "interact_alternative_section"
const val INTERACTION_CHECKOUT_NEXT = "interaction_checkout_next"
const val INTERACTION_CHOOSE_PARTNER_CLICK = "interaction_choose_partner_click"
const val INTERACTION_LOCAL_PRODUCER = "interaction_local_producer"
const val INTERACTION_LOCAL_PRODUCER_LANDING_PAGE =
    "interaction_mobile_lading_page_local_producer"

// Contact seller
internal const val INTERACTION_CONTACT_SELLER = "interaction_contact_seller"
internal const val INTERACTION_CONTACT_SELLER_SEND_MESSAGE =
    "interaction_contact_seller_send_message"
internal const val INTERACTION_CONTACT_SELLER_REPLY = "interaction_contact_seller_reply"

// Account
const val INTERACTION_ORDER_HISTORY_GO_TO_ALL_PROMO =
    "interaction_order_history_go_to_all_promo"

// AccountCompletion
internal const val INTERACTION_ACCOUNT_COMPLETION_POPUP_FORM_QUIT =
    "interaction_account_completion_popup_form_quit"
internal const val INTERACTION_ACCOUNT_COMPLETION_POPUP_LAUNCHER =
    "interaction_account_completion_popup_launcher"

const val INTERACTION_PROSPECTUS_CARD = "interaction_prospectus_card_go_to_all_prospectus"
const val INTERACTION_FILTER = "interaction_filters"
const val INTERACTION_SORT_BY = "interaction_sort_by"
const val INTERACTION_NAVIGATION_TAB_BAR = "interaction_navigation_tab_bar"
const val INTERACTION_SELLER_OFFER =
    "interaction_open_seller_offer_page_from_detail_product"

const val INTERACTION_PRODUT_ADD_TO_LIST = "produt_add_to_list"

// CHECKOUT
const val INTERACTION_ADD_CART_COMMENT_PRODUCT = "interaction_cart_add_comment_product"
const val INTERACTION_PRODUCT_CUMBERSOME = "interaction_product_cumbersome"
const val INTERACTION_CHECKOUT_LEAVE = "interaction_checkout_leave"
const val INTERACTION_USE_OWN_BAGS_OPTIN = "interaction_drive_move_for_planet_yes"
const val INTERACTION_USE_OWN_BAGS_OPTOUT = "interaction_drive_move_for_planet_no"
const val INTERACTION_MKP_CART_VALIDATE = "interaction_cart_validate_mkp"
const val INTERACTION_MKP_DELIVERY_OPTION = "interaction_mkp_delivery_option"
const val INTERACTION_CHECKOUT_PREPARE_SMS = "interaction_checkout_inform_sms"
const val INTERACTION_CHECKOUT_INFORM_LAD = "interaction_checkout_inform_sms_lad"
const val INTERACTION_CART_UNAVAILABLE_PRODUCT = "interaction_cart_unavailable_products"

const val INTERACTION_IMAGE_PRODUCT_CLICKED = "interaction_show_image_product"

const val INTERACTION_CONSENTEMENT_COMMUNICATION = "interaction_consentement_communication"
const val INTERACTION_CONSENTEMENT_NAVIGATION = "interaction_consentement_navigation"
const val INTERACTION_CONSENTEMENT_CIBLAGE_PUB = "interaction_consentement_ciblage_pub"

const val INTERACTION_OPEN_SHOP_MDD = "interaction_open_shop_mdd"
const val INTERACTION_BLOC_HOME_RECEIPT = "interaction_bloc_tickets_de_caisse_home"

internal const val IMPRESSION_EDITORIAL_TILES = "impression_editorial_tiles"
internal const val INTERACTION_EDITORIAL_TILES = "interaction_editorial_tiles"

// Store locator V2

internal const val SCREEN_STORE_LOCATOR_FILTERED = "screen_store_loc_filtered"
internal const val INTERACTION_STORE_LOCATOR_SEARCH_TYPE =
    "interaction_store_loc_search_type"
internal const val INTERACTION_STORE_LOCATOR_PDV_FILTER = "interaction_store_loc_pdv_filter"
internal const val INTERACTION_STORE_LOCATOR_PDV_SELECTION =
    "interaction_store_loc_pdv_selection"
internal const val INTERACTION_STORE_LOCATOR_ERROR_RETRY =
    "interaction_store_loc_error_retry"
internal const val INTERACTION_STORE_LOCATOR_STORE_INFO =
    "interaction_store_loc_pdv_more_info"
internal const val INTERACTION_STORE_LOCATOR_DISPLAY_MODE =
    "interaction_store_loc_display_mode_toggle"
internal const val INTERACTION_STORE_LOCATOR_MAP_PIN = "interaction_store_loc_map_pin_select"
internal const val INTERACTION_WELCOME_PAGE_LOGIN_OR_PDV = "interaction_login_or_pdv"
internal const val INTERACTION_STORE_LOCATOR_ITEM_POSITION =
    "interaction_store_locator_list_choose"

internal const val INTERACTION_OPEN_PROSPECTUS_FROM_SHOP =
    "interaction_open_prospectus_from_shop"

// Relaunch order
internal const val INTERACTION_RELAUNCH_ORDER = "interaction_relaunch_order"

// Tickets
internal const val INTERACTION_TICKET_DOWNLOAD = "interaction_ticket_download"

// Games
const val INTERACTION_WINNING_CHALLENGES = "interaction_winning_challenges"
const val INTERACTION_ADVANTAGES = "interaction_advantages_card"
const val INTERACTION_ADVANTAGES_WINNING_CHALLENGES = "mes_defis_gagnants"
const val INTERACTION_GAME_CHOICE = "interaction_game_choice"
const val INTERACTION_INSTANT_GAME_NO_CARD = "interaction_game_instant_no_card"
const val INTERACTION_INSTANT_GAME_CARD_CREATED = "interaction_game_instant_card_created"
const val INTERACTION_INSTANT_GAME_CARD_CREATED_ACCOUNT =
    "interaction_game_instant_card_created_account"
const val INTERACTION_INSTANT_GAME_CARD_SHOPPING = "interaction_game_instant_shopping"
const val INTERACTION_INSTANT_GAME_NO_CARD_PLAY_AGAIN =
    "interaction_game_instant_play_again"
const val INTERACTION_INSTANT_GAME_CARD = "interaction_game_instant_card"
const val INTERACTION_INSTANT_GAME_HOW_TO_PLAY = "interaction_game_instant_how_to_play"
const val INTERACTION_INSTANT_GAME_RULES = "interaction_game_instant_rules"

// Slider Promotion
internal const val INTERACTION_HOME_SLIDER_PRODUCT = "interaction_home_slider_product"
internal const val INTERACTION_HOME_SLIDER_SHOP = "interaction_home_slider_shop"

internal const val INTERACTION_MERGE_CARTS = "interaction_merge_carts"

// rate seller
internal const val INTERACTION_SEND_MKP_SELLER_RATING_FORM =
    "interaction_send_mkp_seller_rating_form"
internal const val INTERACTION_OPEN_SELLER_RATING_FORM = "interaction_rate_mkp_seller"

// Social Login
internal const val INTERACTION_SIGN_IN_WITH_PROVIDER = "interaction_sign_in_with_provider"
internal const val INTERACTION_SIGN_UP_WITH_PROVIDER = "interaction_sign_up_with_provider"
internal const val INTERACTION_CREATE_ACCOUNT =
    "interaction_account_creation_identity_create"

// loyalty in account creation
internal const val INTERACTION_CREATE_ACCOUNT_LOYALTY_STATUS =
    "interaction_create_account_loyalty_status"

// Consumer promotion product bloc & bottom sheet
internal const val INTERACTION_PROMOTION_PRODUCT_BLOC =
    "interaction_consumer_promotion_products_bloc"
internal const val INTERACTION_PROMOTION_PRODUCT_BOTTOM_SHEET =
    "interaction_consumer_promotion_products_bottom_sheet"

internal const val INTERACTION_HOME_PROMOTION_SLIDER =
    "interaction_bloc_home_slider_promotions_prospectus"

internal const val INTERACTION_LOYALTY_BLOC = "interaction_loyalty_card_bloc_home"
internal const val INTERACTION_ORDER_BLOC = "interaction_home_order_card"
