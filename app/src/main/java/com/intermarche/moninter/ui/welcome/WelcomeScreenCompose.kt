package com.intermarche.moninter.ui.welcome

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Surface
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.SubtitleB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMSB
import com.intermarche.moninter.ui.designsystem.foundations.TextDisplay
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarWithoutAction
import com.intermarche.moninter.ui.store.storeLocator.address.search.ROUND_CORNER_PERCENT
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreServiceUi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeScreenCompose(
    onSearchClick: () -> Unit,
    onLoginClick: () -> Unit
) {
    MonInterTheme {
        Scaffold(
            topBar = {
                TopAppBarWithoutAction(
                    titleRes = R.string.welcome_title
                )
            },
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier.fillMaxSize()
                    .padding(top = it.calculateTopPadding())
            ) {
                Image(
                    painter = painterResource(id = R.drawable.welcome_page_image),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                    contentDescription = null
                )
                Surface(
                    color = ItmColors.grey900.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.intermarche_white_logo),
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.height(48.dp))
                        SubtitleB(
                            labelRes = R.string.welcome_start_shopping_title,
                            color = ItmColors.white,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                        StoreServicesCompose()
                        Spacer(modifier = Modifier.height(32.dp))
                        DisabledSearchBarCompose(onClick = {
                            onSearchClick.invoke()
                        })
                        Spacer(modifier = Modifier.height(32.dp))
                        TextContentMR(
                            labelRes = R.string.welcome_start_shopping_description,
                            color = ItmColors.white,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(40.dp))
                        TextDisplay(
                            labelRes = R.string.or,
                            color = ItmColors.white
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        ItmFilledButton(
                            labelRes = R.string.welcome_signin_cta,
                            modifier = Modifier.padding(horizontal = 8.dp)
                                .fillMaxWidth(),
                            onClick = { onLoginClick.invoke() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DisabledSearchBarCompose(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(16.dp),
        shadowElevation = 4.dp,
        color = ItmColors.white,
        shape = RoundedCornerShape(ROUND_CORNER_PERCENT),
        border = BorderStroke(width = 1.dp, color = ItmColors.outline)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable {
                    onClick.invoke()
                }
        ) {
            Spacer(modifier = Modifier.width(24.dp))
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                modifier = Modifier.align(CenterVertically)
            )
            Spacer(modifier = Modifier.width(8.dp))
            TextContentMR(
                labelRes = R.string.store_locator_search_address_hint,
                modifier = Modifier.weight(1f)
                    .padding(vertical = 16.dp),
                color = ItmColors.grey400
            )
            Spacer(modifier = Modifier.width(24.dp))
        }
    }
}

@Composable
fun StoreServicesCompose() {
    Row {
        StoreServiceCompose(storeServiceUi = StoreServiceUi.DRIVE)
        Spacer(modifier = Modifier.width(48.dp))
        StoreServiceCompose(storeServiceUi = StoreServiceUi.SHIPPING)
    }
}

@Composable
fun StoreServiceCompose(storeServiceUi: StoreServiceUi) {
    Row(
        modifier = Modifier
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(
                id = storeServiceUi.whiteImageRes
            ),
            contentDescription = ""
        )
        TextContentMSB(
            labelRes = storeServiceUi.text,
            modifier = Modifier.padding(8.dp),
            color = ItmColors.white
        )
    }
}

@Preview
@Composable
fun WelcomeScreenComposePreview() {
    WelcomeScreenCompose({}, {})
}

@Preview
@Composable
fun DisabledSearchBarComposePreview() {
    DisabledSearchBarCompose({})
}
