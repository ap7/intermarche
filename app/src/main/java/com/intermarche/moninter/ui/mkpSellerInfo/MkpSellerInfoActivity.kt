package com.intermarche.moninter.ui.mkpSellerInfo

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Vendeur
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class MkpSellerInfoActivity : BaseActivity(R.layout.generic_activity_nocart_compose) {
    companion object {
        private const val SELLER_EXTRA_KEY = "seller_key_extra"
        fun createIntent(source: Context, seller: Vendeur): Intent {
            return source.intentFor<MkpSellerInfoActivity>().apply {
                putExtra(SELLER_EXTRA_KEY, seller)
            }
        }
    }

    @Inject
    lateinit var viewModelFactory: MkpSellerInfoViewModelFactory
    val viewModel by viewModels<MkpSellerInfoViewModel> {
        viewModelFactory
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        intent.getParcelableExtra<Vendeur>(SELLER_EXTRA_KEY)?.let {
            val name = it.name
            val id = it.id
            if (name != null && id != null) {
                supportActionBar?.title = name
                viewModel.getMkpSellerInfo(id)
                findViewById<ComposeView>(R.id.generic_compose_view).setContent {
                    MonInterTheme {
                        MkpSellerInfoScreen(
                            viewModel = viewModel,
                            onRetry = {
                                viewModel.getMkpSellerInfo(id)
                            }
                        )
                    }
                }
            } else {
                finish()
            }
        } ?: finish()
    }
}
