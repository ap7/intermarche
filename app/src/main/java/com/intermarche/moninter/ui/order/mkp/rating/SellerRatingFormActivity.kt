package com.intermarche.moninter.ui.order.mkp.rating

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.TechnicalException
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.coroutines.launch
import javax.inject.Inject

class SellerRatingFormActivity : BaseActivity(layoutId = R.layout.generic_activity_nocart_compose) {

    companion object {
        private const val ORDER_ID_EXTRA_KEY = "ORDER_ID_KEY"
        fun createIntent(context: Context, orderId: String) =
            context.intentFor<SellerRatingFormActivity>().apply {
                putExtra(ORDER_ID_EXTRA_KEY, orderId)
            }
    }

    @Inject
    lateinit var factoryProvider: SellerRatingFormViewModelFactoryProvider
    private val viewModel by viewModels<SellerRatingFormViewModel> {
        factoryProvider.create(intent.getStringExtra(ORDER_ID_EXTRA_KEY)!!)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                SellerRatingFormScreen(
                    uiState = viewModel.formUiState.collectAsStateWithLifecycle(),
                    actions = {
                        when (it) {
                            is SellerRatingFormActions.FormSubjectValueChange -> {
                                viewModel.updateFormSubjectRating(it.uiRatingSubject)
                            }
                            is SellerRatingFormActions.GlobalRatingChange -> {
                                viewModel.updateGlobalRating(it.rating)
                            }
                            SellerRatingFormActions.RetryFetchForm -> {
                                viewModel.fetchForm()
                            }
                            SellerRatingFormActions.SendRatings -> {
                                tagManager.tagSellerRatingFormValidation(
                                    viewModel.formUiState.value.globalRating.toString(),
                                )
                                viewModel.sendRating()
                            }
                        }
                    },
                )
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                collectEvents()
            }
        }
    }

    private suspend fun collectEvents() {
        viewModel.singleEvent.collect {
            when (it) {
                is SellerRatingFormViewModel.SingleEvent.FinishWithSuccess -> {
                    setResult(RESULT_OK)
                    finish()
                }
                SellerRatingFormViewModel.SingleEvent.ShowValidationError -> {
                    displaySnackbar(
                        messageString = TechnicalException()
                            .toCommonErrorString(resources),
                        duration = Snackbar.LENGTH_LONG,
                    )
                }
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}
