package com.intermarche.moninter.ui.account.management.accountinfo

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.R
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AccountInfoCompose(
    actionListener: (AccountInfoEntries) -> Unit,
    loading: MutableLiveData<Boolean>
) {
    val isLoading = loading.observeAsState()
    MonInterTheme {
        Column(
            modifier = Modifier
                .background(ItmColors.blueGrey)
                .verticalScroll(rememberScrollState())
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1F, true),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(AccountInfoEntries.values()) { entry ->
                    if (entry.isVisible) {
                        AccountInfoItem(imageRes = entry.imageRes, textRes = entry.textRes) {
                            actionListener(entry)
                        }
                    }
                }
            }

            Image(
                painterResource(id = R.drawable.fruits),
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                contentDescription = null
            )
        }
        if (isLoading.value == true) {
            ItmLoaderLarge()
        }
    }
}

enum class AccountInfoEntries(
    val imageRes: Int,
    val textRes: Int,
    val isVisible: Boolean = true,
    val interactionLabel: String
) {
    PROFILE(
        R.drawable.ic_compte_client,
        R.string.account_info_item_profile,
        interactionLabel = "mes_informations::mon_profil"
    ),
    ADDRESS(
        R.drawable.ic_address,
        R.string.account_info_item_address,
        interactionLabel = "mes_informations::mes_adresses"
    ),
    PAYMENT(
        R.drawable.ic_wallet_black,
        R.string.account_info_item_means_of_payment,
        FeatureFlippingConfig.isPelWalletEnabled(),
        interactionLabel = "mes_informations::mes_moyens_de_paiement"
    ),
    CREDENTIALS(
        R.drawable.ic_lock_black,
        R.string.account_info_item_credentials,
        interactionLabel = "mes_informations::mes_identifiants"
    ),
    CONSENT(
        R.drawable.ic_user_prefs,
        R.string.account_info_item_preferences,
        interactionLabel = "mes_informations::mes_préférences"
    )
}

@Composable
fun AccountInfoItem(imageRes: Int, textRes: Int, onClick: (() -> Unit)) {
    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .padding(8.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color = ItmColors.grey50, shape = CircleShape)
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = stringResource(id = textRes),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                modifier = Modifier.sizeIn(
                    minHeight = 42.dp
                ),
                text = stringResource(id = textRes),
                textAlign = TextAlign.Center,
                color = ItmColors.defaultTextColor,
                fontFamily = intermarcheFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview
@Composable
fun PreviewAccountInfoItem() {
    MonInterTheme {
        AccountInfoItem(
            imageRes = R.drawable.ic_compte_client,
            textRes = R.string.account_info_item_profile
        ) {}
    }
}

@Preview
@Composable
fun PreviewAccountInfoCompose() {
    MonInterTheme {
        AccountInfoCompose({}, MutableLiveData(false))
    }
}
