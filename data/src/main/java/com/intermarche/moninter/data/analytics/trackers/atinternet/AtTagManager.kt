package com.intermarche.moninter.data.analytics.trackers.atinternet

import com.intermarche.moninter.data.analytics.TagContext
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.AccessMode.PICKUP
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard.AMEX
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard.CB
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard.MASTERCARD
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard.VISA
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.DELIVERY
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.TERMINAL
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import org.json.JSONObject
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.text.NumberFormat
import java.util.Locale


class AtTagManager(private val sender: AtTagSender, private val tagContext: TagContext) {

    /* ****************************************
     * Helper methods
     * ****************************************/

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")
    private val timeFormatter = DateTimeFormatter.ofPattern("HH'h'mm")

    private val defaultCustomVarApps
        get() = listOf(
                tagContext.isConnected.toString(),      // 1 : CONNECTED
                tagContext.pdvId ?: "",                 // 2 : PDV_ID
                tagContext.customerTypeCrm.toString(),  // 3 : CUSTOMER_TYPE_CRM
                tagContext.pdvZipCode ?: "",            // 4 : PDV_CP
                if (tagContext.hasLoyalty) "1" else "0" // 5 : HAS_LOYALTY
        )

    private fun screen(name: String,
                       level2: Int,
                       screenVars: List<String> = emptyList(),
                       appVars: List<String> = defaultCustomVarApps,
                       customObject: JSONObject? = null,
                       eCommerceProduct: ATECommerceProduct? = null,
                       chapter1: String? = null,
                       chapter2: String? = null,
                       chapter3: String? = null) =
            sender.sendScreen(tagContext.clientID, name, level2, screenVars, appVars, customObject, eCommerceProduct, chapter1, chapter2, chapter3)

    private fun nav(name: String,
                    level2: Int,
                    chapter1: String? = null,
                    chapter2: String? = null,
                    chapter3: String? = null) =
            sender.sendNavigation(tagContext.clientID, name, level2, chapter1, chapter2, chapter3)

    private fun formatTimeSlot(start: LocalTime, end: LocalTime): String = "${timeFormatter.format(start)}/${timeFormatter.format(end)}"

    private fun LocalDate.toAtDate() = dateFormatter.format(this)

    /* ****************************************
     * AT tag plan
     * ****************************************/

    /**
     * Ref#1
     */
    fun appLaunch() = screen("lancement", 1)


    /**
     * Ref#2
     */
    fun closeApp() = screen("fermeture", 1)

    /**
     * Ref#3
     */
    fun appGoesBackground() = screen("arriere_plan", 1)

    /**
     * Ref#4
     */
    fun appGoesForeground() = screen("premier_plan", 1)

    /**
     * Ref#7
     */
    fun bottomBarStoreNavigation() = nav("bouton_magasin", 7)

    /**
     * Ref#8
     */
    fun bottomBarShelvesNavigation() = nav("bouton_rayons", 7)

    /**
     * Ref#9
     */
    fun bottomBarFavouritesNavigation() = nav("bouton_mes_produits", 7)

    /**
     * Ref#10
     */
    fun bottomBarLoyaltyNavigation() = nav("bouton_fidelite", 7)

    /**
     * Ref#11
     */
    fun bottomBarAccountNavigation() = nav("bouton_compte", 7)


    /**
     * Ref#13
     */
    fun accountAuthentication() = screen(
            name = "accueil_mon_compte_non_connecte",
            level2 = 3,
            chapter1 = "accueil_mon_compte"
    )

    /**
     * Ref#14
     */
    fun accountAuthenticationConnectTouch() = sender.sendTouch(
            rcId = tagContext.clientID,
            name = "me_connecter",
            level2 = 3,
            chapter1 = "accueil_mon_compte"
    )

    /**
     * Ref#15
     */
    fun authentication() = screen("identification", 3)

    /**
     * Ref#16
     */
    fun accountHome() = screen(
            name = "accueil_mon_compte_connecte",
            level2 = 3,
            chapter1 = "accueil_mon_compte"
    )


