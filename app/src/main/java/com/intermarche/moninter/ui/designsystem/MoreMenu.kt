package com.intermarche.moninter.ui.designsystem.organisms

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.design_system.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

@Composable
fun MoreMenu(
    actions: List<Pair<String, () -> Unit>>,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    var showMenu by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_more),
            contentDescription = contentDescription,
            tint = ItmColors.defaultTextColor,
            modifier = Modifier
                .clickable {
                    showMenu = true
                }
                .padding(8.dp)
                .size(24.dp)
        )

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false }
        ) {
            actions.forEach { (label, action) ->
                DropdownMenuItem(onClick = {
                    showMenu = false
                    action.invoke()
                }) {
                    Text(text = label)
                }
            }
        }
    }
}

@Preview
@Composable
fun PresentMoreMenu() {
    MonInterTheme {
        MoreMenu(
            actions = listOf(
                "Lorem" to {},
                "Ipsum" to {}
            )
        )
    }
}
