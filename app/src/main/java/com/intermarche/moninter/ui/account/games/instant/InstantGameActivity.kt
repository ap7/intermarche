package com.intermarche.moninter.ui.account.games.instant

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.Keep
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity.Companion.EXTRA_BARCODE
import com.intermarche.moninter.ui.account.games.instant.views.InstantGameCompose
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.account.loyalty.SimpleBarCodeScannerActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.signup.loyalty.LoyaltySingleEvent
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.shared.entities.parcelable
import com.intermarche.moninter.ui.shared.views.WebViewOverriderType.InstantGames.INSTANT_GAME_OVERRIDER
import com.intermarche.moninter.ui.shared.views.WebViewOverriderType.InstantGames.INSTANT_GAME_RESULT_CODE
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.webViewIntent
import javax.inject.Inject
import kotlinx.coroutines.launch

class InstantGameActivity : BaseActivity(R.layout.generic_activity_nocart_compose) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<InstantGameActivity>()
    }

    @Inject
    lateinit var viewModelFactory: InstantGameViewModelFactory
    private val viewModel by viewModels<InstantGameViewModel> { viewModelFactory }

    private val receiptCodeLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == RESULT_OK && result.data?.hasExtra(EXTRA_BARCODE) == true) {
            result.data?.let {
                viewModel.updateReceiptNumber(it.getStringExtra(EXTRA_BARCODE) ?: "")
                gamesAction.invoke(InstantGameAction.ValidateReceipt)
            }
        }
    }

    private val tosLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val tos = it.data?.parcelable<LoyaltyTosData>(LoyaltyTosActivity.TOS_EXTRA_KEY)
            tos?.let {
                viewModel.tos = it
                viewModel.updateLoyaltyStateWithCGUResult(true)
            }
        }

    private val cardScannerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val code = it.data?.getStringExtra(EXTRA_BARCODE)
            viewModel.checkAndUpdateCardNumber(code ?: "")
        }

    private val webviewLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == INSTANT_GAME_RESULT_CODE) {
            viewModel.displayReward()
        }
    }

    private val gamesAction: (InstantGameAction) -> Unit = {
        when (it) {
            InstantGameAction.ScanReceipt -> {
                receiptCodeLauncher.launch(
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

            InstantGameAction.AddCardToAccount -> {
                viewModel.createCard()
            }

            InstantGameAction.GoAccount -> goTo(AccountActivity.createIntent(this))
            InstantGameAction.GoShopping -> {
                goTo(ProductUniversesActivity.createIntent(this))
            }

            is InstantGameAction.PlaySession -> {
                viewModel.playSession(it.value)
            }

            InstantGameAction.HowToPlay -> {
                // Future US
            }
        }
    }

    private val eventCard: (LoyaltySingleEvent) -> Unit = {
        when (it) {
            is LoyaltySingleEvent.OnLoyaltyChoice -> {
                viewModel.updateLoyaltyChoice(it.uiLoyaltyChoiceState)
            }

            LoyaltySingleEvent.ScanCard -> {
                cardScannerLauncher.launch(
                    SimpleBarCodeScannerActivity.createIntent(
                        this,
                        null
                    )
                )
            }

            LoyaltySingleEvent.ShowCGU -> {
                tosLauncher.launch(
                    LoyaltyTosActivity.createIntent(
                        source = this,
                        withResult = true
                    )
                )
            }

            is LoyaltySingleEvent.OnCheckCGU -> {
                viewModel.updateLoyaltyStateWithCGUResult(it.value)
            }

            is LoyaltySingleEvent.OnCardNumberChange -> {
                viewModel.checkAndUpdateCardNumber(it.number)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                InstantGameCompose(
                    viewModel.instantGameCampaign.collectAsStateWithLifecycle().value,
                    viewModel.instantGameUiState.collectAsStateWithLifecycle().value,
                    viewModel.observeState().collectAsStateWithLifecycle().value,
                    viewModel.getGameCardState().collectAsStateWithLifecycle().value,
                    gamesAction,
                    eventCard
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
                    webviewLauncher.launch(
                        webViewIntent(it, R.string.games_instant_title, INSTANT_GAME_OVERRIDER)
                    )
                }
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
}

@Keep
sealed class InstantGameAction {
    object GoAccount : InstantGameAction()
    object GoShopping : InstantGameAction()
    object ScanReceipt : InstantGameAction()
    object ValidateReceipt : InstantGameAction()
    object ResetStep : InstantGameAction()
    object HowToPlay : InstantGameAction()
    object AddCardToAccount : InstantGameAction()
    class ReceiptNumberUpdate(val value: String) : InstantGameAction()
    class PlaySession(val value: String) : InstantGameAction()
}

data class InstantGameUiState(
    val hasCard: Boolean = false,
    val type: InstantGameType = InstantGameType.INPUT,
    val receiptInfos: Pair<String, Boolean> = Pair("", false),
    val backHandlerEnabled: Boolean = false,
    val cardCreationValid: Boolean = false,
    val winnerStatus: Boolean = false,
    val hideRewardCard: Boolean = false
)

enum class InstantGameType {
    CARD,
    INPUT,
    REWARD,
    CARD_CREATED,
}