    /**
     * Ref#17
     */
    fun accountLogOutTouch() =
            sender.sendTouch(
                    rcId = tagContext.clientID,
                    name = "me_deconnecter",
                    level2 = 3,
                    chapter1 = "accueil_mon_compte"
            )

    /**
     * Ref#18
     */
    fun accountInfo() = screen(
            name = "mes_infos",
            level2 = 3,
            chapter1 = "infos"
    )

    /**
     * Ref#19
     */
    fun accountProfile() = screen(
            name = "details_profil",
            level2 = 3,
            chapter1 = "infos",
            chapter2 = "mon_profil"
    )

    /**
     * Ref#20
     */
    fun accountAddresses() = screen(
            name = "accueil_mes_adresses",
            level2 = 3,
            chapter1 = "infos",
            chapter2 = "mes_adresses"
    )

    /**
     * Ref#21
     */
    fun accountCredentials() = screen(
            name = "mes_identifiants",
            level2 = 3,
            chapter1 = "infos"
    )

    /**
     * Ref#22
     */
    fun accountOrders() = screen(
            name = "liste_des_commandes",
            level2 = 3,
            chapter1 = "commandes"
    )

    /**
     * Ref#23
     */
    fun accountOrdersEmpty() = screen(
            name = "liste_des_commandes_vide",
            level2 = 3,
            chapter1 = "commandes"
    )

    /**
     * Ref#24
     */
    fun accountOrdersDetail() = screen(
            name = "recapitulatif_commande",
            level2 = 3,
            chapter1 = "commandes"
    )

    /**
     * Ref#27
     */
    fun accountHelpContact() = screen(
            name = "accueil_aide_et_contact",
            level2 = 3,
            chapter1 = "infos",
            chapter2 = "aide_et_contact"
    )

    /**
     * Ref#29
     */
    fun accountSignupCredentialsFirst() = screen("magasin_et_identifiant_bienvenue", 5)

    /**
     * Ref#30 (same as #33)
     */
    fun accountSignupCredentialsExisting() = screen("popin_adresse_deja_utilisee", 5)

    /**
     * Ref#31
     */
    fun accountSignupCredentialsValidFirst() = screen("magasin_et_identifiant_bienvenue_ok_virtuelle", 5)

    /**
     * Ref#32
     */
    fun accountSignupCredentials() = screen("magasin_et_identifiant", 5)

    /**
     * Ref#34
     */
    fun accountSignupCredentialsValid() = screen("magasin_et_identifiant_ok_virtuelle", 5)

    /**
     * Ref#35
     */
    fun partAccountCreation() = screen("identite_de_particulier", 5)

    /**
     * Ref#36
     */
    fun accountSignupProStep1() = screen("identite_de_professionnel_1", 5)

    /**
     * Ref#37
     */
    fun accountSignupProStep2() = screen("identite_de_professionnel_2", 5)

    /**
     * Ref#67
     */
    fun storeDetailView(storeId: String, storeName: String, storeZipCode: String?, storePickupModes: List<AccessMode>) = screen(
            name = "identite_de_professionnel_2",
            level2 = 11,
            chapter1 = "fiche_magasin",
            screenVars = listOf(
                    storeId,
                    storeName,
                    storeZipCode ?: "",
                    storePickupModes.joinToString(",") {
                        when (it) {
                            Store.AccessMode.PICKUP -> ATPickupMode.PICKUP.paramValue
                            Store.AccessMode.DRIVE -> ATPickupMode.DRIVE.paramValue
                            Store.AccessMode.DRIVE24 -> ATPickupMode.DRIVE24.paramValue
                            Store.AccessMode.SHIPPING -> ATPickupMode.DELIVERY.paramValue
                        }
                    }
            )
    )

    /**
     * Ref#69
     */
    fun itineraryToStore(storeId: String) = sender.sendExit(
            name = storeId,
            level2 = 11,
            chapter1 = "fiche_magasin",
            chapter2 = "aller_au_magasin"
    )

