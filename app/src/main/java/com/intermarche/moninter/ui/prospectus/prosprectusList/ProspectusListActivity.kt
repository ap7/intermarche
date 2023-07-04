package com.intermarche.moninter.ui.prospectus.prosprectusList

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.home.UiHomeProspectus
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.prospectus.view.FlutterProspectusActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class ProspectusListActivity : BaseActivity(R.layout.generic_activity_nocart_compose) {

    companion object {
        fun createIntent(source: Context): Intent {
            return source.intentFor<ProspectusListActivity>()
        }
    }

    @Inject
    lateinit var viewModelFactory: ProspectusListViewModelFactory
    val viewModel by viewModels<ProspectusListViewModel> {
        viewModelFactory
    }

    val isIpaperEnabled by lazy {
        FeatureFlippingConfig.isProspectusIpaperEnabled()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.home_prospectus_bloc_item_title)
        lifecycle.addObserver(viewModel)

        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                val prospectusGridUiState = viewModel.state.collectAsStateWithLifecycle()
                ProspectusGridScreen(
                    prospectusGridUiState = prospectusGridUiState.value,
                    onRetry = { viewModel.reloadProspectus() },
                    onProspectusClick = {
                        if (isIpaperEnabled) {
                            openCustomTab(uri = it.catalogUrl.toUri())
                        } else {
                            goTo(
                                FlutterProspectusActivity.createIntent(
                                    this@ProspectusListActivity,
                                    it.name,
                                    it.catalogId
                                )
                            )
                        }
                    }
                )
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

@Composable
fun ProspectusGridScreen(
    prospectusGridUiState: State<ProspectusGridUiState>,
    onRetry: () -> Unit,
    onProspectusClick: (prospectus: UiHomeProspectus) -> Unit
) {
    when (prospectusGridUiState) {
        is State.Loading -> ItmLoaderLarge()
        is State.Success -> {
            if (prospectusGridUiState.data.uiHomeProspectusList.isEmpty()) {
                EmptyState(
                    imageRef = R.drawable.img_prospectus_empty,
                    titleRes = R.string.home_prospectus_empty
                )
            } else {
                ProspectusGridLayout(
                    prospectusGridUiState.data.uiHomeProspectusList,
                    onProspectusClick = onProspectusClick
                )
            }
        }

        is State.Error -> {
            EmptyState(
                titleRes = R.string.home_prospectus_error,
                primaryActionLabelRes = R.string.retry,
                primaryAction = { onRetry() }
            )
        }
    }
}
