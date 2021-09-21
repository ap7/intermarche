package com.intermarche.moninter.ui.home.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.ExperimentalUnitApi
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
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
import com.intermarche.moninter.ui.home.UiPendingOrder
import com.intermarche.moninter.ui.shared.composable.boldIntermarche
import com.intermarche.moninter.ui.shared.composable.boldOpen
import com.intermarche.moninter.utils.now
import java.util.Currency


@ExperimentalUnitApi
@ExperimentalMaterialApi
@Composable
fun PendingOrderSection(orderInfo: UiPendingOrder, onOrderClick: (OrderPlaced) -> Unit) {
    Box(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
        Card(elevation = 2.dp,
             modifier = Modifier
                     .fillMaxWidth()
                     .clickable { onOrderClick.invoke(orderInfo.order) },
             shape = RoundedCornerShape(4.dp)) {
            ConstraintLayout {
                val (image, status) = createRefs()

                Image(painterResource(orderInfo.accessModeImageRes),
                      modifier = Modifier.constrainAs(image) {
                          top.linkTo(parent.top)
                          bottom.linkTo(parent.bottom)
                          start.linkTo(parent.start, margin = 16.dp)
                      },
                      contentDescription = null)

                Column(verticalArrangement = Arrangement.SpaceAround,
                       modifier = Modifier.constrainAs(createRef()) {
                           top.linkTo(parent.top, margin = 8.dp)
                           bottom.linkTo(parent.bottom, margin = 8.dp)
                           start.linkTo(image.end, margin = 16.dp)
                           end.linkTo(status.start)
                           width = Dimension.fillToConstraints
                       }) {
                    Text(text = stringResource(id = string.my_order_home_title),
                         fontFamily = boldIntermarche
                    )
                    Text(text = orderInfo.pickUpDateTime)
                }
                Box(modifier = Modifier
                        .width(96.dp)
                        .background(Color(orderInfo.statusColorRes))
                        .constrainAs(status) {
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                            end.linkTo(parent.end)
                            height = Dimension.fillToConstraints
                        },
                    contentAlignment = Alignment.Center) {
                    Text(text = orderInfo.status,
                         style = TextStyle(color = Color.White,
                                           fontFamily = boldOpen
                         ),
                         maxLines = 3,
                         textAlign = TextAlign.Center,
                         fontSize = TextUnit(11.0F, TextUnitType.Sp))
                }
            }
        }
    }
}

@ExperimentalMaterialApi
@ExperimentalUnitApi
@Preview
@Composable
fun PreviewPendingOrderCompose() {
    val orderInfo = UiPendingOrder(order = OrderPlaced(orderNumber = "584798572", storeName = "Gauchy", deliveryMethod = DRIVE, status = CONFIRMED, creationDateTime = now(), itemCount = 1, pickupTimeSlot = TimeSlot(start = now(), end = now()), deliveryDateTime = null, paymentOption = PaymentOption(method = CARD, type = TERMINAL), store = StoreInfo(storeId = "01309", address = "Rue Auguste Delaune", zipCode = "02430", city = "Gauchy", region = "NORD", tradeName = "Intermarche", model = "Hyper"), totalPayable = 150.92, isCancelable = true, items = emptyList(), currency = Currency.getInstance("EUR"), invoiceUrl = ""), title = "Bonjour Malek", pickUpDateTime = "À retirer le 07/09 à 10:00", accessModeImageRes = 2131231132, status = "Confirmée", statusColorRes = -751046)
    PendingOrderSection(orderInfo = orderInfo, onOrderClick = {})
}