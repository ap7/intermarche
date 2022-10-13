package com.intermarche.moninter.ui.checkout.newdelivery

import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode.DeliveryModeCard
import com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode.DeliveryModeUiState
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.quantityStringRes
import com.intermarche.moninter.ui.designsystem.utils.stringRes

val driveDeliveryModeFixture = DeliveryModeUiState(
    iconRes = R.drawable.ic_drive_pieton,
    titleRes = R.string.delivery_card_title_shipping,
    storeName = "Intermarché Super Marseille",
    timeslotsCountLabel = quantityStringRes(R.plurals.delivery_card_timeslots_availables, 25, 25),
    timeslotsStartLabel = stringRes(R.string.delivery_card_timeslots_start, "aujourd'hui", "12h00"),
    timeslotsEndLabel = stringRes(R.string.delivery_card_timeslots_end, "vendredi 28 décembre", "20h00"),
    expanded = false,
    freeLabel = LabelHolder.StringData("Offerte dès 150 € d'achats")
)

@Composable
@Preview
fun DeliveryModeCardPreview() {
    MonInterTheme {
        Column(verticalArrangement = spacedBy(16.dp)) {

            DeliveryModeCard(
                state = driveDeliveryModeFixture,
                onClickSelect = { /*TODO*/ },
                onClickChangeUserAddress = { },
                modifier = Modifier.width(360.dp)
            )
            DeliveryModeCard(
                state = driveDeliveryModeFixture,
                onClickSelect = { /*TODO*/ },
                onClickChangeUserAddress = { },
                modifier = Modifier.width(328.dp)
            )
            DeliveryModeCard(
                state = driveDeliveryModeFixture,
                onClickSelect = { /*TODO*/ },
                onClickChangeUserAddress = { },
                modifier = Modifier.width(300.dp)
            )
        }
    }
}
