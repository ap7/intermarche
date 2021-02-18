package com.intermarche.moninter.ui.stickers

import android.app.Activity
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.StickersActivityBinding
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.preferences.NotificationsActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class StickersActivity: NavigableActivity(R.layout.stickers_activity, Type.ACCOUNT, false, false) {
    companion object {
        fun createIntent(source: Activity) = source.intentFor<StickersActivity>()

        private const val TAG_FRAGMENT_MANUAL = "TAG_FRAGMENT_MANUAL"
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
        binding.model = viewModel

        // onViewCreated
        binding.root.findViewById<Toolbar>(R.id.toolbar).apply {
            setSupportActionBar(this)
            setNavigationIcon(R.drawable.ic_arrow_back)
            setNavigationOnClickListener { viewModel.onClickBack() }
        }

        viewModel.actionFinish.observe(this, Observer { if (it) finish() })

        if (viewModel.isShowManualOnStart) {
            showManual()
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
            R.id.manual -> showManual()
            R.id.highlight -> {}
        }
        return true
    }




    //================================================
    // Internal
    //================================================

    private fun showManual() {
        StickersManualFragment().show(supportFragmentManager, TAG_FRAGMENT_MANUAL)
    }
}