    /**
     * Ref#89
     */
    fun showQuickViewFromFamily(product: Product, universe: String, shelf: String, family: String) = screen(
            name = "quick_view_produit",
            level2 = 12,
            screenVars = listOf(
                    universe.toSlugify(),// CATALOG_UNIVERSE
                    shelf.toSlugify(),// CATALOG_AISLE
                    family.toSlugify(),// CATALOG_FAMILY
                    product.label.toSlugify(), // PRODUCT_NAME
                    product.ean13, // PRODUCT_REF
                    product.brand?.toSlugify() ?: "", // PRODUCT_BRAND
                    product.pricePerUnit.toString() // PRODUCT_UNIT_PRICE
            ),
            eCommerceProduct = ATECommerceProduct(level1 = "${product.universeId}[${universe.toSlugify()}]",
                                                  level2 = "${product.shelveId}[${shelf.toSlugify()}]",
                                                  level3 = "${product.familyId}[${family.toSlugify()}]",
                                                  level4 = "${product.ean13}[${product.label.toSlugify()}]")
    )

    /**
     * Ref#90
     */
    fun showQuickViewFromSearch(productRef: String, productName: String) = screen(
            name = "quick_view_produit",
            level2 = 10,
            eCommerceProduct = ATECommerceProduct(level1 = "0[Recherche]",
                                                  level2 = "$productRef[${productName.toSlugify()}]")
    )

    /**
     * Ref#133
     */
    fun signupSuccessFromAccountCompletion() = screen("confirmation_demande_creation_de_compte", 5)

    /**
     * Ref#108
     */
    fun cartEmptyView() = screen("panier_vide", 13)

    /**
     * Ref#109
     */
    fun cartDisplayed() = screen("contenu_panier", 13)

    /**
     * Ref#118
     */
    fun driveMinimumOrderMessage(pickupModeMinimumMessage: String) = screen(
            name = "message_minimum_commande",
            level2 = 6,
            chapter1 = "retrait_et_creneau",
            chapter2 = ATPickupMode.DRIVE.paramValue,
            screenVars = listOf(pickupModeMinimumMessage)
    )

    /**
     * Ref#118
     */
    fun drive24MinimumOrderMessage(pickupModeMinimumMessage: String) = screen(
            name = "message_minimum_commande",
            level2 = 6,
            chapter1 = "retrait_et_creneau",
            chapter2 = ATPickupMode.DRIVE24.paramValue,
            screenVars = listOf(pickupModeMinimumMessage)
    )

    /**
     * Ref#118
     */
    fun shippingMinimumOrderMessage(pickupModeMinimumMessage: String) = screen(
            name = "message_minimum_commande",
            level2 = 6,
            chapter1 = "retrait_et_creneau",
            chapter2 = ATPickupMode.DELIVERY.paramValue,
            screenVars = listOf(pickupModeMinimumMessage)
    )

    /**
     * Ref#118
     */
    fun pickupMinimumOrderMessage(pickupModeMinimumMessage: String) = screen(
            name = "message_minimum_commande",
            level2 = 6,
            chapter1 = "retrait_et_creneau",
            chapter2 = ATPickupMode.PICKUP.paramValue,
            screenVars = listOf(pickupModeMinimumMessage)
    )

    /**
     * Ref#122
     */
    fun shippingAddressSelection() = screen(
            name = "selection_adresse",
            level2 = 6,
            chapter1 = "retrait_et_creneau",
            chapter2 = ATPickupMode.DELIVERY.paramValue
    )

    /**
     * Ref #171
     */
    fun clickOnProspectus(homeProspectus: HomeProspectus, position: Int) = nav(
            name = "${homeProspectus.name.toSlugify()}_${homeProspectus.toAtProspectusPeriod()}",
            chapter1 = "prospectus",
            chapter2 = "selection",
            chapter3 = "position_${position}",
            level2 = 4
    )


    /**
     * Ref #169
     */
    fun loyaltyHomeWhenUserIsPro() = screen(
            name = "accueil_fid_pas_pour_les_pro",
            level2 = 2
    )

