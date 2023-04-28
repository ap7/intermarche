package com.intermarche.moninter.ui.account.games.instant

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity.Companion.EXTRA_BARCODE
import com.intermarche.moninter.ui.account.games.instant.views.InstantGameCompose
import com.intermarche.moninter.ui.account.loyalty.SimpleBarCodeScannerActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.shared.views.WebViewOverriderType.InstantGames.INSTANT_GAME_OVERRIDER
import com.intermarche.moninter.ui.shared.views.WebViewOverriderType.InstantGames.INSTANT_GAME_RESULT_CODE
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.webViewIntent
import javax.inject.Inject
import kotlinx.coroutines.launch
import proguard.annotation.Keep

class InstantGameActivity : BaseActivity(R.layout.generic_activity_nocart_compose) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<InstantGameActivity>()
    }

    @Inject
    lateinit var viewModelFactory: InstantGameViewModelFactory
    private val viewModel by viewModels<InstantGameViewModel> { viewModelFactory }

    private val webviewResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == INSTANT_GAME_RESULT_CODE) {
            viewModel.displayReward()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                InstantGameCompose(
                    viewModel.instantGameCampaign.collectAsState().value,
                    viewModel.instantGameUiState.collectAsState().value,
                    listener
                )
            }
        }
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.msgEvent.collect {
                    displaySnackbar(it)
                }
            }
        }
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.urlRedirection.collect {
                    webviewResult.launch(
                        webViewIntent(it, R.string.games_instant_title, INSTANT_GAME_OVERRIDER)
                    )
                }
            }
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        viewModel.getCampaignTheme()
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
                startForResult.launch(
                    SimpleBarCodeScannerActivity.createIntent(
                        this,
                        getString(R.string.games_instant_title)
                    )
                )
            }

            InstantGameAction.ValidateReceipt -> {
                viewModel.sendReceiptNumber()
            }

            is InstantGameAction.ReceiptNumberUpdate -> {
                viewModel.updateReceiptNumber(it.value)
            }

            InstantGameAction.ResetStep -> viewModel.resetStep()
            InstantGameAction.CreateCard -> {
                // Next US
            }

            InstantGameAction.GoBack -> viewModel.goBack()
        }
    }

    private val startForResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == RESULT_OK && result.data?.hasExtra(EXTRA_BARCODE) == true) {
            result.data?.let {
                viewModel.updateReceiptNumber(it.getStringExtra(EXTRA_BARCODE) ?: "")
                listener.invoke(InstantGameAction.ValidateReceipt)
            }
        }
    }
}

@Keep
sealed class InstantGameAction {
    object GoBack : InstantGameAction()
    object ScanReceipt : InstantGameAction()
    object ValidateReceipt : InstantGameAction()
    object ResetStep : InstantGameAction()
    object CreateCard : InstantGameAction()
    class ReceiptNumberUpdate(val value: String) : InstantGameAction()
}

data class InstantGameUiState(
    val type: InstantGameType = InstantGameType.NO_CARD,
    val receiptInfos: Pair<String, Boolean> = Pair("", false),
    val backHandlerEnabled: Boolean = false
)

enum class InstantGameType {
    CARD,
    NO_CARD,
    REWARD_WIN,
    REWARD_LOSE
}
