package com.intermarche.moninter.ui.store

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.support.v7.widget.Toolbar
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.data.store.Store.Address
import com.intermarche.moninter.data.store.StoreLight
import com.intermarche.moninter.rx.plusAssign
import com.intermarche.moninter.ui.store.StoreLayoutManager.onCtaClickListener
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import org.parceler.Parcels


class StoreDetailActivity : BaseActivity(R.layout.store_detail_activity) {

    companion object {
        private const val EXTRA_STORE = "EXTRA_STORE"

        fun start(source: Context, store: StoreLight) {
            val intent = source.intentFor<StoreDetailActivity>().apply {
                Parcels.wrap(store)
                putExtra(StoreDetailActivity.EXTRA_STORE, Parcels.wrap(store))
            }
            source.startActivity(intent)
        }
    }

    private val compositeDisposable = CompositeDisposable()

    private lateinit var storeMapManager: StoreMapManager
    private lateinit var storeLayoutManager: StoreLayoutManager

    private lateinit var store: StoreLight

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val toolbar = findViewById(R.id.toolbar) as Toolbar
        setSupportActionBar(toolbar)
        if (intent.hasExtra(EXTRA_STORE)) store = Parcels.unwrap(intent.getParcelableExtra(EXTRA_STORE))

        val mapFragment = supportFragmentManager.findFragmentById(R.id.store_map) as TouchableMapFragment
        storeMapManager = StoreMapManager(mapFragment).apply {
            onMapReady = { map ->
                map.apply {
                    uiSettings.apply {
                        isZoomControlsEnabled = false
                        isMyLocationButtonEnabled = false
                        setAllGesturesEnabled(false)
                    }
                }
            }
        }
        storeLayoutManager = StoreLayoutManager(findViewById(android.R.id.content))
        storeLayoutManager.apply {
        onCtaClickClickListener = object : onCtaClickListener {
            override fun onCallClick(tel: String) {
                val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", tel, null))
                startActivity(intent)
            }

            override fun onStoreChosen(store: StoreLight) {
                //TODO implement
            }

            override fun onItineraryClick(address: Address) {
                //TODO implement
            }

        }
        }
        storeLayoutManager.bind(store)
    }

    override fun onResume() {
        super.onResume()
        compositeDisposable += storeMapManager.map.toMaybe()
                .subscribe {
                    store.let {
                        storeMapManager.showMap(it.address.latLon)
                        storeMapManager.addMarker(it.address.latLon)
                    }
                }
    }

    override fun onPause() {
        super.onPause()
        compositeDisposable.clear()
        storeMapManager.clearMap()
    }
}