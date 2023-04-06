package com.intermarche.moninter.ui.account.games.instant

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject
import proguard.annotation.Keep

class InstantGameActivity : BaseActivity(R.layout.generic_activity_nocart_compose) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<InstantGameActivity>()
    }

    @Inject
    lateinit var viewModelFactory: InstantGameViewModelFactory
    private val viewModel by viewModels<InstantGameViewModel> { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                InstantGameCompose(viewModel.instantGameUiState.collectAsState().value, listener)
            }
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == android.R.id.home) {
            onBackPressed()
            true
        } else return super.onOptionsItemSelected(item)
    }

    private val listener: (InstantGameAction) -> Unit = {
        when (it) {
            InstantGameAction.ScanReceipt -> {
                // Future US to scan
            }
            InstantGameAction.ValidateReceipt -> {
                viewModel.sendReceiptNumber()
            }
            is InstantGameAction.ReceiptNumberUpdate -> {
                viewModel.updateReceiptNumber(it.value)
            }
        }
    }
}

@Keep
sealed class InstantGameAction {
    object ScanReceipt : InstantGameAction()
    object ValidateReceipt : InstantGameAction()
    class ReceiptNumberUpdate(val value: String) : InstantGameAction()
}

data class InstantGameUiState(
    val type: InstantGameType = InstantGameType.NO_CARD,
    val receiptNumber: String = ""
)

enum class InstantGameType {
    CARD,
    NO_CARD,
}
