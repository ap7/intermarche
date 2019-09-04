package com.intermarche.moninter.ui.prospectus.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.drawerlayout.widget.DrawerLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.R.anim
import com.intermarche.moninter.R.id
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.ProspectusActivityBinding
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel.Listener
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel.Mode
import com.intermarche.moninter.ui.prospectus.ProspectusViewModelFactory
import com.intermarche.moninter.ui.prospectus.view.ProspectusSubFiltersFragment.FilterKind
import com.intermarche.moninter.ui.prospectus.view.ProspectusSubFiltersFragment.FilterKind.BRANDS
import com.intermarche.moninter.ui.prospectus.view.ProspectusSubFiltersFragment.FilterKind.UNIVERSES
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.unsafeLazy
import kotlinx.android.synthetic.main.prospectus_activity.prospectus_drawer_filter_layout
import javax.inject.Inject

class ProspectusActivity : BaseActivity(R.layout.prospectus_activity), Listener {


    //================================================
    // Fields
    //================================================
    @Inject lateinit var viewModelFactory: ProspectusViewModelFactory
    private lateinit var viewModel: ProspectusViewModel
    private val bindings by bind<ProspectusActivityBinding>(R.id.prospectus_activity)
    @Inject lateinit var tagManager: TagManager
    private lateinit var homeProspectus: HomeProspectus

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val prospectusId = intent.getIntExtra(PROSPECTUS_ID_EXTRA, -1)
        val prospectusName = intent.getStringExtra(PROSPECTUS_NAME_EXTRA)
        homeProspectus = intent.getParcelableExtra(HOME_PROSPECTUS_EXTRA)

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = prospectusName

        }
        viewModel = getViewModel { viewModelFactory.supply(prospectusName, prospectusId) }

        bindings.model = viewModel

        if (savedInstanceState == null) {
            onSinglePageChosen()
            inflateFiltersFragment()
        }

    }

    override fun onResume() {
        super.onResume()
        viewModel.listener = this
    }

    override fun onPause() {
        super.onPause()
        viewModel.listener = null
    }

    override fun onStop() {
        super.onStop()
        tagManager.sendProspectusLeft()
    }

    /* *********************************************
     * Filters
     * *********************************************/
    private fun inflateFiltersFragment() {
        supportFragmentManager.beginTransaction()
                .replace(R.id.filters_placeholder, filtersFragment, TAG_PROSPECTUS_FILTERS)
                .commit()
    }

    //================================================
    // Listener
    //================================================

    override fun onSinglePageChanged() {
        tagManager.sendProspectusPageSwiped()
    }

    override fun onSinglePageChosen() {
        if (supportFragmentManager.findFragmentByTag(TAG_PROSPECTUS_PAGES) == null) {
            prospectus_drawer_filter_layout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
            supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_placeholder, prospectusPagesFragment, TAG_PROSPECTUS_PAGES)
                    .commit()
            tagManager.chooseProspectusDisplayType(homeProspectus, Mode.SINGLE.name)
        }
    }

    override fun onGridPageChosen() {
        if (supportFragmentManager.findFragmentByTag(TAG_PROSPECTUS_GRID) == null) {
            prospectus_drawer_filter_layout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
            supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_placeholder, prospectusGridFragment, TAG_PROSPECTUS_GRID)
                    .commit()
            tagManager.chooseProspectusDisplayType(homeProspectus, Mode.GRID.name)
        }
    }

    override fun onSortedListChosen() {
        if (supportFragmentManager.findFragmentByTag(TAG_PROSPECTUS_LIST) == null) {
            prospectus_drawer_filter_layout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED)
            supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_placeholder, prospectusListFragment, TAG_PROSPECTUS_LIST)
                    .commit()
        }
    }

    override fun onShowBrandFilters() {
        onShowSubFilters(BRANDS)
    }

    override fun onShowUniverseFilters() {
        onShowSubFilters(UNIVERSES)
    }

    private fun onShowSubFilters(filterKind: FilterKind) {
        supportFragmentManager.beginTransaction()
                .setCustomAnimations(anim.slide_in_left, anim.slide_out_left, anim.slide_in_right, anim.slide_out_right)
                .replace(id.filters_placeholder, ProspectusSubFiltersFragment.newInstance(prospectusName, prospectusId, filterKind))
                .addToBackStack(null)
                .commit()
    }

    override fun onFiltersBack(): Boolean {
        if (supportFragmentManager.backStackEntryCount >= 1) {
            supportFragmentManager.popBackStack()
            return true
        }
        return false
    }

    override fun onBackPressed() {
        if (onFiltersBack()) {
            return
        }
        if (viewModel.isFiltersOpened.get()) {
            viewModel.isFiltersOpened.set(false)
            return
        }
        super.onBackPressed()
    }

    //================================================
    // Companion Object
    //================================================

    companion object {

        fun createIntent(source: Activity, title: String, id: Int, homeProspectus: HomeProspectus): Intent {
            return source.intentFor<ProspectusActivity>().apply {
                putExtra(PROSPECTUS_NAME_EXTRA, title)
                putExtra(PROSPECTUS_ID_EXTRA, id)
                putExtra(HOME_PROSPECTUS_EXTRA, homeProspectus)
            }
        }

        private const val TAG_PROSPECTUS_GRID = "TAG_PROSPECTUS_GRID"
        private const val TAG_PROSPECTUS_PAGES = "TAG_PROSPECTUS_PAGES"
        private const val TAG_PROSPECTUS_LIST = "TAG_PROSPECTUS_LIST"
        private const val TAG_PROSPECTUS_FILTERS = "TAG_PROSPECTUS_FILTERS"
    }

    private val prospectusPagesFragment by unsafeLazy {
        supportFragmentManager.findFragmentByTag(TAG_PROSPECTUS_PAGES)
                ?: ProspectusPagesFragment.newInstance(prospectusName, prospectusId)
    }

    private val prospectusGridFragment by unsafeLazy {
        supportFragmentManager.findFragmentByTag(TAG_PROSPECTUS_GRID)
                ?: ProspectusGridFragment.newInstance(prospectusName, prospectusId)
    }

    private val prospectusListFragment by unsafeLazy {
        supportFragmentManager.findFragmentByTag(TAG_PROSPECTUS_LIST)
                ?: ProspectusSortedListFragment.newInstance(prospectusName, prospectusId)
    }

    private val filtersFragment by unsafeLazy {
        supportFragmentManager.findFragmentByTag(TAG_PROSPECTUS_FILTERS)
                ?: ProspectusFiltersFragment.newInstance(prospectusName, prospectusId)
    }

    private val prospectusId by lazy { intent.getIntExtra(PROSPECTUS_ID_EXTRA, -1) }

    private val prospectusName by lazy { intent.getStringExtra(PROSPECTUS_NAME_EXTRA) }
}

private const val PROSPECTUS_NAME_EXTRA = "PROSPECTUS_NAME"
private const val PROSPECTUS_ID_EXTRA = "PROSPECTUS_ID"
private const val HOME_PROSPECTUS_EXTRA = "HOME_PROSPECTUS_EXTRA"
