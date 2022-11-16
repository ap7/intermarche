package com.intermarche.moninter.ui.home.view

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.ui.designsystem.atoms.TagAccent
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.home.HomeUiState
import kotlinx.coroutines.flow.StateFlow

@Composable
fun StoreAndLastOrderCompose(
    state: StateFlow<HomeUiState>,
    onRedoOrderClick: () -> Unit,
    onOrderClick: (OrderPlaced) -> Unit,
    onClickStoreDetails: () -> Unit,
    onClickChangeStore: () -> Unit,
    onClickTimeSlots: () -> Unit
) {
    val currentState = state.collectAsState()

    currentState.value.apply {
        MonInterTheme {
            Column(modifier = Modifier.fillMaxWidth()) {
                NextTimeSlotView(
                    store = store,
                    driveTimeSlot = driveTimeSlot,
                    ladTimeSlot = ladTimeSlot,
                    onClick = onClickStoreDetails,
                    onClickChangeStore = onClickChangeStore,
                    onClickTimeSlots = onClickTimeSlots
                )

                storeMessage?.let {
                    StoreMessageCompose(message = it)
                }

                when (isRedoOrder) {
                    true -> RedoOrderCompose(
                        isNewFeatureSectionVisible = isRedoOrderNewFeatureVisible,
                        onRedoOrderClick = onRedoOrderClick
                    )
                    false -> orderInfo?.let {
                        LastOrderSection(
                            orderInfo = it,
                            onOrderClick = onOrderClick
                        )
                    }
                    else -> {
                    }
                }
            }
        }
    }
}

@Composable
fun StoreMessageCompose(message: String) {
    var numberLines by remember { mutableStateOf(1) }
    MonInterTheme {
        Card(
            elevation = CardDefaults.cardElevation(2.dp),
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .fillMaxWidth()
                .wrapContentHeight()
                .clickable {
                    numberLines = if (numberLines == 1) Int.MAX_VALUE else 1
                }
        ) {
            Row(
                modifier = Modifier
                    .padding(vertical = 16.dp)
                    .padding(end = 16.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_store_message),
                    contentDescription = null,
                    modifier = Modifier.padding(horizontal = 13.dp)
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            style = MaterialTheme.typography.headlineMedium,
                            text = stringResource(id = R.string.store_message_title)
                        )
                        Icon(
                            painter = painterResource(
                                id = if (numberLines != 1) {
                                    R.drawable.ic_keyboard_arrow_up
                                } else R.drawable.ic_keyboard_arrow_down
                            ),
                            contentDescription = "",
                            Modifier.align(Alignment.CenterVertically)
                        )
                    }
                    Text(
                        text = message,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = numberLines
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RedoOrderCompose(isNewFeatureSectionVisible: Boolean = true, onRedoOrderClick: () -> Unit) {
    MonInterTheme {
        Box(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            Card(
                elevation = CardDefaults.cardElevation(2.dp),
                colors = CardDefaults.cardColors(ItmColors.blueGrey),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onRedoOrderClick.invoke() }
            ) {
                ConstraintLayout(Modifier.fillMaxWidth().wrapContentHeight()) {
                    val (image, newFeature) = createRefs()

                    Image(
                        painterResource(R.drawable.ic_quick_shopping),
                        modifier = Modifier.constrainAs(image) {
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                            start.linkTo(parent.start)
                        },
                        contentDescription = null
                    )

                    Column(
                        verticalArrangement = Arrangement.SpaceAround,
                        modifier = Modifier.constrainAs(createRef()) {
                            top.linkTo(parent.top, margin = 8.dp)
                            bottom.linkTo(parent.bottom, margin = 8.dp)
                            start.linkTo(image.end, margin = 8.dp)
                            end.linkTo(newFeature.start)
                            width = Dimension.fillToConstraints
                        }
                    ) {
                        Text(
                            text = stringResource(id = string.home_redo_order_title),
                            fontFamily = opensansFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = stringResource(id = string.home_redo_order_action),
                            color = ItmColors.red500,
                            fontFamily = opensansFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    NewFeatureCompose(
                        modifier = Modifier.constrainAs(newFeature) {
                            top.linkTo(parent.top, margin = 8.dp)
                            end.linkTo(parent.end, margin = 16.dp)
                        }
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewRedoOrderCompose() {
    MonInterTheme {
        RedoOrderCompose {}
    }
}

@ExperimentalAnimationApi
@Preview
@Composable
fun PreviewMessagePdv() {
    MonInterTheme {
        StoreMessageCompose("tessdalpdzplds lqmldmalzd;dla; ldzad")
    }
}

@Composable
fun NewFeatureCompose(modifier: Modifier = Modifier) {
    TagAccent(
        stringResource(
            id = R.string.new_feature_section_title
        ),
        modifier
    )
}
