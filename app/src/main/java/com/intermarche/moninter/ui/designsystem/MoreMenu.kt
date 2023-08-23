package com.intermarche.moninter.ui.designsystem.organisms

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.IconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumTouchTargetEnforcement
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.design_system.R.drawable
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreMenu(
    actions: List<Pair<String, () -> Unit>>,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    iconModifier: Modifier = Modifier.size(24.dp),
) {
    var showMenu by remember { mutableStateOf(false) }
    Column(
        modifier = modifier,
    ) {
        CompositionLocalProvider(LocalMinimumTouchTargetEnforcement provides false) {
            IconButton(onClick = { showMenu = true }) {
                Icon(
                    painter = painterResource(id = drawable.ic_more),
                    contentDescription = contentDescription,
                    tint = ItmColors.defaultTextColor,
                    modifier = iconModifier,
                )
            }
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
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
                "Ipsum" to {},
            ),
        )
    }
}