    /**
     * Ref #172
     */
    fun prospectusView(homeProspectus: HomeProspectus) = screen(
            name = "prospectus_affichage",
            level2 = 4,
            chapter1 = "prospectus",
            screenVars = listOf(homeProspectus.name.toSlugify(), homeProspectus.toAtProspectusPeriod())
    )

    /**
     * Ref #293
     */
    fun selectProspectusMode(homeProspectus: HomeProspectus, format: String) = screen(
            name = "format_prospectus",
            level2 = 4,
            chapter1 = "prospectus",
            chapter2 = format.toFlyerFormat(),
            screenVars = listOf(homeProspectus.name.toSlugify(), homeProspectus.toAtProspectusPeriod())


    )

    /**
     * old. Ref#124
     *
     * Ref#223
     */
    fun paymentView(deliveryDate: LocalDate,
                    startTimeSlot: LocalTime,
                    endTimeSlot: LocalTime,
                    pickupMode: AccessMode,
                    isFollowingOrder: Boolean) = screen(
            name = "ma_commande",
            level2 = 6,
            chapter1 = "paiement",
            screenVars = listOf(
                    tagContext.pdvId ?: "",         // PDV_ID
                    tagContext.pdvZipCode ?: "",    // PDV_CP
                    deliveryDate.toAtDate(),        // ITM_DELIVERY_DATE
                    formatTimeSlot(startTimeSlot, endTimeSlot), // ITM_DELIVERY_SLOT
                    pickupMode.toATPickupMode(),    // PICKUP_MODE
                    isFollowingOrder.toAtBoolean()  // ITM_FOLLOWING_ORDER
            )
    )


    /**
     * Ref#225
     */
    fun placeOrderWithPayment() = screen(
            name = "paiement_en_ligne",
            level2 = 6,
            chapter1 = "paiement"
    )

    /**
     * Ref#229 replacing #125
     */
    fun orderRecap(method: Store.AccessMode, timeSlot: DeliveryMethod.TimeSlot, orderId: String, totalPrice: Double, cartTotalQuantity: Int) = screen(
            name = "recapitulatif_achat",
            chapter1 = "confirmation_achat",
            level2 = 6,
            screenVars = listOf(tagContext.pdvId ?: "",
                                tagContext.pdvZipCode ?: "",
                                timeSlot.start.toLocalDate().toAtDate(),
                                formatTimeSlot(timeSlot.start.toLocalTime(), timeSlot.end.toLocalTime()),
                                method.toATPickupMode(),
                                totalPrice.toString(),
                                cartTotalQuantity.toString(),
                                orderId)
    )

    /**
     * Ref#226,Ref#227,Ref#228
     */
    fun orderConfirmation(method: Store.AccessMode, timeSlot: DeliveryMethod.TimeSlot,
                          orderId: String,
                          orderPlacement: OrderPlacement,
                          shippingFees: Double,
                          cartItems: List<Item>,
                          cartId: String,
                          totalPrice: Double
    ) {
        val formattedSlot = formatTimeSlot(timeSlot.start.toLocalTime(), timeSlot.end.toLocalTime())
        val atPickupMode = method.toATPickupMode()
        sender.sendOrder(
                rcId = tagContext.clientID,
                name = "confirmation_achat",
                level2 = 6,
                chapter1 = "confirmation_achat",
                appVars = defaultCustomVarApps,
                screenVars = listOf(tagContext.pdvId ?: "",
                                    tagContext.pdvZipCode ?: "",
                                    timeSlot.start.toLocalDate().toAtDate(),
                                    formattedSlot,
                                    atPickupMode,
                                    (orderPlacement.smsInfos?.optin ?: false).toAtBoolean(),
                                    if (orderPlacement.usingLoyalty > 0.0) "1" else "0",
                                    orderPlacement.discountCode.isNullOrEmpty().toAtBoolean()),
                orderId = orderId,
                totalPrice = totalPrice,
                paymentMethod = getAtPaiementMethod(orderPlacement.paymentType, orderPlacement.paymentCard),
                shippingFees = shippingFees,
                deliveryMethod = atPickupMode,
                orderVarApps = listOf(tagContext.hasLoyalty.toAtBoolean(),
                                      tagContext.pdvId ?: "",
                                      tagContext.pdvZipCode ?: "",
                                      formattedSlot),
                cartId = cartId,
                cartItems = cartItems,
                categoriesById = tagContext.categoriesById
        )


    }

