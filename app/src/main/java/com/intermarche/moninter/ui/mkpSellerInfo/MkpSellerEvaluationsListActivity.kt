package com.intermarche.moninter.ui.mkpSellerInfo

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.Divider
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.mkpSellerInfo.MkpSellerEvaluation
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState
import com.intermarche.moninter.ui.designsystem.organisms.Loader
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject
import kotlinx.coroutines.InternalCoroutinesApi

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
                        .fillMaxSize()
                ) {
                    MkpSellerEvaluationListScreen(
                        viewModel = viewModel,
                        globalReview = intent.extras?.getFloat(SELLER_RATING_KEY),
                        loadMore = viewModel::loadEvaluation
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
    loadMore: (() -> Unit)
) {
    val state = viewModel.state.observeAsState()
    when (val value = state.value) {
        MkpSellerEvaluationListState.EmptyState -> {
            EmptyState()
        }
        is MkpSellerEvaluationListState.Error -> {
            ErrorState(onClickPrimaryAction = { loadMore() }, throwable = value.throwable)
        }
        MkpSellerEvaluationListState.Init -> {
            Loader()
        }
        null -> {
        }
        else -> {
            MkpSellerReviewsList(
                isLoading = value is MkpSellerEvaluationListState.Loading,
                reviews = value.evaluations,
                globalReview = globalReview,
                loadMore = loadMore
            )
        }
    }
}

@Composable
fun MkpSellerReviewsList(
    reviews: List<MkpSellerEvaluation>,
    isLoading: Boolean,
    globalReview: Float?,
    loadMore: (() -> Unit)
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 16.dp)
                ) {
                    RatingBarComposable(rating = globalReview, color = R.color.yellow900)
                    TextContentLR(
                        label = "($globalReview/5)",
                    )
                }
            }
            item {
                Divider()
            }
        }
        itemsIndexed(reviews) { index, item ->
            MkpSellerReviewComposable(
                item,
                if (index == 0) Modifier.padding(top = 16.dp) else Modifier
            )
        }
        if (isLoading) {
            item {
                Loader()
            }
        }
    }
    listState.OnBottomReached {
        loadMore()
    }
}

@Composable
fun MkpSellerReviewComposable(evaluation: MkpSellerEvaluation, modifier: Modifier) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .then(modifier)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RatingBarComposable(evaluation.rating.toFloat(), color = R.color.yellow900)
            TextContentMB(
                label = evaluation.name,
                color = Color.Black
            )
        }
        evaluation.date?.let {
            TextContentMR(
                label = stringResource(id = R.string.mkp_seller_date_posted, it),
                color = ItmColors.shadeBlack62,
            )
        }
        evaluation.comment?.let {
            Spacer(modifier = Modifier.height(8.dp))
            TextContentMR(
                label = it,
                color = ItmColors.grey900,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(InternalCoroutinesApi::class)
@Composable
fun LazyListState.OnBottomReached(
    loadMore: () -> Unit
) {
    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()
                ?: return@derivedStateOf true

            lastVisibleItem.index == layoutInfo.totalItemsCount - 1
        }
    }

    // Convert the state into a cold flow and collect
    LaunchedEffect(shouldLoadMore) {
        snapshotFlow { shouldLoadMore.value }
            .collect {
                // if should load more, then invoke loadMore
                if (it) loadMore()
            }
    }
}
