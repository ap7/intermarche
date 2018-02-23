package com.intermarche.moninter.tools.analytics


class TagManager(private val tagSender: TagSender, private val tagContext: TagContext) {

    fun send(reference: TagReference) {
        tagSender.sendTag(reference, tagContext.capture())
    }
}

//================================================
// Tags sending extensions
//================================================

fun TagManager.sendAppLaunchTag() = this.send(TagReference.APP_LAUNCH)
fun TagManager.sendAccountAuthenticationViewTag() = this.send(TagReference.ACCOUNT_AUTHENTICATION_VIEW)
fun TagManager.sendAuthenticationViewTag() = this.send(TagReference.AUTHENTICATION_VIEW)
fun TagManager.sendAccountHomeViewTag() = this.send(TagReference.ACCOUNT_HOME_VIEW)
fun TagManager.sendAccountInfoViewTag() = this.send(TagReference.ACCOUNT_INFO_VIEW)
fun TagManager.sendAccountProfileViewTag() = this.send(TagReference.ACCOUNT_PROFILE_VIEW)
fun TagManager.sendAccountAddressesViewTag() = this.send(TagReference.ACCOUNT_ADDRESSES_VIEW)
fun TagManager.sendAccountCredentialsViewTag() = this.send(TagReference.ACCOUNT_CREDENTIALS_VIEW)
fun TagManager.sendAccountOrdersViewTag() = this.send(TagReference.ACCOUNT_ORDERS_VIEW)
fun TagManager.sendAccountOrderEmptyViewTag() = this.send(TagReference.ACCOUNT_ORDER_EMPTY_VIEW)
fun TagManager.sendPartAccountCreationPartViewTag() = this.send(TagReference.PART_ACCOUNT_CREATION_VIEW)
fun TagManager.sendEmptyCartViewTag() = this.send(TagReference.CART_EMPTY_VIEW)
