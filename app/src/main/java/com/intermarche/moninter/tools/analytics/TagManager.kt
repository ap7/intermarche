package com.intermarche.moninter.tools.analytics

import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.concat


class TagManager(private val tagSender: TagSender, private val tagContext: TagContext) {

    fun send(reference: TagReference, params: Map<TagParam, String>? = null) {
        tagSender.sendTag(reference, tagContext.capture().run { if (params != null) concat(params) else this })
    }
}

//================================================
// Tags sending extensions
//================================================

fun TagManager.sendAppLaunchTag() = this.send(TagReference.APP_LAUNCH)
fun TagManager.sendAppGoesBackgroundTag() = this.send(TagReference.APP_GOES_BACKGROUND)
fun TagManager.sendAppGoesForegroundTag() = this.send(TagReference.APP_GOES_FOREGROUND)
fun TagManager.sendAccountAuthenticationViewTag() = this.send(TagReference.ACCOUNT_AUTHENTICATION_VIEW)
fun TagManager.sendAuthenticationViewTag() = this.send(TagReference.AUTHENTICATION_VIEW)
fun TagManager.sendAccountHomeViewTag() = this.send(TagReference.ACCOUNT_HOME_VIEW)
fun TagManager.sendAccountAuthenticationTouchTag() = this.send(TagReference.ACCOUNT_AUTHENTICATION_CONNECT_TOUCH)
fun TagManager.sendAccountLogOutTouchTag() = this.send(TagReference.ACCOUNT_LOG_OUT_TOUCH)
fun TagManager.sendAccountInfoViewTag() = this.send(TagReference.ACCOUNT_INFO_VIEW)
fun TagManager.sendAccountProfileViewTag() = this.send(TagReference.ACCOUNT_PROFILE_VIEW)
fun TagManager.sendAccountAddressesViewTag() = this.send(TagReference.ACCOUNT_ADDRESSES_VIEW)
fun TagManager.sendAccountCredentialsViewTag() = this.send(TagReference.ACCOUNT_CREDENTIALS_VIEW)
fun TagManager.sendAccountOrdersViewTag() = this.send(TagReference.ACCOUNT_ORDERS_VIEW)
fun TagManager.sendAccountOrdersEmptyViewTag() = this.send(TagReference.ACCOUNT_ORDERS_EMPTY_VIEW)
fun TagManager.sendAccountOrderDetailViewTag() = this.send(TagReference.ACCOUNT_ORDER_DETAIL_VIEW)
fun TagManager.sendAccountHelpAndContactViewTag() = this.send(TagReference.ACCOUNT_HELP_CONTACT_VIEW)
fun TagManager.sendPartAccountCreationPartViewTag() = this.send(TagReference.PART_ACCOUNT_CREATION_VIEW)
fun TagManager.sendStep1ProAccountCreationViewTag() = send(TagReference.ACCOUNT_SIGN_UP_PRO_STEP1_VIEW)
fun TagManager.sendStep2ProAccountCreationViewTag() = send(TagReference.ACCOUNT_SIGN_UP_PRO_STEP2_VIEW)
fun TagManager.sendEmptyCartViewTag() = this.send(TagReference.CART_EMPTY_VIEW)
fun TagManager.sendStoreDetailViewTag(id: String,
                                      name: String,
                                      zipCode: String?,
                                      pickupModes: List<Store.AccessMode>) = send(TagReference.STORE_DETAIL_VIEW,
                                                                                  mapOf(TagParam.SELECTED_STORE_ID to id,
                                                                                        TagParam.SELECTED_STORE_NAME to name,
                                                                                        TagParam.SELECTED_STORE_ZIP_CODE to (zipCode ?: ""),
                                                                                        TagParam.SELECTED_STORE_PICKUP_MODES to pickupModes.joinToString(",") {
                                                                                            when (it) {
                                                                                                Store.AccessMode.PICKUP -> "drive_pieton"
                                                                                                Store.AccessMode.DRIVE -> "drive"
                                                                                                Store.AccessMode.DRIVE24 -> "drive_24"
                                                                                                Store.AccessMode.SHIPPING -> "livraison"
                                                                                            }
                                                                                        }
                                                                                  ))

fun TagManager.sendStoreBottomBarNavigationTag() = send(TagReference.BOTTOM_BAR_STORE_NAVIGATION)
fun TagManager.sendShelvesBottomBarNavigationTag() = send(TagReference.BOTTOM_BAR_SHELVES_NAVIGATION)
fun TagManager.sendFavouritesBottomBarNavigationTag() = send(TagReference.BOTTOM_BAR_FAVOURITES_NAVIGATION)
fun TagManager.sendLoyaltyBottomBarNavigationTag() = send(TagReference.BOTTOM_BAR_LOYALTY_NAVIGATION)
fun TagManager.sendAccountBottomBarNavigationTag() = send(TagReference.BOTTOM_BAR_ACCOUNT_NAVIGATION)
fun TagManager.sendFirstSignUpCredentialsViewTag() = send(TagReference.ACCOUNT_SIGN_UP_CREDENTIALS_FIRST_VIEW)
fun TagManager.sendSignUpCredentialsViewTag() = send(TagReference.ACCOUNT_SIGN_UP_CREDENTIALS_VIEW)
fun TagManager.sendExistingSignUpCredentialsViewTag() = send(TagReference.ACCOUNT_SIGN_UP_CREDENTIALS_EXISTING_VIEW)
fun TagManager.sendFirstValidSignUpCredentialsViewTag() = send(TagReference.ACCOUNT_SIGN_UP_CREDENTIALS_VALID_FIRST_VIEW)
fun TagManager.sendValidSignUpCredentialsViewTag() = send(TagReference.ACCOUNT_SIGN_UP_CREDENTIALS_VALID_VIEW)

