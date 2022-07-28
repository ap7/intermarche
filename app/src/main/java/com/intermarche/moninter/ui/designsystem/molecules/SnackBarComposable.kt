package com.intermarche.moninter.ui.designsystem.molecules

import androidx.annotation.StringRes
import androidx.compose.material.ScaffoldState
import androidx.compose.material.Snackbar
import androidx.compose.material.SnackbarDuration
import androidx.compose.material.SnackbarHost
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString
import kotlinx.coroutines.flow.Flow

@Composable
fun ShowGenericErrorSnackBar(
    scaffoldState: ScaffoldState,
    @StringRes messageLabel: Int = R.string.error_ws,
    @StringRes actionLabel: Int = R.string.retry,
    onDismiss: () -> Unit,
    onRetry: () -> Unit
) {
    val message = toAnnotatedString(labelRes = messageLabel)
    val action = toAnnotatedString(labelRes = actionLabel)
    LaunchedEffect(scaffoldState.snackbarHostState) {
        val snackbarResult = scaffoldState.snackbarHostState.showSnackbar(
            message = message.toString(),
            actionLabel = action.toString()
        )
        when (snackbarResult) {
            SnackbarResult.Dismissed -> onDismiss()
            SnackbarResult.ActionPerformed -> onRetry()
        }
    }
}

@Composable
fun ItmRetrySnackbarHost(): @Composable (SnackbarHostState) -> Unit =
    {
        SnackbarHost(it) { data ->
            Snackbar(
                actionColor = ItmColors.red500,
                snackbarData = data
            )
        }
    }

@Composable
fun CollectMessagesForGenericSnackbar(
    snackbarData: Flow<SnackBarComposeDataHolder>,
    scaffoldState: ScaffoldState
) {
    LaunchedEffect(Unit) {
        snackbarData.collect { snackBarMessage ->
            scaffoldState.snackbarHostState.showSnackbar(
                message = snackBarMessage.message,
                duration = snackBarMessage.duration
            )
        }
    }
}

data class SnackBarComposeDataHolder(
    val message: String,
    val duration: SnackbarDuration = SnackbarDuration.Short
)
