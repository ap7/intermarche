package com.intermarche.moninter.ui.prospectus.view

import android.app.Activity
import android.content.Intent
import android.databinding.DataBindingUtil
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ProspectusActivityBinding
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel.Listener
import com.intermarche.moninter.ui.prospectus.ProspectusViewModelFactory
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.unsafeLazy
import kotlinx.android.synthetic.main.prospectus_activity.*
import javax.inject.Inject

class ProspectusActivity : BaseActivity(R.layout.prospectus_activity), Listener {


    //================================================
    // Fields
    //================================================
    @Inject lateinit var viewModelFactory: ProspectusViewModelFactory
    private lateinit var viewModel: ProspectusViewModel


    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val prospectusId = intent.getIntExtra(PROSPECTUS_ID_EXTRA, -1)
        val prospectusName = intent.getStringExtra(PROSPECTUS_NAME_EXTRA)

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = prospectusName

        }
        viewModel = getViewModel { viewModelFactory.supply(prospectusName, prospectusId) }


        val binding = DataBindingUtil.bind<ProspectusActivityBinding>(prospectus_activity)
        binding.model = viewModel

        if (savedInstanceState == null) {
            onSinglePageChosen()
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

    //================================================
    // Listener
    //================================================

    override fun onSinglePageChosen() {
        supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_placeholder, prospectusPagesFragment, TAG_PROSPECTUS_PAGES)
                .commit()
    }

    override fun onGridPageChosen() {
        supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_placeholder, prospectusGridFragment, TAG_PROSPECTUS_GRID)
                .commit()
    }

    //================================================
    // Companion Object
    //================================================

    companion object {

        fun createIntent(source: Activity, title: String, id: Int): Intent {
            return source.intentFor<ProspectusActivity>().apply {
                putExtra(PROSPECTUS_NAME_EXTRA, title)
                putExtra(PROSPECTUS_ID_EXTRA, id)
            }
        }

        private const val TAG_PROSPECTUS_GRID = "TAG_PROSPECTUS_GRID"
        private const val TAG_PROSPECTUS_PAGES = "TAG_PROSPECTUS_PAGES"

    }

    private val prospectusPagesFragment by unsafeLazy {
        supportFragmentManager.findFragmentByTag(TAG_PROSPECTUS_PAGES)
                ?: ProspectusPagesFragment.newInstance(intent.getStringExtra(PROSPECTUS_NAME_EXTRA), intent.getIntExtra(PROSPECTUS_ID_EXTRA, -1))
    }

    private val prospectusGridFragment by unsafeLazy {
        supportFragmentManager.findFragmentByTag(TAG_PROSPECTUS_GRID)
                ?: ProspectusGridFragment.newInstance(intent.getStringExtra(PROSPECTUS_NAME_EXTRA), intent.getIntExtra(PROSPECTUS_ID_EXTRA, -1))
    }
}

private const val PROSPECTUS_NAME_EXTRA = "PROSPECTUS_NAME"
private const val PROSPECTUS_ID_EXTRA = "PROSPECTUS_ID"
