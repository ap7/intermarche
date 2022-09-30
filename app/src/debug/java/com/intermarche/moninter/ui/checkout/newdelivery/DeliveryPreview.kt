package com.intermarche.moninter.ui.checkout.newdelivery

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode.DeliveryModeCard
import com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode.DeliveryModeUiState
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.utils.quantityStringRes
import com.intermarche.moninter.ui.designsystem.utils.stringRes

val driveDeliveryModeFixture = DeliveryModeUiState(
    iconRes = R.drawable.ic_drive_pieton,
    titleRes = R.string.delivery_card_title_pickup,
    storeName = "Intermarché Super Marseille",
    timeslotsCountLabel = quantityStringRes(R.plurals.delivery_card_timeslots_availables, 25, 25),
    timeslotsStartLabel = stringRes(R.string.delivery_card_timeslots_start, "aujourd'hui à 12h00"),
    timeslotsEndLabel = stringRes(R.string.delivery_card_timeslots_end, "vendredi 28 décembre à 20h00"),
    expanded = false,
    freeLabel = null
)

@Composable
@Preview
fun DeliveryModeCardPreview() {
    MonInterTheme {
        DeliveryModeCard(
            state = driveDeliveryModeFixture,
            onClickSelect = { /*TODO*/ },
            onClickChangeUserAddress = { },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
