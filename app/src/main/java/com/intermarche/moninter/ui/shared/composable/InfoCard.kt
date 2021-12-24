package com.intermarche.moninter.ui.shared.composable

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R

@Composable
fun InfoCard(
    text: Any,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = colorResource(id = R.color.orange50_bg_warning),
        border = BorderStroke(1.dp, colorResource(id = R.color.golden))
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
                tint = colorResource(R.color.golden),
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

@Preview
@Composable
fun PresentInfoCard() {
    MonInterTheme {
        InfoCard("Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua. ")
    }
}
