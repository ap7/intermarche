package com.intermarche.moninter.ui.home.view

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption.Method.CARD
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption.Type.TERMINAL
import com.intermarche.moninter.domain.order.OrderPlaced.Status.CONFIRMED
import com.intermarche.moninter.domain.order.OrderPlaced.StoreInfo
import com.intermarche.moninter.domain.order.OrderPlaced.TimeSlot
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.home.UiLastOrder
import com.intermarche.moninter.utils.now
import java.util.Currency

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LastOrderSection(orderInfo: UiLastOrder, onOrderClick: (OrderPlaced) -> Unit) {
    MonInterTheme {
        Box(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            Card(
                elevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOrderClick.invoke(orderInfo.order) },
                shape = RoundedCornerShape(4.dp)
            ) {
                ConstraintLayout {
                    val (image) = createRefs()

                    Image(
                        painterResource(orderInfo.accessModeImageRes),
                        modifier = Modifier
                            .size(24.dp)
                            .constrainAs(image) {
                                top.linkTo(parent.top)
                                bottom.linkTo(parent.bottom)
                                start.linkTo(parent.start, margin = 16.dp)
                            },
                        contentDescription = null
                    )

                    Column(
                        verticalArrangement = Arrangement.SpaceAround,
                        modifier = Modifier.constrainAs(createRef()) {
                            top.linkTo(parent.top, margin = 8.dp)
                            bottom.linkTo(parent.bottom, margin = 8.dp)
                            start.linkTo(image.end, margin = 16.dp)
                            end.linkTo(parent.end)
                            width = Dimension.fillToConstraints
                        }
                    ) {
                        Row {
                            Text(
                                text = stringResource(id = string.my_order_home_title),
                                fontFamily = intermarcheFont,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = orderInfo.status,
                                color = Color(orderInfo.statusColorRes),
                                fontFamily = intermarcheFont,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(text = orderInfo.pickUpDateTime)
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewLastOrderCompose() {
    val orderInfo = UiLastOrder(
        order = OrderPlaced(
            orderNumber = "584798572",
            storeName = "Gauchy",
            deliveryMethod = DRIVE,
            status = CONFIRMED,
            creationDateTime = now(),
            itemCount = 1,
            pickupTimeSlot = TimeSlot(start = now(), end = now()),
            deliveryDateTime = null,
            paymentOption = PaymentOption(method = CARD, type = TERMINAL),
            store = StoreInfo(
                storeId = "01309",
                address = "Rue Auguste Delaune",
                zipCode = "02430",
                city = "Gauchy",
                region = "NORD",
                tradeName = "Intermarche",
                model = "Hyper"
            ),
            totalPayable = 150.92,
            totalPaid = 150.92,
            isCancelable = true,
            items = emptyList(),
            currency = Currency.getInstance("EUR"),
            invoiceUrl = ""
        ),
        title = "Bonjour Malek",
        pickUpDateTime = "À retirer le 07/09 à 10:00",
        accessModeImageRes = 2131231132,
        status = "Confirmée",
        statusColorRes = -751046
    )
    LastOrderSection(orderInfo = orderInfo, onOrderClick = {})
}