    /**
     * Ref#148
     */
    fun editBillingAddress() = screen(
            level2 = 6,
            name = "modification_adresse_facturation"
    )

    /**
     * Ref#214_#215
     */
    fun enterCheckout(cartAmount: Double, totalQuantityCount: Int, distinctProducts: Int, wasSubstitution: Boolean, cartItems: List<Item>, cartId: String) = sender.sendCart(
            rcId = tagContext.clientID,
            level2 = 6,
            eCommerceProduct = null,
            chapter1 = null,
            chapter2 = null,
            chapter3 = null,
            name = "debut_tunnel_dachat",
            appVars = defaultCustomVarApps,
            screenVars = listOf(
                    tagContext.pdvId ?: "",
                    tagContext.pdvZipCode ?: "",
                    cartAmount.toString(),
                    totalQuantityCount.toString(),
                    distinctProducts.toString(),
                    wasSubstitution.toAtBoolean()),
            cartId = cartId,
            cartItems = cartItems,
            categoriesById = tagContext.categoriesById)


    /**
     * Ref#216
     */
    fun showTimeSlots(pickupMode: DeliveryMethod) = screen(
            name = "selection_creneau",
            level2 = 6,
            chapter1 = "mon_creneau",
            chapter2 = pickupMode.toATPickupMode()
    )

    /**
     * Ref#217
     */
    fun noDeliveryAddressOnTimeslots() = screen(
            name = "pas_de_creneau_car_pas_dadresse_de_livraison",
            level2 = 6,
            chapter1 = "mon_creneau",
            chapter2 = ATPickupMode.DELIVERY.paramValue
    )

    /**
     * Ref#218
     */
    fun addressNotServedOnTimeSlots() = screen(
            name = "pas_de_creneau_car_pas_dadresse_desservie",
            level2 = 6,
            chapter1 = "mon_creneau",
            chapter2 = ATPickupMode.DELIVERY.paramValue
    )

    /**
     * Ref#219
     */
    fun cumbersomeNotAvailableForDrive24() = screen(
            name = "message_avertissement_encombrants",
            level2 = 6,
            chapter1 = "mon_creneau",
            chapter2 = ATPickupMode.DRIVE24.paramValue
    )


    /**
     * Ref#221
     */
    fun checkoutModeAndSlots(deliveryDate: LocalDate, timeSlotStart: LocalTime, timeSlotEnd: LocalTime, pickupMode: AccessMode) = screen(
            name = "details_retrait_et_creneau",
            level2 = 6,
            chapter1 = "retrait_et_creneau",
            screenVars = listOf(
                    tagContext.pdvId ?: "",             // PDV_ID
                    tagContext.pdvZipCode ?: "",        // PDV_CP
                    deliveryDate.toAtDate(), // ITM_DELIVERY_DATE
                    formatTimeSlot(timeSlotStart, timeSlotEnd), // ITM_DELIVERY_SLOT
                    pickupMode.toATPickupMode()
            )
    )

    /**
     * Ref#285
     */
    fun loyaltyVouchersZonePressed() = nav(
            name = "zone_voir_les_offres",
            level2 = 2,
            chapter1 = "accueil_fid_associe"
    )

    /**
     * Ref#286
     */
    fun availableVouchersShown() = screen(
            name = "liste_des_offres_disponibles",
            level2 = 2,
            chapter1 = "mat",
            chapter2 = "offres_disponibles"
    )

    /**
     * Ref#287
     */
    fun addOneVoucher() = sender.sendTouch(
            rcId = tagContext.clientID,
            name = "ajout_mat",
            level2 = 2,
            chapter1 = "mat",
            chapter2 = "offres_disponibles"
    )

