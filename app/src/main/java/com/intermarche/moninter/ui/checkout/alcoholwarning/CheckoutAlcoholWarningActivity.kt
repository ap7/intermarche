package com.intermarche.moninter.ui.checkout.alcoholwarning

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.databinding.CheckoutWarningActivityBinding
import com.intermarche.moninter.domain.checkout.ShoppingCartSummary
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.cart.view.CheckoutFooter
import com.intermarche.moninter.ui.checkout.delivery.CheckoutFooterUiState
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CheckoutAlcoholWarningActivity : BaseActivity(R.layout.checkout_warning_activity) {

    companion object {
        private const val NEXT_STEP_PARAM = "NEXT_STEP_PARAM"
        private const val REQUEST_CODE_PARAM = "REQUEST_CODE_PARAM"
        private const val CART_SUMMARY_PARAM = "CART_SUMMARY_PARAM"

        fun createIntent(
            source: Context,
            nextStep: Intent,
            requestCode: Int,
            cartSummary: ShoppingCartSummary
        ): Intent {
            val intent = source.intentFor<CheckoutAlcoholWarningActivity>()
            intent.putExtra(NEXT_STEP_PARAM, nextStep)
            intent.putExtra(REQUEST_CODE_PARAM, requestCode)
            intent.putExtra(CART_SUMMARY_PARAM, cartSummary)
            return intent
        }
    }

    private val bindings by bind<CheckoutWarningActivityBinding>(R.id.root_view)

    @Inject
    lateinit var viewModelFactory: CheckoutAlcoholWarningViewModelFactory
    private val viewModel by viewModels<CheckoutAlcoholWarningViewModel> { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.checkoutComponent().inject(this)

        bindings.lifecycleOwner = this
        bindings.model = viewModel

        displayUpAsBack(true)
        toolbar?.setNavigationOnClickListener { onBackPressed() }

        viewModel.actionNextActivity.observe(this) { if (it) goToNextStep() }

        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.doOnStart()
            }
        }

        val bottomSheetBehaviour = BottomSheetBehavior.from(bindings.footer)
        bindings.footer.setContent {
            val state = viewModel.state.collectAsState()
            MonInterTheme {
                CheckoutFooter(
                    state = state.value,
                    bottomSheetBehaviour = bottomSheetBehaviour
                )
            }
        }
    }

    private fun goToNextStep() {
        val nextStep: Intent? = intent.getParcelableExtra(NEXT_STEP_PARAM)
        val requestCode: Int = intent.getIntExtra(REQUEST_CODE_PARAM, -1)

        if (nextStep == null || requestCode == -1) {
            finish()
            return
        }
        goTo(nextStep, requestCode = requestCode)
        finish() // Remove this activity from the back stack.
    }
}

class CheckoutAlcoholWarningViewModel(
    private val totalCommandUseCase: TotalCommandUseCase,
    private val tagManager: TagManager,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    val actionNextActivity = MutableLiveData<Boolean>()

    private val _state = MutableStateFlow(
        CheckoutFooterUiState(
            actionLabelRes = R.string.checkout_warning_footer_next_action,
            onClick = ::onClickOk
        )
    )
    val state: StateFlow<CheckoutFooterUiState> = _state

    suspend fun doOnStart() = withContext(backgroundDispatcher) {
        totalCommandUseCase.totalCommand.collect { totalCommand ->
            _state.update { it.copyTotalCommand(totalCommand) }
        }
    }

    private fun onClickOk() {
        tagManager.sendCheckoutNext(this::class.java.simpleName)
        actionNextActivity.value = true
    }
}

class CheckoutAlcoholWarningViewModelFactory(
    private val totalCommandUseCase: TotalCommandUseCase,
    private val tagManager: TagManager
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CheckoutAlcoholWarningViewModel(totalCommandUseCase, tagManager) as T
    }
}
