package com.intermarche.moninter.ui.account.signup

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.StepsProgressBar
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialog
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarBack
import com.intermarche.moninter.ui.designsystem.utils.DialogUIState
import proguard.annotation.Keep

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpBaseScreenCompose(
    step: SignUpStepCompose,
    content: @Composable () -> Unit,
    onBackPressed: () -> Unit,
    onValidateStep: () -> Unit,
    dialogUiState: DialogUIState? = null,
    ctaLoading: Boolean = false,
) {
    Scaffold(
        topBar = {
            TopAppBarBack(
                titleRes = R.string.signup_email_title,
                onBack = { onBackPressed.invoke() },
            )
        },
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .padding(it),
        ) {
            Column(
                modifier = Modifier
                    .weight(1F)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                StepsProgressBar(
                    modifier = Modifier.fillMaxWidth(),
                    numberOfSteps = SignUpStepCompose.values().size,
                    currentStep = step.ordinal + 1,
                )
                TextTitle1(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    labelRes = step.titleID,
                )
                content()
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
            ) {
                ItmFilledButton(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .fillMaxWidth()
                        .padding(24.dp),
                    labelRes = step.ctaWording,
                    isLoading = ctaLoading,
                    onClick = { onValidateStep.invoke() },
                )
            }
        }
    }
    dialogUiState?.let {
        ItmDialog(error = it)
    }
}

@Keep
enum class SignUpStepCompose(@StringRes val titleID: Int, @StringRes val ctaWording: Int) {
    CREDS(R.string.signup_credentials_title, R.string.next),
    INFOS(R.string.signup_credentials_title, R.string.next),
    LOYALTY(R.string.signup_loyalty_card_section_title, R.string.next),
    OPTINS(R.string.signup_credentials_title, R.string.next),
}