    /**
     * Ref#288
     */
    fun loadVouchersOnCard() = sender.sendTouch(
            rcId = tagContext.clientID,
            name = "validation_mat",
            level2 = 2,
            chapter1 = "mat",
            chapter2 = "offres_disponibles"
    )

    /**
     * Ref#289
     */
    fun voucherDetails() = screen(
            name = "fiche_produit",
            level2 = 2,
            chapter1 = "mat",
            chapter2 = "offres_chargees"
    )

    /**
     * Ref#290
     */
    fun loadedVouchersShown() = screen(
            name = "liste_des_offres_chargees",
            level2 = 2,
            chapter1 = "mat",
            chapter2 = "offres_chargees"
    )

    /**
     * Ref#291
     */
    fun emptyLoadedVoucherShown() = screen(
            name = "offres_chargees_vide",
            level2 = 2,
            chapter1 = "mat",
            chapter2 = "offres_chargees"
    )

    /**
     * Ref#292
     */
    fun maxVouchersDownloadedShown() = screen(
            name = "30_offres_telechargees",
            level2 = 2,
            chapter1 = "mat",
            chapter2 = "offres_disponibles"
    )

    /**
     * Ref#298
     */
    fun tooManyVouchersAdded() = screen(
            name = "popin_31_mat_erreur",
            chapter1 = "mat",
            chapter2 = "offres_disponibles",
            level2 = 2
    )

    /**
     * Ref#299
     */
    fun hasNotConfirmedPreLoadedVouchers() = screen(
            name = "popin_mat_non_confirmees",
            chapter1 = "mat",
            chapter2 = "offres_disponibles",
            level2 = 2
    )

    /**
     * Ref#300
     */
    fun hasNotConfirmedPreLoadedVouchersAndQuit() = screen(
            name = "confirmation_sortie_mat",
            chapter1 = "mat",
            chapter2 = "offres_disponibles",
            level2 = 2
    )


    /**
     * Ref#128
     */
    fun hasOpenedDeleverySlots() = screen(
            name = "creneaux_de_livraison",
            level2 = 11
    )

    /**
     * Ref#170
     */
    fun hasOpenedDeleveryOrWithDrawalSlots() = screen(
            name = "creneaux_de_retrait_ou_livraison",
            level2 = 11
    )


    /**
     * Ref#178
     */
    fun myProductsViewWhenUserNotConnected() = screen(
            name = "mode_deconnecte",
            level2 = 15,
            chapter1 = "liste_mes_produits"
    )


    /**
     * Ref#179
     */
    fun myProductsViewWhenUserConnectedAndPdvWithoutEcommerce() = screen(
            name = "magasin_sans_ecommerce",
            level2 = 15,
            chapter1 = "liste_mes_produits"
    )

    /**
     * Ref#180
     */
    fun myProductsViewWhenUserConnectedAndListEmpty() = screen(
            name = "liste_vide",
            level2 = 15,
            chapter1 = "liste_mes_produits"
    )


    /**
     * Ref#181
     */
    fun myProductsViewWhenUserConnectedAndListNotEmpty() = screen(
            name = "liste",
            level2 = 15,
            chapter1 = "liste_mes_produits"
    )


    /**
     * Ref#232
     */
    fun secondViewCreateAccountParticular() = screen(
            name = "identite_de_particulier_2",
            level2 = 5
    )


    /**
     * Ref#234
     */
    fun productSheetOutOfAllPromotions() = screen(
            name = "fiche_produit",
            level2 = 12
    )


    /**
     * Ref#239
     */
    fun productSheetFromSearch() = screen(
            name = "fiche_produit",
            level2 = 10
    )


    /**
     * Ref#244
     */
    fun productListOfFamilyInAllProduct() = screen(
            name = "liste_produits",
            level2 = 12,
            chapter1 = "toutes_nos_promotions"
    )


