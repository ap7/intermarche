package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.account.Account.Corporation
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.LoyaltyCard
import com.intermarche.moninter.domain.account.Account.OptOuts
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.order.ORDER_STATUS
import com.intermarche.moninter.domain.order.OrderPlacedPageResult
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime

object Data {
    val authProfile = AuthProfile("accessToken", "accountId")
    val address = UserAddress(
        label = "Principal",
        isMainAddress = true,
        addressInfo = UserAddressInfo(
            floor = Floor.FLOOR_2,
            zipCode = "75001",
            digiCode = "Digicode",
            hasElevator = true,
            cityName = "Paris",
            adviceForDeliveryMan = "Caution !",
            isFlat = true,
            isGroundFloor = false,
            building = "Bat G1",
            country = Country("FRA", "France"),
            mainAddress = "33 rue du chemin vert",
            postBox = "BP 467"
        ),
        userInfo = UserInfo(
            firstName = "Marcèle",
            lastName = "Michu",
            mobilePhoneNumber = "0600000000",
            homePhoneNumber = "0100000000"
        )
    )
    val billingAddress = BillingAddress(
        "34 rue du chemin vert",
        "75011",
        "Paris",
        Country(Country.FRANCE_CODE, "France"),
        null,
        null,
        Floor.FLOOR_2
    )

    val proAccount = Account(
        isPro = true,
        email = "pro@pro.fr",
        password = "password",
        gender = Account.Gender(1, "Unknown"),
        address = billingAddress,
        birthDate = null,
        cellPhone = null,
        corporation = Corporation("DigitasLBI", "123456789"),
        firstName = "FirstName",
        lastName = "LastName",
        isLoyaltyPending = false,
        loyaltyCard = null,
        optins = null,
        phone = "0100000000",
        storeId = "StoreId",
        nif = null
    )

    val partAccount = Account(
        isPro = false,
        email = "part@part.fr",
        password = "password",
        gender = Account.Gender(1, "Unknown"),
        address = billingAddress,
        birthDate = LocalDate.of(2000, 1, 1),
        cellPhone = null,
        corporation = null,
        firstName = "FirstName",
        lastName = "LastName",
        isLoyaltyPending = false,
        loyaltyCard = null,
        optins = null,
        phone = "0100000000",
        storeId = "StoreId",
        optOuts = OptOuts(),
        nif = null
    )

    val loyaltyCard = LoyaltyCard("123456789", "65787")

    private val testDate = ZonedDateTime.of(
        2021,
        11,
        24,
        11,
        0,
        0,
        0,
        ZONE_ID_PARIS
    )
    val orderPlacedPageResultFixture by lazy {
        OrderPlacedPageResult(
            total = 10,
            page = 1,
            size = 10,
            customerId = "customerId",
            emptyList()
        )
    }
    val orderPlacedV2CreatedFixture by lazy {
        OrderPlacedV2Created(
            id = "id",
            status = ORDER_STATUS.PENDING,
            amount = 50.00,
            createdDate = testDate,
            seller = SynchronizedItems.CartSeller(id = "CartSellerId", name = "CartSellerName"),
            shippingAddress = null,
            shippingDetails = null,
            billingAddress = null,
            itemCount = 1,
            items = listOf(orderItem),
            invoices = emptyList()
        )
    }

    val orderItem = OrderPlacedV2Created.Item(
        id = "ID",
        itemParentId = "parentId",
        quantity = 1,
        initialPrice = 100.00,
        price = 50.00,
        label = "FakeProduct",
        picture = null,
        brandName = null,
        amount = 50.00,
        status = "itemStatus"
    )

    val addressAutoComplete = AddressAutoComplete(
        postalCode = "92230",
        city = "Châtillon",
        streetNumber = "123",
        streetName = "Avenue de la République",
        label = "123 Avenue de la République 92230 Châtillon",
        country = "FRA",
        streetId = "1234",
        longitude = null,
        latitude = null,
        checksum = "AZERTY="
    )
}
