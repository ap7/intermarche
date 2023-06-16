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
import com.intermarche.moninter.analytics.TagManager.PDMData.INTERACTION_INSTANT_GAME_CARD
import com.intermarche.moninter.analytics.TagManager.PDMData.INTERACTION_INSTANT_GAME_CARD_CREATED
import com.intermarche.moninter.analytics.TagManager.PDMData.INTERACTION_INSTANT_GAME_CARD_CREATED_ACCOUNT
import com.intermarche.moninter.analytics.TagManager.PDMData.INTERACTION_INSTANT_GAME_CARD_SHOPPING
import com.intermarche.moninter.analytics.TagManager.PDMData.INTERACTION_INSTANT_GAME_HOW_TO_PLAY
import com.intermarche.moninter.analytics.TagManager.PDMData.INTERACTION_INSTANT_GAME_NO_CARD
import com.intermarche.moninter.analytics.TagManager.PDMData.INTERACTION_INSTANT_GAME_NO_CARD_PLAY_AGAIN
import com.intermarche.moninter.analytics.TagManager.PDMData.INTERACTION_INSTANT_GAME_RULES
import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity.Companion.EXTRA_BARCODE
import com.intermarche.moninter.ui.account.games.instant.views.InstantGameCompose
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.account.loyalty.SimpleBarCodeScannerActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.signup.loyalty.LoyaltySingleEvent
import com.intermarche.moninter.ui.account.signup.loyalty.UiLoyaltyChoiceState
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.shared.entities.parcelable
import com.intermarche.moninter.ui.shared.views.WebViewOverriderType.InstantGames.INSTANT_GAME_OVERRIDER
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
                gamesAction.invoke(InstantGameAction.ValidateReceipt(true))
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
    ) { _: ActivityResult ->
        viewModel.displayReward()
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

            is InstantGameAction.ValidateReceipt -> {
                tagManager.tagEvent(
                    INTERACTION_INSTANT_GAME_NO_CARD,
                    if (it.fromScan) "scan" else "manuel"
                )
                viewModel.sendReceiptNumber()
            }

            is InstantGameAction.ReceiptNumberUpdate -> {
                viewModel.updateReceiptNumber(it.value)
            }

            InstantGameAction.ResetStep -> {
                viewModel.resetStep()
                tagManager.tagEvent(INTERACTION_INSTANT_GAME_NO_CARD_PLAY_AGAIN)
            }

            InstantGameAction.AddCardToAccount -> {
                tagManager.tagEvent(
                    INTERACTION_INSTANT_GAME_CARD_CREATED,
                    if (viewModel.getSelectedChoice() is UiLoyaltyChoiceState.AttachCardOption)
                        "1" else "2"
                )
                viewModel.createCard()
            }

            InstantGameAction.GoAccount -> {
                goTo(AccountActivity.createIntent(this))
                tagManager.tagEvent(INTERACTION_INSTANT_GAME_CARD_CREATED_ACCOUNT)
            }
            InstantGameAction.GoShopping -> {
                goTo(HomeActivity.createIntent(this))
                tagManager.tagEvent(INTERACTION_INSTANT_GAME_CARD_SHOPPING)
            }

            is InstantGameAction.PlaySession -> {
                viewModel.playSession(it.value)
                tagManager.tagEvent(INTERACTION_INSTANT_GAME_CARD)
            }

            InstantGameAction.HowToPlay -> {
                viewModel.getGamesHowToPlay()
                tagManager.tagEvent(INTERACTION_INSTANT_GAME_HOW_TO_PLAY)
            }

            InstantGameAction.Rules -> {
                viewModel.getGamesRules()
                tagManager.tagEvent(INTERACTION_INSTANT_GAME_RULES)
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
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.customTabs.collect { openCustomTab(it) }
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
    class ValidateReceipt(val fromScan: Boolean = false) : InstantGameAction()
    object ResetStep : InstantGameAction()
    object HowToPlay : InstantGameAction()
    object Rules : InstantGameAction()
    object AddCardToAccount : InstantGameAction()
    class ReceiptNumberUpdate(val value: String) : InstantGameAction()
    class PlaySession(val value: String) : InstantGameAction()
}

data class InstantGameUiState(
    val hasCard: Boolean = false,
    val type: InstantGameType = InstantGameType.INPUT,
    val receiptInfos: InstantGameInputInfos = InstantGameInputInfos(),
    val backHandlerEnabled: Boolean = false,
    val cardCreationValid: Boolean = false,
    val playLoading: Boolean = false,
    val playError: Boolean = false,
    val winnerStatus: Boolean = false,
    val hideRewardCard: Boolean = false
)

data class InstantGameInputInfos(
    val receiptValue: String = "",
    val inputError: InstantGameInputError = InstantGameInputError.SIZE
) {
    fun hasInputErrorMessage() = inputError == InstantGameInputError.API

    fun hasError() = inputError != InstantGameInputError.NONE
}

enum class InstantGameType {
    CARD,
    INPUT,
    REWARD,
    CARD_CREATED,
}

enum class InstantGameInputError {
    NONE,
    SIZE,
    API
}
