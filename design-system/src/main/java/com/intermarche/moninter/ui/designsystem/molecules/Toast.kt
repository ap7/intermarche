package com.intermarche.moninter.ui.designsystem.molecules

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import kotlinx.coroutines.launch

@Composable
fun ItmSnackBar(snackbarData: SnackbarData) {
    Snackbar(
        snackbarData,
        shape = RoundedCornerShape(8.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun PreviewSnackbar() {
    MonInterTheme {
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        Scaffold(
            snackbarHost = {
                SnackbarHost(snackbarHostState) {
                    ItmSnackBar(it)
                }
            },
        ) {
            Box(
                modifier = Modifier.fillMaxSize().padding(it),
                contentAlignment = Alignment.Center,
            ) {
                ItmFilledButton("Snack with Message", onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Message")
                    }
                })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun PreviewSnackbarDissmis() {
    MonInterTheme {
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        Scaffold(snackbarHost = {
            SnackbarHost(snackbarHostState) {
                ItmSnackBar(it)
            }
        }) {
            Box(
                modifier = Modifier.fillMaxSize().padding(it),
                contentAlignment = Alignment.Center,
            ) {
                ItmFilledButton("Snack with Message with dissmis", onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            "Message avec Dissmis",
                            withDismissAction = true,
                        )
                    }
                })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun PreviewSnackbarAction() {
    MonInterTheme {
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        Scaffold(snackbarHost = {
            SnackbarHost(snackbarHostState) {
                ItmSnackBar(it)
            }
        }) {
            Box(
                modifier = Modifier.fillMaxSize().padding(it),
                contentAlignment = Alignment.Center,
            ) {
                ItmFilledButton("Snack with Message with Action", onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Message", actionLabel = "Action")
                    }
                })
            }
        }
    }
}
