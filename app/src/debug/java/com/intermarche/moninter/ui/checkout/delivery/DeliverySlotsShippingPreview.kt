package com.intermarche.moninter.ui.checkout.delivery

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Floor
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressInfo
import com.intermarche.moninter.domain.account.UserInfo
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

private val state = DeliverySlotsShippingUiState(
    isLoading = false,
    invalidAddress = UserAddress(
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
            country = Account.Country("FRA", "France"),
            mainAddress = "33 rue du chemin vert",
            postBox = "BP 467"
        ),
        userInfo = UserInfo(
            firstName = "Marcèle",
            lastName = "Michu",
            mobilePhoneNumber = "0600000000",
            homePhoneNumber = "0100000000"
        )
    ),
    address = "123 avenue de la Républiquue\n92320 Châtillon",
)

@Composable
@Preview
fun ShouldRectifyAddressPreview() {
    MonInterTheme {
        DeliverySlotsShippingView(
            state = state,
            onClickVerifyAddress = {},
            onSelectSuggestion = {},
            onClickExpandSuggestions = {},
            onSelectSupplement = {},
            onClickCancelRectifyAddress = {},
            onClickValidateAddress = {},
            onDismissAddressNotFoundPopup = {},
            onClickEditAddress = {}
        )
    }
}

@Composable
@Preview
fun RectifyAddressPreview() {
    MonInterTheme {
        DeliverySlotsShippingView(
            state = state.copy(
                suggestions = emptyList()
            ),
            onClickVerifyAddress = {},
            onSelectSuggestion = {},
            onClickExpandSuggestions = {},
            onSelectSupplement = {},
            onClickCancelRectifyAddress = {},
            onClickValidateAddress = {},
            onClickEditAddress = {},
            onDismissAddressNotFoundPopup = {}
        )
    }
}
