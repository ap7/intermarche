package com.intermarche.moninter.ui.communities.families

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject
import timber.log.Timber

class CommunityFamilyActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<CommunityFamilyActivity>()
    }

    @Inject
    lateinit var viewModelFactory: CommunityFamilyViewModelFactory
    private val viewModel by viewModels<CommunityFamilyViewModel> { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                CommunityFamilyScreen(viewModel, listenerAction)
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }

    private val listenerAction: (action: CommunityFamilyAction) -> Unit = {
        when (it) {
            is CommunityFamilyAction.EditChild -> {
                Timber.d("Edit ${it.index} child")
                // future us
            }
        }
    }
}

sealed class CommunityFamilyAction {
    class EditChild(val index: Int) : CommunityFamilyAction()
}
