package com.intermarche.moninter.ui.account.signup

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpBaseScreenCompose(
    stepState: StepUiState,
    content: @Composable () -> Unit,
    onBackPressed: () -> Unit,
    onValidateStep: () -> Unit,
    dialogUiState: DialogUIState? = null,
    ctaShowLoading: Boolean = false,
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
                    numberOfSteps = stepState.numberOfSteps,
                    currentStep = stepState.currentStep.stepDisplay,
                )
                TextTitle1(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    labelResData = stepState.currentStep.title,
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
                    labelResData = stepState.currentStep.ctaWording,
                    isLoading = ctaShowLoading,
                    onClick = { onValidateStep.invoke() },
                )
            }
        }
    }
    dialogUiState?.let {
        ItmDialog(error = it)
    }
}
