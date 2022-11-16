package com.intermarche.moninter.ui.utils

import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.molecules.ItmSnackBar
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ShowGenericErrorSnackBar(
    snackbarHostState: SnackbarHostState,
    @StringRes messageLabel: Int = R.string.error_ws,
    @StringRes actionLabel: Int = R.string.retry,
    onDismiss: () -> Unit,
    onRetry: () -> Unit
) {
    val message = toAnnotatedString(labelRes = messageLabel)
    val action = toAnnotatedString(labelRes = actionLabel)
    LaunchedEffect(Unit) {
        val snackbarResult = snackbarHostState.showSnackbar(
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
fun ItmSnackbarHost(
    snackbarHostState: SnackbarHostState
) {
    SnackbarHost(snackbarHostState) { data ->
        ItmSnackBar(
            snackbarData = data
        )
    }
}

@Composable
fun CollectMessagesForGenericSnackbar(
    snackbarData: Flow<SnackBarComposeDataHolder>,
    snackbarHostState: SnackbarHostState
) {
    LaunchedEffect(Unit) {
        snackbarData.collectLatest { snackBarMessage ->
            snackbarHostState.showSnackbar(
                message = snackBarMessage.message,
                duration = snackBarMessage.duration,
                actionLabel = snackBarMessage.actionLabel,
                withDismissAction = snackBarMessage.withDismissAction
            )
        }
    }
}

data class SnackBarComposeDataHolder(
    val message: String,
    val duration: SnackbarDuration = SnackbarDuration.Short,
    val actionLabel: String? = null,
    val withDismissAction: Boolean = false
)
