package com.intermarche.moninter.ui.stickers

import android.app.Activity
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SnapHelper
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.StickersActivityBinding
import com.intermarche.moninter.system.event.EventObserver
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.stickers.ShareStickersActivity.Companion.ARG_RESULT_MESSAGE
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModelAdapter
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.toast
import javax.inject.Inject

class StickersActivity: NavigableActivity(R.layout.stickers_activity, Type.ACCOUNT, false, false) {
    companion object {
        fun createIntent(source: Activity) = source.intentFor<StickersActivity>()

        private const val TAG_FRAGMENT_MANUAL = "TAG_FRAGMENT_MANUAL"
        private const val REQUEST_CODE_SHARE_STICKERS = 1000
    }


    private lateinit var binding: StickersActivityBinding
    @Inject lateinit var viewModelFactory: StickersViewModelFactory
    private val viewModel by viewModels<StickersViewModel> { viewModelFactory }

    //================================================
    // Lifecycle
    //================================================
    override fun onCreate(savedInstanceState: Bundle?) {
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

        viewModel.toast.observe(this, EventObserver {
            Toast.makeText(this, it, Toast.LENGTH_LONG).show()
        })
        viewModel.actionFinish.observe(this, Observer { if (it) finish() })
        viewModel.actionOpenUrl.observe(this, EventObserver { openCustomTab(it) })
        viewModel.actionGoToShop.observe(this, EventObserver {
            goTo(ShopActivity.createIntent(this, it))
        })
        viewModel.actionGoToShare.observe(this, EventObserver {
            goTo(ShareStickersActivity.createIntent(this, it), REQUEST_CODE_SHARE_STICKERS)
        })

        if (viewModel.isShowManualOnStart) {
            showManual()
        }

        val adapter = AutobindedViewModelAdapter(this)
        binding.carousel.adapter = adapter
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.carousel.layoutManager = layoutManager
        binding.carousel.setHasFixedSize(true)
        val snapHelper: SnapHelper = LinearSnapHelper()
        snapHelper.attachToRecyclerView(binding.carousel)

        // Manage page indicator selection.
        binding.carousel.addOnScrollListener(object: RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                var itemPosition = layoutManager.findFirstCompletelyVisibleItemPosition()
                if (itemPosition == RecyclerView.NO_POSITION) {
                    itemPosition = layoutManager.findFirstVisibleItemPosition()
                }
                binding.pageIndicator.selectTab(binding.pageIndicator.getTabAt(itemPosition))
            }
        })

        viewModel.stickers.observe(this, Observer {
            setupPageIndicator(it.size)
            adapter.replaceData(it, false)
        })
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when(requestCode) {
            REQUEST_CODE_SHARE_STICKERS -> {
                data?.getStringExtra(ARG_RESULT_MESSAGE)?.let { message ->
                    when (resultCode) {
                        RESULT_OK,
                        RESULT_CANCELED -> {
                            viewModel.refreshBalances()
                            toast(message)
                        }
                    }
                }
            }
        }
    }

    override fun onBackPressed() {
        if (viewModel.isShowManualOnStart) {
            finish()
        } else {
            super.onBackPressed()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.stickers_menu, menu)
        return super.onCreateOptionsMenu(menu)

    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId) {
            R.id.manual -> {
                tagManager.tagEvent(this,
                                    getString(R.string.interaction_stickers_open_manual),
                                    getString(R.string.event_label_access))
                showManual()
            }
            R.id.highlight -> {}
        }
        return true
    }


    //================================================
    // Internal
    //================================================

    private fun showManual() {
        tagManager.tagEvent(this,
                            getString(R.string.interaction_stickers_show_manual),
                            getString(R.string.event_label_stickers_manual))
        StickersManualFragment().show(supportFragmentManager, TAG_FRAGMENT_MANUAL)
    }

    private fun showOnboarding() {
        tagManager.tagEvent(this,
                            getString(R.string.interaction_stickers_show_onboarding),
                            getString(R.string.event_label_stickers_onboarding))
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