    /**
     * Ref#256
     */
    fun productSheetFromProductsListInPromotion() = screen(
            name = "fiche_produit",
            level2 = 12,
            chapter1 = "toutes_nos_promotions"
    )


    /**
     * Ref#274
     */
    fun productSheetFromProductsListOfStore(idPDV: String) = screen(
            name = "fiche_produit",
            level2 = 4,
            chapter1 = "selections_produits",
            chapter2 = idPDV
    )


    /**
     * Ref#61
     */
    fun storeSelector() = screen(
            name = "store_selector_resultats_recherche",
            level2 = 11,
            chapter1 = "store_selector"
    )


    /**
     * Ref#64
     */
    fun FilterStoreSelector() = screen(
            name = "filtres_magasins",
            level2 = 11,
            chapter1 = "store_selector"
    )


    /**
     * Ref#131
     */
    fun storeSelectorWithoutSearch() = screen(
            name = "store_selector",
            level2 = 11,
            chapter1 = "store_selector"
    )


    /**
     * Ref#262
     */
    fun listProductsOfStore(idPDV: String) = screen(
            name = "liste_produits",
            level2 = 4,
            chapter1 = "selections_produits",
            chapter2 = idPDV
    )

    /**
     * Ref#264
     */
    fun quickViewProductInListProductsOfStore(idPDV: String) = screen(
            name = "quick_view_produit",
            level2 = 4,
            chapter1 = "selections_produits",
            chapter2 = idPDV
    )

    /**
     * Ref#246
     */
    fun quickViewProductInPromotions() = screen(
            name = "quick_view_produit",
            level2 = 12,
            chapter1 = "toutes_nos_promotions"
    )


    /**
     * Adjust
     */
    fun downloadInfo(adjustData: JSONObject) {
        if (adjustData.length() > 0) {
            // Create custom object with Adjust data
            val customObj = JSONObject()
            customObj.put("adjust", adjustData)

            return screen(
                    name = "source_telechargement",
                    chapter1 = "adjust",
                    level2 = 17,
                    customObject = customObj)
        }
    }
}

private fun HomeProspectus.toAtProspectusPeriod(): String {
    return "Du ${validityStartDate.prospectusDateFormat()} au ${validityEndDate.prospectusDateFormat()}".toSlugify()
}

private fun ZonedDateTime.prospectusDateFormat(): String {
    return this.format(DateTimeFormatter.ofPattern("dd/MM"))
}

private fun String.toFlyerFormat(): String {
    return when (this) {
        "SINGLE" -> "liseuse"
        "GRID" -> "grille"
        else -> "grille"
    }
}

/* *********************************************
 * Helpers / Converters
 * *********************************************/

private fun DeliveryMethod.toATPickupMode(): String = accessMode.toATPickupMode()

private fun AccessMode.toATPickupMode() = when (this) {
    DRIVE -> ATPickupMode.DRIVE.paramValue
    DRIVE24 -> ATPickupMode.DRIVE24.paramValue
    SHIPPING -> ATPickupMode.DELIVERY.paramValue
    PICKUP -> ATPickupMode.PICKUP.paramValue
}

private fun Boolean.toAtBoolean(): String = if (this) "1" else "0"

private fun getAtPaiementMethod(type: Type, card: PaymentCard?): Int {
    return when (type) {
        TERMINAL -> 11
        Type.PICKUP -> 11
        DELIVERY -> 11
        else -> {
            when (card) {
                CB -> 1
                VISA -> 2
                MASTERCARD -> 3
                AMEX -> 10
                else -> 11
            }
        }
    }
}

private val priceFormat = NumberFormat.getCurrencyInstance(Locale.FRANCE)

private fun Double.toAtPrice(): String = synchronized(priceFormat) { priceFormat.format(this) }

enum class ATPickupMode(val paramValue: String) {
    HOME_DELIVERY("domicile"),
    DRIVE("drive"),
    DRIVELIGHT("drivelight"),
    DRIVESOLO("drivesolo"),
    DRIVE24("drive24"),
    PICKUP("drivepieton"),
    DELIVERY("livraison")
}
