package com.intermarche.moninter.ui.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarSearch
import com.intermarche.moninter.ui.shared.composable.PresentTypography

private val iconsSuggestions = R.drawable::class.java.fields.map {
    val name = it.getName()
    val resourceId = it.getInt(null)

    DSComponent.DSIcon(name, resourceId) to name
}

private val typoSuggestions = listOf(
    "display/display-app",
    "heading/title1/title1-app",
    "heading/title2/title2-app",

    "body/content-L/content-L-R",
    "body/content-L/content-L-SB",
    "body/content-L/content-L-B",

    "body/content-L/content-M-R",
    "body/content-L/content-M-SB",
    "body/content-L/content-M-B",

    "body/content-L/content-S-R",
    "body/content-L/content-S-SB",
    "body/content-L/content-S-B",
).map { DSComponent.DSTypo to it }

private val suggestions = typoSuggestions + iconsSuggestions

private sealed class DSComponent {
    data class DSIcon(val name: String, val resId: Int) : DSComponent()
    object DSTypo : DSComponent()
}

@Composable
private fun PresentIcon(drawableRes: Int, name: String) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = spacedBy(16.dp),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Image(painterResource(id = drawableRes), null)
            TextContentMR(labelString = name)
        }
    }
}

private fun normalizeInputs(input: String): String {
    return input.lowercase().replace("[^A-Za-z0-9]".toRegex(), "")
}

private fun filterSuggestions(input: String): List<Pair<DSComponent, String>> {
    return suggestions.filter {
        normalizeInputs(it.second).contains(normalizeInputs(input))
    }
}

@Composable
fun SearchDesignSystemScreen(
    onBack: () -> Unit,
) {
    val input = remember { mutableStateOf("") }
    val suggestions = remember { mutableStateOf(emptyList<Pair<DSComponent, String>>()) }

    val showValue = remember { mutableStateOf<DSComponent?>(null) }

    val focusRequester = remember { FocusRequester() }

    Column(
        modifier = Modifier
            .background(ItmColors.white)
            .fillMaxSize(),
    ) {
        TopAppBarSearch(
            hint = R.string.hint_editext_comment,
            onBack = onBack,
            value = input.value,
            onValueChange = {
                showValue.value = null
                input.value = it
                suggestions.value = filterSuggestions(it)
            },
            focusRequester = focusRequester,
        )
        LaunchedEffect(Unit) {
            if (input.value.isEmpty()) {
                focusRequester.requestFocus()
            }
        }

        showValue.value?.let {
            when (it) {
                is DSComponent.DSIcon -> PresentIcon(it.resId, it.name)
                is DSComponent.DSTypo -> PresentTypography()
            }
        } ?: if (suggestions.value.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
            ) {
                items(suggestions.value) { suggestion ->
                    TextContentSR(
                        labelString = suggestion.second,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .clickable { showValue.value = suggestion.first },
                    )
                }
            }
        } else { /* mandatory else */ }
    }
}
