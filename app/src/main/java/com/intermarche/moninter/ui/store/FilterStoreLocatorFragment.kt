package com.intermarche.moninter.ui.store

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.DELIVERY
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.DRIVE
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.DRIVE24
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.FUEL
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.PICKUP
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector


class FilterStoreLocatorFragment : Fragment(), OnClickListener {

    companion object {

        fun newInstance() = FilterStoreLocatorFragment()
    }

    /* *********************************************
     * Fields
     * *********************************************/

    private val driveFilterItem by bindView<ConstraintLayout>(R.id.store_locator_filter_drive)
    private val drivePietonFilterItem by bindView<ConstraintLayout>(R.id.store_locator_filter_drive_pedestrian)
    private val drive24FilterItem by bindView<ConstraintLayout>(R.id.store_locator_filter_drive_24)
    private val delivreyFilterItem by bindView<ConstraintLayout>(R.id.store_locator_filter_delivery)
    private val fuelFilterItem by bindView<ConstraintLayout>(R.id.store_locator_filter_fuel)
    private val headerFilterItem by bindView<ConstraintLayout>(R.id.store_locator_header_top)

    private val btnShowPDVList by bindView<Button>(R.id.btnShowPDVList)


    private lateinit var txtDrive: TextView
    private lateinit var checkBoxDrive: ImageView
    private lateinit var icnFilterDrive: ImageView

    private lateinit var txtDrivePieton: TextView
    private lateinit var checkBoxDrivePieton: ImageView
    private lateinit var icnFilterDrivePieton: ImageView

    private lateinit var txtdrive24: TextView
    private lateinit var checkBoxdrive24: ImageView
    private lateinit var icnFilterDrive24: ImageView

    private lateinit var txtDelivrey: TextView
    private lateinit var checkBoxDelivrey: ImageView
    private lateinit var icnFilterDelivrey: ImageView

    private lateinit var txtFuel: TextView
    private lateinit var checkBoxFuel: ImageView
    private lateinit var icnFilterFuel: ImageView

    private lateinit var resetButton: TextView

