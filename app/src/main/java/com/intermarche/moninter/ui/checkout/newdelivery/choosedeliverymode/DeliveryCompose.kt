package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.Scaffold
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment.Companion.CenterEnd
import androidx.compose.ui.Alignment.Companion.CenterStart
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.PrimaryButton
import com.intermarche.moninter.ui.designsystem.atoms.TextButtonS
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarBack
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

@Composable
fun ChooseDeliveryModeScreen(
    viewModel: ChooseDeliveryModeViewModel
) {
    Scaffold(
        topBar = { TopAppBarBack(onBack = viewModel::onClickBack, titleRes = R.string.delivery_mode_screen_title) },
        modifier = Modifier
            .fillMaxSize()

    ) { paddingValues ->
        val paddingModifier = Modifier.padding(paddingValues = paddingValues)
        Column(
            modifier = paddingModifier
                .fillMaxSize()
                .background(color = ItmColors.grey50)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = spacedBy(16.dp)
        ) {
            TextTitle1(
                labelRes = R.string.delivery_mode_title,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            )
            viewModel.deliveryModes.forEach { viewModel ->
                DeliveryModeCard(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun DeliveryModeCard(viewModel: DeliveryModeViewModel, modifier: Modifier = Modifier) {
    val state = viewModel.state.collectAsState()
    DeliveryModeCard(
        state = state.value,
        onClickSelect = viewModel::onClickSelect,
        onClickChangeUserAddress = (viewModel as? ShippingModeViewModel)?.let {
            it::onClickChangeUserAddress
        },
        modifier = modifier
    )
}

@Composable
fun DeliveryModeCard(
    state: DeliveryModeUiState,
    onClickSelect: () -> Unit,
    onClickChangeUserAddress: (() -> Unit)?,
    modifier: Modifier
) {
    with(state) {
        Row(
            modifier = modifier
                .clip(shape = RoundedCornerShape(8.dp))
                .background(color = ItmColors.white)
                .padding(16.dp),
            horizontalArrangement = spacedBy(12.dp)
        ) {
            Icon(
                painterResource(iconRes),
                contentDescription = "",
                modifier = Modifier.size(40.dp),
                tint = ItmColors.grey900
            )
            Column {
                Row {
                    TextTitle2(labelRes = titleRes, modifier = Modifier.weight(1f))
                    freeLabel?.let { TagPositive(labelResData = it) }
                }
                Row(verticalAlignment = CenterVertically) {
                    TextContentSR(
                        labelString = storeName,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    onClickChangeUserAddress?.let {
                        TextButtonS(
                            labelRes = R.string.delivery_card_change_address_cta,
                            onClick = it
                        )
                    }
                }
                Spacer(modifier.height(12.dp))
                TextContentMB(labelResData = timeslotsCountLabel)
                TextContentMR(labelResData = timeslotsStartLabel)
                TextContentMR(labelResData = timeslotsEndLabel)
                Spacer(modifier.height(16.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        horizontalArrangement = spacedBy(8.dp),
                        verticalAlignment = CenterVertically,
                        modifier = Modifier.align(CenterStart)
                    ) {
                        TextContentMR(
                            labelRes = R.string.delivery_card_more_info_cta,
                            color = ItmColors.grey500,
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_down),
                            contentDescription = null,
                            tint = ItmColors.grey500,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    PrimaryButton(
                        labelRes = R.string.delivery_card_cta,
                        onClick = onClickSelect,
                        modifier = Modifier.align(CenterEnd)
                    )
                }
            }
        }
    }
}

@Composable
fun TagPositive(
    labelResData: LabelHolder,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.height(22.dp),
        color = ItmColors.green500,
    ) {
        TextContentSB(
            labelResData = labelResData,
            color = ItmColors.white,
            modifier = Modifier.wrapContentHeight().padding(horizontal = 16.dp),
        )
    }
}
