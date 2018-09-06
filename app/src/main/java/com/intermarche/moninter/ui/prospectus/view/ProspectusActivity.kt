package com.intermarche.moninter.ui.prospectus.view

import android.app.Activity
import android.content.Intent
import android.databinding.DataBindingUtil
import android.os.Bundle
import android.support.v7.widget.GridLayoutManager
import android.support.v7.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.color
import com.intermarche.moninter.R.dimen
import com.intermarche.moninter.databinding.ProspectusActivityBinding
import com.intermarche.moninter.databinding.ProspectusHeaderBinding
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.home.view.OnClickListener
import com.intermarche.moninter.ui.home.view.ProspectusOverlayView
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import com.stfalcon.frescoimageviewer.ImageViewer
import com.stfalcon.frescoimageviewer.ImageViewer.Builder
import kotlinx.android.synthetic.main.prospectus_activity.*
import kotlinx.android.synthetic.main.prospectus_header.*

class ProspectusActivity : BaseActivity(R.layout.prospectus_activity) {

    //================================================
    // Fields
    //================================================

    private lateinit var prospectus: Prospectus

    lateinit var viewModel: ProspectusViewModel
    private lateinit var singlePageProspectusViewer: ImageViewer

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prospectus = intent.extras[PROSPECTUS_EXTRA] as Prospectus
        val prospectusName = intent.extras[PROSPECTUS_NAME_EXTRA] as String

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = prospectusName

        }
        viewModel = ProspectusViewModel(context = this,
                                        title = prospectusName,
                                        prospectus = prospectus,
                                        onItemClick =  { prospectusPage -> showProspectusViewer(prospectusPage.position) },
                                        onSinglePageChoosen = { position -> showProspectusViewer(position) })
        val binding = DataBindingUtil.bind<ProspectusActivityBinding>(prospectus_activity)
        binding.model = viewModel
        val headerBinding = DataBindingUtil.bind<ProspectusHeaderBinding>(prospectus_header)
        headerBinding.model = viewModel

        initProspectusGridView()

        showProspectusViewer()
    }


    //================================================
    // Private methods
    //================================================

    private fun showProspectusViewer(startPosition: Int = 0) {
        val overlay = ProspectusOverlayView(this)
        singlePageProspectusViewer = getSinglePageProspectusViewer(startPosition, overlay)

        overlay.onClickListener = object : OnClickListener {

            override fun onClose() {
                finish()
            }

            override fun onGridChoosen() {
                showProspectusGrid(viewModel.firstPageShown)
            }
        }

        singlePageProspectusViewer.show()
        prospectus_list.go()
    }

    private fun initProspectusGridView() {
        prospectus_list.addOnScrollListener(object: RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView?, dx: Int, dy: Int) {
                (prospectus_list.layoutManager as GridLayoutManager).let {
                    viewModel.updatePagePosition(it.findFirstVisibleItemPosition(),
                                                 it.findLastVisibleItemPosition())
                }
            }
        })
    }

    private fun showProspectusGrid(position: Int = 0) {
        singlePageProspectusViewer.onDismiss()
        prospectus_list.show()
        prospectus_list.scrollToPosition(position)
        viewModel.onGridPageChoosen()
    }

    private fun getSinglePageProspectusViewer(startPosition: Int, overlay: ProspectusOverlayView): ImageViewer {
        return Builder(this, viewModel.pagesUrl)
                .setStartPosition(startPosition)
                .setBackgroundColor(getColorCompat(color.transparent))
                .setContainerPadding(this, dimen.zero, dimen.value_112dp, dimen.zero, dimen.zero)
                .allowSwipeToDismiss(false)
                .hideStatusBar(false)
                .setOverlayView(overlay)
                .setImageChangeListener { position ->
                    viewModel.updatePagePosition(position)
                    overlay.updatePosition(viewModel.pagePositionDisplay.get())
                }
                .build()
    }


    //================================================
    // Companion Object
    //================================================

    companion object {
        fun createIntent(source: Activity, title: String, prospectus: Prospectus): Intent {
            return source.intentFor<ProspectusActivity>().apply {
                putExtra(PROSPECTUS_NAME_EXTRA, title)
                putExtra(PROSPECTUS_EXTRA, prospectus)
            }
        }

    }
}

private const val PROSPECTUS_NAME_EXTRA = "PROSPECTUS_NAME"
private const val PROSPECTUS_EXTRA = "PROSPECTUS"
