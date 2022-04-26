package com.intermarche.moninter.ui.prospectus.prosprectusList

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.Loader
import com.intermarche.moninter.ui.home.UiHomeProspectus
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

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.prospectus_item_title)

        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                ProspectusScreen(
                    viewModel = viewModel,
                    onRetry = { viewModel.getProspectus() },
                    onProspectusClick = {
                        goTo(
                            FlutterProspectusActivity.createIntent(
                                this,
                                it.name,
                                it.catalogId,
                                it.homeProspectus
                            )
                        )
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
fun ProspectusScreen(
    viewModel: ProspectusListViewModel,
    onRetry: () -> Unit,
    onProspectusClick: (prospectus: UiHomeProspectus) -> Unit
) {
    val prospectusState: androidx.compose.runtime.State<State<List<UiHomeProspectus>>> =
        viewModel.state.collectAsState()
    when (val uiState = prospectusState.value) {
        is State.Loading -> Loader()
        is State.Success -> {
            if (uiState.data.isEmpty()) {
                EmptyState(
                    imageRef = R.drawable.img_prospectus_empty,
                    title = R.string.home_prospectus_empty
                )
            } else {
                ProspectusGridLayout(uiState.data, onProspectusClick = onProspectusClick)
            }
        }
        is State.Error -> {
            EmptyState(
                title = R.string.home_prospectus_error,
                desc = null,
                primaryActionLabel = R.string.retry,
                primaryAction = { onRetry() }
            )
        }
    }
}
