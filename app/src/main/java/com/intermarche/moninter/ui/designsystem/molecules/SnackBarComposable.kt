package com.intermarche.moninter.ui.shared.composable

import androidx.compose.material.ScaffoldState
import androidx.compose.material.Snackbar
import androidx.compose.material.SnackbarHost
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString

@Composable
fun ShowGenericErrorSnackBar(
    scaffoldState: ScaffoldState,
    messageLabel: Any = R.string.error_ws,
    actionLabel: Any = R.string.retry,
    onDismiss: () -> Unit,
    onRetry: () -> Unit
) {
    val message = toAnnotatedString(messageLabel)
    val action = toAnnotatedString(actionLabel)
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