    private val activeFilters = arrayListOf<StoreService>()
    private var invokeListener = true
    var onFilterChangedListener: ((List<StoreService>) -> Unit)? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        var view = inflater.inflate(R.layout.store_locator_filter_view, container, false)
        return view
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)

        injector.appComponent().inject(this)
    }

    override fun onDetach() {
        super.onDetach()
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        initViews()

        resetButton.setOnClickListener {
            resetFilters()
        }
    }

    //================================================
    // Private methods
    //================================================

    fun resetFilters() {
        driveFilterItem.isEnabled = true
        drivePietonFilterItem.isEnabled = true
        drive24FilterItem.isEnabled = true
        delivreyFilterItem.isEnabled = true
        fuelFilterItem.isEnabled = true

        activeFilters.apply {
            remove(DRIVE)
            checkBoxDrive.visibility = View.GONE
            remove(DRIVE24)
            checkBoxDrivePieton.visibility = View.GONE
            remove(PICKUP)
            checkBoxdrive24.visibility = View.GONE
            remove(DELIVERY)
            checkBoxDelivrey.visibility = View.GONE
            remove(FUEL)
            checkBoxFuel.visibility = View.GONE
        }

        onFilterChangedListener?.invoke(activeFilters)
        invokeListener = true
    }


    private fun initViews() {

        resetButton = headerFilterItem.findViewById(R.id.store_filter_reset)


        txtDrive = driveFilterItem.findViewById(R.id.store_locator_filter_name)
        checkBoxDrive = driveFilterItem.findViewById(R.id.checkboxFilter)
        icnFilterDrive = driveFilterItem.findViewById(R.id.icono_filter)

        txtDrivePieton = drivePietonFilterItem.findViewById(R.id.store_locator_filter_name)
        checkBoxDrivePieton = drivePietonFilterItem.findViewById(R.id.checkboxFilter)
        icnFilterDrivePieton = drivePietonFilterItem.findViewById(R.id.icono_filter)

        txtdrive24 = drive24FilterItem.findViewById(R.id.store_locator_filter_name)
        checkBoxdrive24 = drive24FilterItem.findViewById(R.id.checkboxFilter)
        icnFilterDrive24 = drive24FilterItem.findViewById(R.id.icono_filter)

        txtDelivrey = delivreyFilterItem.findViewById(R.id.store_locator_filter_name)
        checkBoxDelivrey = delivreyFilterItem.findViewById(R.id.checkboxFilter)
        icnFilterDelivrey = delivreyFilterItem.findViewById(R.id.icono_filter)

        txtFuel = fuelFilterItem.findViewById(R.id.store_locator_filter_name)
        checkBoxFuel = fuelFilterItem.findViewById(R.id.checkboxFilter)
        icnFilterFuel = fuelFilterItem.findViewById(R.id.icono_filter)

        txtDrive.text = resources.getString(R.string.store_locator_drive)
        icnFilterDrive.setImageResource(R.drawable.ic_drive_auto_store_selector_filter)

        txtDrivePieton.text = resources.getString(R.string.store_locator_pickup)
        icnFilterDrivePieton.setImageResource(R.drawable.ic_drive_pieton_store_selector_filter)

        txtdrive24.text = resources.getString(R.string.store_locator_drive_24)
        icnFilterDrive24.setImageResource(R.drawable.ic_livraison_store_selector_filter)

        txtDelivrey.text = resources.getString(R.string.store_locator_shipping)
        icnFilterDelivrey.setImageResource(R.drawable.ic_consigne_store_selector_filter)

        txtFuel.text = resources.getString(R.string.store_locator_fuel)
        icnFilterFuel.setImageResource(R.drawable.ic_essence_store_selector_filter)

        checkBoxDrive.visibility = View.GONE
        checkBoxDrivePieton.visibility = View.GONE
        checkBoxdrive24.visibility = View.GONE
        checkBoxDelivrey.visibility = View.GONE
        checkBoxFuel.visibility = View.GONE

        driveFilterItem.setOnClickListener(this)
        drivePietonFilterItem.setOnClickListener(this)
        drive24FilterItem.setOnClickListener(this)
        delivreyFilterItem.setOnClickListener(this)
        fuelFilterItem.setOnClickListener(this)
        btnShowPDVList.setOnClickListener(this)

    }

    override fun onClick(view: View?) {
        when (view) {
            driveFilterItem -> activeFilters.apply {
                if (checkBoxDrive.visibility == View.VISIBLE) {
                    remove(DRIVE)
                    checkBoxDrive.visibility = View.GONE
                } else {
                    add(DRIVE)
                    checkBoxDrive.visibility = View.VISIBLE
                }
                if (invokeListener) onFilterChangedListener?.invoke(activeFilters)
            }
            drivePietonFilterItem -> activeFilters.apply {
                if (checkBoxDrivePieton.visibility == View.VISIBLE) {
                    remove(DRIVE24)
                    checkBoxDrivePieton.visibility = View.GONE
                } else {
                    add(DRIVE24)
                    checkBoxDrivePieton.visibility = View.VISIBLE
                }
                if (invokeListener) onFilterChangedListener?.invoke(activeFilters)
            }
            drive24FilterItem -> activeFilters.apply {
                if (checkBoxdrive24.visibility == View.VISIBLE) {
                    remove(PICKUP)
                    checkBoxdrive24.visibility = View.GONE
                } else {
                    add(PICKUP)
                    checkBoxdrive24.visibility = View.VISIBLE
                }
                if (invokeListener) onFilterChangedListener?.invoke(activeFilters)
            }
            delivreyFilterItem -> activeFilters.apply {
                if (checkBoxDelivrey.visibility == View.VISIBLE) {
                    remove(DELIVERY)
                    checkBoxDelivrey.visibility = View.GONE
                } else {
                    add(DELIVERY)
                    checkBoxDelivrey.visibility = View.VISIBLE
                }
                if (invokeListener) onFilterChangedListener?.invoke(activeFilters)
            }
            fuelFilterItem -> activeFilters.apply {
                if (checkBoxFuel.visibility == View.VISIBLE) {
                    remove(FUEL)
                    checkBoxFuel.visibility = View.GONE
                } else {
                    add(FUEL)
                    checkBoxFuel.visibility = View.VISIBLE

                }
                if (invokeListener) onFilterChangedListener?.invoke(activeFilters)
            }
            btnShowPDVList -> (activity as StoreLocatorActivity).drawerLayoutFilter.closeDrawer(GravityCompat.END)

        }

    }


    fun setActivatedFilters(activatedFilters: Int, nbrPDV: Int) {
        driveFilterItem.isEnabled = StoreService.DRIVE.isAvailable(activatedFilters)
        if (!driveFilterItem.isEnabled) {
            txtDrive.setTextColor(resources.getColor(R.color.grey_shade))
            checkBoxDrive.setColorFilter(resources.getColor(R.color.grey_shade))
            icnFilterDrive.setColorFilter(resources.getColor(R.color.grey_shade))
        } else {
            txtDrive.setTextColor(resources.getColor(R.color.filter_item))
            checkBoxDrive.setColorFilter(resources.getColor(R.color.filter_item))
            icnFilterDrive.setColorFilter(resources.getColor(R.color.filter_item))
        }

        drivePietonFilterItem.isEnabled = StoreService.PICKUP.isAvailable(activatedFilters)
        if (!drivePietonFilterItem.isEnabled) {
            txtDrivePieton.setTextColor(resources.getColor(R.color.grey_shade))
            checkBoxDrivePieton.setColorFilter(resources.getColor(R.color.grey_shade))
            icnFilterDrivePieton.setColorFilter(resources.getColor(R.color.grey_shade))
        } else {
            txtDrivePieton.setTextColor(resources.getColor(R.color.filter_item))
            checkBoxDrivePieton.setColorFilter(resources.getColor(R.color.filter_item))
            icnFilterDrivePieton.setColorFilter(resources.getColor(R.color.filter_item))
        }

        drive24FilterItem.isEnabled = StoreService.DRIVE24.isAvailable(activatedFilters)
        if (!drive24FilterItem.isEnabled) {
            txtdrive24.setTextColor(resources.getColor(R.color.grey_shade))
            checkBoxdrive24.setColorFilter(resources.getColor(R.color.grey_shade))
            icnFilterDrive24.setColorFilter(resources.getColor(R.color.grey_shade))
        } else {
            txtdrive24.setTextColor(resources.getColor(R.color.filter_item))
            checkBoxdrive24.setColorFilter(resources.getColor(R.color.filter_item))
            icnFilterDrive24.setColorFilter(resources.getColor(R.color.filter_item))
        }

        delivreyFilterItem.isEnabled = StoreService.DELIVERY.isAvailable(activatedFilters)
        if (!delivreyFilterItem.isEnabled) {
            txtDelivrey.setTextColor(resources.getColor(R.color.grey_shade))
            checkBoxDelivrey.setColorFilter(resources.getColor(R.color.grey_shade))
            icnFilterDelivrey.setColorFilter(resources.getColor(R.color.grey_shade))
        } else {
            txtDelivrey.setTextColor(resources.getColor(R.color.filter_item))
            checkBoxDelivrey.setColorFilter(resources.getColor(R.color.filter_item))
            icnFilterDelivrey.setColorFilter(resources.getColor(R.color.filter_item))
        }

        fuelFilterItem.isEnabled = StoreService.FUEL.isAvailable(activatedFilters)
        if (!fuelFilterItem.isEnabled) {
            txtFuel.setTextColor(resources.getColor(R.color.grey_shade))
            checkBoxFuel.setColorFilter(resources.getColor(R.color.grey_shade))
            icnFilterFuel.setColorFilter(resources.getColor(R.color.grey_shade))
        } else {
            txtFuel.setTextColor(resources.getColor(R.color.filter_item))
            checkBoxFuel.setColorFilter(resources.getColor(R.color.filter_item))
            icnFilterFuel.setColorFilter(resources.getColor(R.color.filter_item))
        }


        if (nbrPDV == 0)
            btnShowPDVList.setText(getString(R.string.btn_show_pdv_no_result))
        else if (nbrPDV == 1)
            btnShowPDVList.setText(getString(R.string.btn_show_one_pdv_filtred_part1) + " " + nbrPDV + " " + getString(R.string.btn_show_one_pdv_filtred_part2))
        else
            btnShowPDVList.setText(getString(R.string.btn_show_pdv_filtred_part1) + " " + nbrPDV + " " + getString(R.string.btn_show_pdv_filtred_part2))
    }


}