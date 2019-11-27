package com.intermarche.moninter.ui.home.v2

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.ItemTouchHelper.DOWN
import androidx.recyclerview.widget.ItemTouchHelper.UP
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ActivityHomeCustomisationBinding
import com.intermarche.moninter.domain.home.KeyHomeItems.COMMANDES
import com.intermarche.moninter.domain.home.KeyHomeItems.GALLERIES
import com.intermarche.moninter.domain.home.KeyHomeItems.SHOPANIMATION
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.home.HomeViewModel
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModelAdapter
import com.intermarche.moninter.utils.activityContext
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.isNullOrEmpty
import io.reactivex.disposables.CompositeDisposable
import kotlinx.android.synthetic.main.activity_home_customisation.*
import timber.log.Timber
import javax.inject.Inject

class HomeCustomisationActivity : BaseActivity(layoutId = R.layout.activity_home_customisation), HomeCustomisationListener {


    @Inject lateinit var homeCustomisationViewModelFactory: HomeCustomisationViewModelFactory
    @Inject lateinit var homeView: HomeViewModel

    lateinit var viewModel: HomeCustomisationViewModel
    private val disposables = CompositeDisposable()
    private val binding by bind<ActivityHomeCustomisationBinding>(R.id.root)
    private val itemTouchHelper by lazy {
        val simpleCallback = object : ItemTouchHelper.SimpleCallback(UP or DOWN, 0) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: ViewHolder, target: ViewHolder): Boolean {
                val adapter = recyclerView.adapter as AutobindedViewModelAdapter
                val from = viewHolder.adapterPosition
                val to = target.adapterPosition
                viewModel.swipeItem(from, to)
                adapter.notifyItemMoved(from, to)
                return true

            }

            override fun onSwiped(viewHolder: ViewHolder, direction: Int) {
            }

        }
        ItemTouchHelper(simpleCallback)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        viewModel = getViewModel { homeCustomisationViewModelFactory.supply() }
        binding.model = viewModel
        viewModel.setHomeCustomisationItems(this)
        itemTouchHelper.attachToRecyclerView(recyclerView)
        recyclerView.addItemDecoration(DividerItemDecoration(activityContext, DividerItemDecoration.HORIZONTAL))
        initToolbar()
        showTitle(false)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.customisation_home_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onBackPressed() {
        viewModel.onCancelClicked()
        super.onBackPressed()

    }

    override fun onOptionsItemSelected(item: MenuItem?): Boolean {
        when (item?.itemId) {
            R.id.custom_home_leave -> onBackPressed()
            R.id.custom_home_save -> {
                viewModel.onSaveParamsClicked()
                finish()
            }
        }
        return super.onOptionsItemSelected(item)
    }


    override fun onAllItemsLoaded() {
        disposables += homeView.observePendingOrders()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               viewModel.updateIsDisabledNowItem(!it.isPresent, COMMANDES)

                           }, {
                               viewModel.updateIsDisabledNowItem(true, COMMANDES)
                               Timber.e(it.toString())

                           })
        disposables += homeView.observeHomeShopAnimations()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               viewModel.updateIsDisabledNowItem(it.isNullOrEmpty(), SHOPANIMATION)

                           },
                           {
                               viewModel.updateIsDisabledNowItem(true, SHOPANIMATION)

                               Timber.e(it.toString())

                           })
        homeView.homeGalleries.loadGalleries({
                                                 viewModel.updateIsDisabledNowItem(it.homeGallery == null, GALLERIES)

                                             }, {
                                                 viewModel.updateIsDisabledNowItem(true, GALLERIES)

                                             }, isForCheck = true)
    }
}
