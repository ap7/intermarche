package com.intermarche.moninter.ui.account.management.discount

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.ui.account.management.AdvantageTileTypeUI
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.white
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont

const val VerticalGridMaxRow = 2

@Composable
fun AdvantagesGridTiles(type: AdvantageTileTypeUI, listenerFidelity: (FidelityActions) -> Unit) {
    Box(
        modifier = Modifier
            .size(150.dp)
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        ItmCard(
            modifier = Modifier.fillMaxSize(),
            withElevation = true,
            onClick = { listenerFidelity.invoke(type.action) },
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .background(white)
                    .fillMaxSize()
                    .padding(8.dp),
            ) {
                Image(
                    painter = painterResource(id = type.iconId),
                    contentDescription = "",
                    modifier = Modifier.size(40.dp),
                )
                Text(
                    text = stringResource(id = type.titleId).uppercase(),
                    fontFamily = intermarcheFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                )
                type.subtitleId?.let { subtitleId ->
                    stringResource(id = subtitleId).takeIf { it.isNotBlank() }?.apply {
                        Text(
                            text = this,
                            fontFamily = opensansFont,
                            fontWeight = FontWeight.Normal,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 12.sp,
                        )
                    }
                }
            }
        }
    }
}
