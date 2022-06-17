package com.intermarche.moninter.ui.designsystem.atoms

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.utils.DP_24

@Composable
fun ToggleSection(
    label: String,
    expanded: Boolean,
    onExpand: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (Boolean) -> Unit
) {
    Column(
        modifier = modifier
            .padding(top = DP_24, bottom = DP_24)
            .animateContentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
                .clickable(
                    enabled = true,
                    onClickLabel = null,
                    onClick = { onExpand.invoke(!expanded) },
                    role = null,
                    indication = null, // rememberRipple(bounded = false),
                    interactionSource = remember { MutableInteractionSource() }
                )
        ) {
            Text(
                label,
                fontFamily = intermarcheFont,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f),
                color = ItmColors.shadeBlack90
            )
            Icon(
                painterResource(
                    if (expanded) R.drawable.ic_arrow_up
                    else R.drawable.ic_arrow_down
                ),
                contentDescription = null,
                modifier = Modifier
                    .width(24.dp)
                    .height(24.dp)
                    .padding(horizontal = 5.dp)

            )
        }
        content(expanded)
    }
}

@Preview
@Composable
private fun display() {
    MonInterTheme {
        Column {
            ToggleSection(label = "Trier par", expanded = false, onExpand = {}, content = {})
        }
    }
}
