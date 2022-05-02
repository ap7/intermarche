package com.intermarche.moninter.ui.designsystem.molecules

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString

@Composable
fun InfoCard(
    text: Any,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = ItmColors.orange50,
        border = BorderStroke(1.dp, ItmColors.orange500)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(vertical = 8.dp, horizontal = 16.dp)
        ) {
            Icon(
                painterResource(
                    id = R.drawable.ic_warning_closed_rayon
                ),
                contentDescription = null,
                tint = ItmColors.orange500,
                modifier = Modifier.padding(end = 16.dp)
            )
            Text(
                toAnnotatedString(label = text),
                style = MaterialTheme.typography.body1,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun InfoHeader(text: Any, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ItmColors.orange50)
            .padding(16.dp)
    ) {
        Icon(
            painterResource(id = R.drawable.ic_info),
            contentDescription = null,
            tint = ItmColors.grey900,
            modifier = Modifier
                .height(16.dp)
                .width(16.dp)
                .padding(end = 8.dp)
        )
        Text(
            toAnnotatedString(text),
            color = ItmColors.grey900,
            lineHeight = 18.sp,
            fontSize = 13.sp,
            fontFamily = opensansFont,
            fontWeight = FontWeight.Normal
        )
    }
}

@Preview
@Composable
fun PresentInfoCard() {
    val message = "Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy " +
        "eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua."

    MonInterTheme {
        Column {
            InfoCard(message)
            Spacer(Modifier.height(24.dp))
            InfoHeader(text = message)
        }
    }
}
