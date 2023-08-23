package com.intermarche.moninter.ui.mkp.sellerinfo

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Divider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.mkpsellerinfo.MkpSellerEvaluation
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderSmall
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.molecules.ItmRatingGlobal
import com.intermarche.moninter.ui.designsystem.molecules.ItmRatingPost
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState
import com.intermarche.moninter.ui.designsystem.utils.OnBottomReached
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class MkpSellerEvaluationsListActivity : BaseActivity(R.layout.generic_activity_nocart_compose) {
    @Inject
    lateinit var factoryBuilder: MkpSellerEvaluationListViewModelFactoryBuilder

    companion object {
        const val SELLER_ID_KEY = "seller_id_key"
        const val SELLER_RATING_KEY = "seller_rating_key"
        fun createIntent(source: Context, sellerId: String, sellerRating: Float?): Intent {
            return source.intentFor<MkpSellerEvaluationsListActivity>().apply {
                putExtra(SELLER_ID_KEY, sellerId)
                sellerRating?.let {
                    putExtra(SELLER_RATING_KEY, sellerRating)
                }
            }
        }
    }

    val viewModel: MkpSellerEvaluationListViewModel by viewModels {
        factoryBuilder.buildFactory(intent.getStringExtra(SELLER_ID_KEY) ?: "")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize(),
                ) {
                    MkpSellerEvaluationListScreen(
                        viewModel = viewModel,
                        globalReview = intent.extras?.getFloat(SELLER_RATING_KEY),
                        loadMore = viewModel::loadEvaluation,
                    )
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

@Composable
fun MkpSellerEvaluationListScreen(
    viewModel: MkpSellerEvaluationListViewModel,
    globalReview: Float?,
    loadMore: (() -> Unit),
) {
    val state = viewModel.state.observeAsState()
    when (val value = state.value) {
        MkpSellerEvaluationListState.EmptyState -> {
            EmptyState(titleRes = R.string.error_unexpected)
        }
        is MkpSellerEvaluationListState.Error -> {
            ErrorState(onClickPrimaryAction = { loadMore() }, throwable = value.throwable)
        }
        MkpSellerEvaluationListState.Init -> {
            ItmLoaderLarge()
        }
        null -> {
        }
        else -> {
            MkpSellerReviewsList(
                isLoading = value is MkpSellerEvaluationListState.Loading,
                reviews = value.evaluations,
                globalReview = globalReview,
                loadMore = loadMore,
            )
        }
    }
}

@Composable
fun MkpSellerReviewsList(
    reviews: List<MkpSellerEvaluation>,
    isLoading: Boolean,
    globalReview: Float?,
    loadMore: (() -> Unit),
) {
    val listState = rememberLazyListState()
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        state = listState,
    ) {
        if (globalReview != null) {
            item {
                ItmRatingGlobal(
                    rating = globalReview,
                    "($globalReview/5)",
                    Modifier.padding(16.dp),
                )
            }
            item {
                Divider()
            }
        }
        itemsIndexed(reviews) { index, item ->
            MkpSellerReviewComposable(
                item,
                if (index == 0) Modifier.padding(top = 16.dp) else Modifier.padding(bottom = 8.dp),
            )
        }
        if (isLoading) {
            item {
                ItmLoaderSmall()
            }
        }
    }
    listState.OnBottomReached {
        loadMore()
    }
}

@Composable
fun MkpSellerReviewComposable(evaluation: MkpSellerEvaluation, modifier: Modifier) {
    ItmRatingPost(
        rating = evaluation.rating.toFloat(),
        postName = evaluation.name,
        postDate = evaluation.date?.let {
            stringResource(
                id = R.string.mkp_seller_date_posted,
                it,
            )
        },
        comment = evaluation.comment,
        modifier = modifier,
    )
}
