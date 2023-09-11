package com.intermarche.moninter.ui.stickers

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ImageSpan
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.widget.Toolbar
import androidx.core.view.isVisible
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SnapHelper
import com.getkeepsafe.taptargetview.TapTargetView
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.StickersActivityBinding
import com.intermarche.moninter.system.event.EmptyEventObserver
import com.intermarche.moninter.system.event.EventObserver
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.stickers.ShareStickersActivity.Companion.ARG_RESULT_MESSAGE
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModelAdapter
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class StickersActivity : BaseActivity(
    R.layout.stickers_activity,
) {
    companion object {
        fun createIntent(
            source: Activity,
            filterOperationCode: String? = null,
        ) = source.intentFor<StickersActivity>()
            .apply {
                putExtra(PARAM_FILTER_OPERATION_CODE, filterOperationCode)
            }

        private const val TAG_FRAGMENT_MANUAL = "TAG_FRAGMENT_MANUAL"
        private const val REQUEST_CODE_SHARE_STICKERS = 1000

        private const val PARAM_FILTER_OPERATION_CODE = "operation_code"
    }

    private lateinit var binding: StickersActivityBinding

    @Inject
    lateinit var viewModelFactory: StickersViewModelFactoryBuilder
    private val viewModel by viewModels<StickersViewModel> {
        viewModelFactory.build(intent.getStringExtra(PARAM_FILTER_OPERATION_CODE))
    }

    // ================================================
    // Lifecycle
    // ================================================
    override fun onCreate(savedInstanceState: Bundle?) {
        // Set nav bar type before super.onCreate, which will actually select the right tab.
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        binding = StickersActivityBinding.bind(findViewById(R.id.root))
        binding.lifecycleOwner = this
        binding.model = viewModel

        // onViewCreated
        binding.root.findViewById<Toolbar>(R.id.toolbar).apply {
            setSupportActionBar(this)
            setNavigationIcon(R.drawable.ic_arrow_back)
            setNavigationOnClickListener { viewModel.onClickBack() }
        }

        viewModel.toast.observe(
            this,
            EventObserver {
                displaySnackbar(it)
            },
        )
        viewModel.actionFinish.observe(this, Observer { if (it) onBackPressed() })
        viewModel.actionOpenUrl.observe(this, EventObserver { openCustomTab(it) })
        viewModel.actionGoToShop.observe(
            this,
            EventObserver {
                goTo(ShopActivity.createIntent(this, it))
            },
        )
        viewModel.actionGoToShare.observe(
            this,
            EventObserver {
                goTo(ShareStickersActivity.createIntent(this, it), REQUEST_CODE_SHARE_STICKERS)
            },
        )

        if (viewModel.isShowManualOnStart) {
            showManual()
            tagManager.tagEvent(
                getString(R.string.interaction_stickers_open_manual_at_first_launch),
            )
        }

        val adapter = AutobindedViewModelAdapter(this)
        binding.carousel.adapter = adapter
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.carousel.layoutManager = layoutManager
        binding.carousel.setHasFixedSize(true)
        val snapHelper: SnapHelper = LinearSnapHelper()
        snapHelper.attachToRecyclerView(binding.carousel)

        // Manage page indicator selection.
        binding.carousel.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                var itemPosition = layoutManager.findFirstCompletelyVisibleItemPosition()
                if (itemPosition == RecyclerView.NO_POSITION) {
                    itemPosition = layoutManager.findFirstVisibleItemPosition()
                }
                binding.pageIndicator.selectTab(binding.pageIndicator.getTabAt(itemPosition))
            }
        })

        viewModel.stickers.observe(
            this,
            Observer {
                setupPageIndicator(it.size)
                adapter.replaceData(it, false)

                // Highlight are shown on stickers item.
                viewModel.actionShowOnboarding.removeObservers(this)
                if (it.firstOrNull() is StickersItemViewModel) {
                    viewModel.actionShowOnboarding.observe(
                        this,
                        EmptyEventObserver { showOnboarding() },
                    )
                }
            },
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_CODE_SHARE_STICKERS -> {
                data?.getStringExtra(ARG_RESULT_MESSAGE)?.let { message ->
                    when (resultCode) {
                        RESULT_OK,
                        RESULT_CANCELED,
                        -> {
                            viewModel.refreshBalances()
                            displaySnackbar(messageString = message)
                        }
                        else -> {
                        }
                    }
                }
            }
        }
    }

    override fun onBackPressed() {
        if (isTaskRoot) {
            goTo(AccountAdvantagesActivity.createIntent(this))
            super.onBackPressed()
        } else if (viewModel.isShowManualOnStart) {
            finish()
        } else {
            super.onBackPressed()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.stickers_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> onBackPressed()
            R.id.manual -> {
                tagManager.tagEvent(
                    getString(R.string.interaction_stickers_open_manual),
                    getString(R.string.event_label_access),
                )
                showManual()
            }
            R.id.highlight -> showOnboarding()
        }
        return true
    }

    // ================================================
    // Internal
    // ================================================

    private fun showManual() {
        tagManager.tagEvent(
            getString(R.string.interaction_stickers_show_manual),
        )
        StickersManualFragment().show(supportFragmentManager, TAG_FRAGMENT_MANUAL)
    }

    private fun showOnboarding() {
        tagManager.tagEvent(
            getString(R.string.interaction_stickers_show_onboarding),
        )
        showOnboardingCountDown()
    }

    private fun showOnboardingCountDown() {
        val appendDrawable = { builder: SpannableStringBuilder, drawableRes: Int ->
            val startLine = builder.length
            builder.append("   ")
            getDrawable(drawableRes)?.let { drawable ->
                drawable.setBounds(0, 0, convertDpToPixel(16), convertDpToPixel(16))
                builder.setSpan(
                    ImageSpan(drawable),
                    startLine,
                    startLine + 1,
                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE,
                )
            }
        }

        val builder = SpannableStringBuilder()
        appendDrawable(builder, R.drawable.ic_time_remaining_ok)
        builder.append(getString(R.string.stickers_highlight_countdown_green))
        builder.append("\n\n")

        appendDrawable(builder, R.drawable.ic_time_remaining_warning)
        builder.append(getString(R.string.stickers_highlight_countdown_orange))
        builder.append("\n\n")

        appendDrawable(builder, R.drawable.ic_time_remaining_error)
        builder.append(getString(R.string.stickers_highlight_countdown_red))

        binding.carousel.findViewHolderForAdapterPosition(getVisibleItemPosition())
            ?.itemView?.findViewById<TextView>(R.id.remaining_value)
            ?.let { viewbounds ->
                highlightUtils.showHighlightView(
                    this,
                    viewbounds,
                    getString(R.string.stickers_highlight_countdown_title),
                    builder,
                    { view: TapTargetView?, userInitiated: Boolean ->
                        showOnboardingCounter()
                    },
                )
            }
    }

    private fun getVisibleItemPosition(): Int {
        val layoutManager = (binding.carousel.layoutManager as? LinearLayoutManager)
        return layoutManager?.let {
            var itemPosition = layoutManager.findFirstCompletelyVisibleItemPosition()
            if (itemPosition == RecyclerView.NO_POSITION) {
                itemPosition = layoutManager.findFirstVisibleItemPosition()
            }
            itemPosition
        } ?: 0
    }

    private fun showOnboardingCounter() {
        binding.carousel.findViewHolderForAdapterPosition(
            getVisibleItemPosition(),
        )?.itemView?.findViewById<TextView>(
            R.id.counter_value,
        )?.let { view ->
            if (view.isVisible) {
                highlightUtils.showHighlightView(this, view, null, viewModel.highlightBalanceDesc)
            }
        }
        viewModel.hasSeenOnboarding()
    }

    private fun setupPageIndicator(itemsCount: Int) {
        binding.pageIndicator.removeAllTabs()
        if (itemsCount > 1) {
            for (i in itemsCount downTo 1) {
                binding.pageIndicator.addTab(binding.pageIndicator.newTab())
            }
        }
        // Disable click on page indicators
        binding.pageIndicator.touchables.forEach { it.isClickable = false }
    }
}
