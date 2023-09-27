package com.intermarche.moninter.ui.account.sav

import android.R.layout
import android.app.Activity
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import android.view.ViewGroup
import android.widget.EditText
import androidx.documentfile.provider.DocumentFile
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountSavContactFormDetailLayoutBinding
import com.intermarche.moninter.domain.account.defaultCountry
import com.intermarche.moninter.domain.sav.ContactFormType
import com.intermarche.moninter.domain.sav.SavContactFormThemeType
import com.intermarche.moninter.domain.store.StoreAutocomplete
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity
import com.intermarche.moninter.ui.account.loyalty.SimpleBarCodeScannerActivity
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.shared.views.getDrawableRightOnTouchListener
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.showDatePicker
import com.intermarche.moninter.utils.toEpochMilli
import com.intermarche.moninter.utils.toJavaArrayList
import com.intermarche.moninter.utils.wording
import com.usabilla.sdk.ubform.Usabilla.theme
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import org.threeten.bp.LocalDate
import timber.log.Timber
import java.io.FileNotFoundException
import java.io.InputStream
import javax.inject.Inject
import kotlin.collections.set

class AccountContactFormDetailsActivity :
    BaseActivity(R.layout.account_sav_contact_form_detail_layout) {

    companion object {
        const val CONTACT_FORM_TYPES_EXTRA_KEY = "CONTACT_FORM_TYPES_EXTRA_KEY"
        const val CONTACT_FORM_TITLE_EXTRA_KEY = "CONTACT_FORM_TITLE_EXTRA_KEY"
        const val CONTACT_THEME_TYPE_EXTRA_KEY = "CONTACT_THEME_TYPE_EXTRA_KEY"
        const val ORDER_NUMBER_EXTRA_KEY = "ORDER_NUMBER_EXTRA_KEY"
        const val PRODUCT_BARCODE_REQUEST_CODE = 1902
        const val LOYALTY_BARCODE_REQUEST_CODE = 1903
        const val FILE_PICKER_REQUEST_CODE = 1904

        val mimeTypes = arrayOf(
            "text/plain",
            "application/pdf",
            "image/png",
            "image/jpeg",
            "image/webp",
            "image/heic",
        )

        fun createIntent(
            source: Context,
            contactFormTypesList: List<ContactFormType>,
            title: String?,
            theme: SavContactFormThemeType?,
        ) = source.intentFor<AccountContactFormDetailsActivity>().apply {
            putParcelableArrayListExtra(
                CONTACT_FORM_TYPES_EXTRA_KEY,
                contactFormTypesList.toJavaArrayList(),
            )
            putExtra(CONTACT_FORM_TITLE_EXTRA_KEY, title)
            (theme as? Parcelable)?.let {
                putExtra(CONTACT_THEME_TYPE_EXTRA_KEY, it)
            }
        }
    }

    private var contactFormTypesListExtra: List<ContactFormType> = listOf()
    private var themeExtra: SavContactFormThemeType = SavContactFormThemeType.User
    private var themeName: String? = null

    @Inject
    lateinit var factory: AccountContactFormDetailsViewModelFactory

    lateinit var viewModel: AccountContactFormDetailsViewModel

    private val binding by bind<AccountSavContactFormDetailLayoutBinding>(R.id.account_sav_contact_form_details_layout)

    private val autoCompleteCityAdapter by lazy {
        StoreAutocompleteAdapter(this, R.layout.spinner_text_item)
    }
    private val placesQueryList = mutableMapOf<String, StoreAutocomplete>()

    private val firstNameTextInput by bindView<FormTextInputLayout>(R.id.account_contact_form_textinput_detail)
    private val lastNameTextInput by bindView<FormTextInputLayout>(R.id.account_contact_form_detail_textinput_lastname)
    private val emailTextInput by bindView<FormTextInputLayout>(R.id.account_contact_form_detail_textinput_email)
    private val phoneTextInput by bindView<FormTextInputLayout>(R.id.account_contact_form_detail_textinput_phone)
    private val cityTextInput by bindView<FormTextInputLayout>(R.id.account_contact_form_detail_textinput_city_store)
    private val orderNumberTextInput by bindView<FormTextInputLayout>(R.id.account_contact_form_detail_textinput_order_number)
    private val fidNumberTextInput by bindView<FormTextInputLayout>(R.id.account_contact_form_detail_textinput_fid_number)
    private val operationNameTextInput by bindView<FormTextInputLayout>(R.id.account_contact_form_detail_textinput_operation)
    private val productNameTextInput by bindView<FormTextInputLayout>(R.id.account_contact_form_detail_textinput_product_name)
    private val productBarcodeTextInput by bindView<FormTextInputLayout>(R.id.account_contact_form_detail_textinput_product_barcode)
    private val productBatchNumberTextInput by bindView<FormTextInputLayout>(R.id.account_contact_form_detail_textinput_product_batch_number)
    private val productExpirationDateTextInput by bindView<FormTextInputLayout>(R.id.account_contact_form_detail_textinput_product_expiration_date)
    private val reasonTextInput by bindView<FormTextInputLayout>(R.id.account_contact_form_detail_textinput_reason)

    private val form by bindView<ViewGroup>(R.id.account_sav_contact_form_details_scroll)
    private val button by bindView<LoadingButton>(R.id.account_contact_form_detail_send)
    private var datePickerDialog: DatePickerDialog? = null
    private val formValidator = FormValidator()
    private val compositeDisposable = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        intent.getParcelableArrayListExtra<ContactFormType>(CONTACT_FORM_TYPES_EXTRA_KEY)
            ?.let { contactFormTypesListExtra = it }
        intent.getParcelableExtra<SavContactFormThemeType>(CONTACT_THEME_TYPE_EXTRA_KEY)
            ?.let { themeExtra = it }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        themeName = this.intent.getStringExtra(CONTACT_FORM_TITLE_EXTRA_KEY)
        toolbar?.setNavigationOnClickListener { onBackPressed() }

        viewModel = getViewModel {
            factory.supply(contactFormTypesListExtra, themeExtra)
        }
        binding.model = viewModel

        initViews()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {
                PRODUCT_BARCODE_REQUEST_CODE ->
                    productBarcodeTextInput.wording =
                        data?.extras?.getString(BaseBarCodeScannerActivity.EXTRA_BARCODE)
                LOYALTY_BARCODE_REQUEST_CODE ->
                    fidNumberTextInput.wording =
                        data?.extras?.getString(BaseBarCodeScannerActivity.EXTRA_BARCODE)
                FILE_PICKER_REQUEST_CODE -> setPickedFile(data)
                OrdersListSavActivity.REQUEST_SEND_SAV_ORDER ->
                    orderNumberTextInput.wording =
                        data?.extras?.getString(ORDER_NUMBER_EXTRA_KEY)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        datePickerDialog?.dismiss()
        compositeDisposable.clear()
    }

    override fun onDestroy() {
        super.onDestroy()
        button.dispose()
        compositeDisposable.dispose()
    }

    private fun initViews() {
        formValidator.setFormRootView(form)
        initCityAutoComplete()

        // firstname
        firstNameTextInput.apply {
            wording = viewModel.firstname.get()
            validator = Field.FirstNameField::validate
            textChangeListener = viewModel.firstname::set
        }

        // lastname
        lastNameTextInput.apply {
            wording = viewModel.lastname.get()
            validator = Field.LastNameField::validate
            textChangeListener = viewModel.lastname::set
        }

        // email
        emailTextInput.apply {
            wording = viewModel.email.get()
            validator = Field.EmailField::validate
            textChangeListener = viewModel.email::set
        }

        // phone
        phoneTextInput.apply {
            wording = viewModel.phone.get()
            validator = { value, required ->
                Field.PhoneField(Field.PhoneType.ANY) { defaultCountry }.validate(value, required)
            }
            textChangeListener = viewModel.phone::set
        }

        // city
        cityTextInput.apply {
            wording = viewModel.cityStore.get()
            textChangeListener = viewModel.cityStore::set
            editText?.let {
                it.setOnTouchListener(it.getDrawableRightOnTouchListener { viewModel.cityStore.set("") })
            }
        }

        // orderNumber
        orderNumberTextInput.apply {
            wording = viewModel.orderNumber.get()
            textChangeListener = viewModel.orderNumber::set
            if (viewModel.isLoggedIn.get()) {
                editText?.let {
                    it.setOnTouchListener(it.getDrawableRightOnTouchListener { showOrdersList() })
                }
            }
        }

        // fidNumber
        fidNumberTextInput.apply {
            wording = viewModel.fidNumber.get()
            editText?.let {
                it.setOnTouchListener(
                    it.getDrawableRightOnTouchListener {
                        startBarcodeScanner(
                            LOYALTY_BARCODE_REQUEST_CODE,
                            getString(R.string.account_contact_form_detail_barcode_scan_fid),
                        )
                    },
                )
            }
            validator = Field.LoyaltyCardField::validate
            textChangeListener = viewModel.fidNumber::set
        }

        // operationName
        operationNameTextInput.apply {
            wording = viewModel.operationName.get()
            textChangeListener = viewModel.operationName::set
        }

        // productName
        productNameTextInput.apply {
            wording = viewModel.productName.get()
            textChangeListener = viewModel.productName::set
        }

        // productBarcode
        productBarcodeTextInput.apply {
            editText?.let {
                it.setOnTouchListener(
                    it.getDrawableRightOnTouchListener {
                        startBarcodeScanner(
                            PRODUCT_BARCODE_REQUEST_CODE,
                            getString(R.string.account_contact_form_detail_barcode_scan),
                        )
                    },
                )
            }
            textChangeListener = viewModel.productBarcode::set
        }

        // productBatchNumber
        productBatchNumberTextInput.apply {
            wording = viewModel.productBatchNumber.get()
            textChangeListener = viewModel.productBatchNumber::set
        }

        // productExpirationDate
        val listener = DatePickerDialog.OnDateSetListener { _, year, monthOfYear, dayOfMonth ->
            viewModel.productExpirationDate.set(LocalDate.of(year, monthOfYear + 1, dayOfMonth))
            productExpirationDateTextInput.wording =
                viewModel.productExpirationDate.get()?.let { DateFormatter.format(it) }
        }
        productExpirationDateTextInput.editText?.apply {
            keyListener = null
            setOnClickListener { view ->
                post { hideKeyboard(view) }
                post { showExpirationDatePicker(listener) }
            }
            setOnFocusChangeListener { view, hasFocus ->
                if (hasFocus) {
                    (view as EditText).error = null
                    view.performClick()
                }
            }
        }
        viewModel.productExpirationDate.get()?.let {
            productExpirationDateTextInput.wording = DateFormatter.format(it)
        }

        // reason
        reasonTextInput.apply {
            wording = viewModel.reason.get()
            textChangeListener = viewModel.reason::set
        }

        // file
        viewModel.uploadFileSectionViewModel.set(
            UploadFileSectionViewModel(onCancelFileCLick = {
                viewModel.uploadFileSectionViewModel.get()?.fileName?.set(resources.getString(R.string.account_contact_form_detail_upload_file))
                viewModel.uploadFileSectionViewModel.get()?.uploadStateImageRes?.set(R.drawable.ic_import_file)
                viewModel.uploadFileSectionViewModel.get()?.isFileUploaded?.set(false)
                viewModel.filename.set("")
                viewModel.fileInputStream.set(null)
            }, onUploadFileClick = {
                if (viewModel.uploadFileSectionViewModel.get()?.isFileUploaded?.get() != true) {
                    val intent = Intent()
                        .setType("*/*")
                        .setAction(Intent.ACTION_OPEN_DOCUMENT)
                        .putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
                    startActivityForResult(
                        Intent.createChooser(
                            intent,
                            getString(R.string.account_contact_form_detail_pick_file),
                        ),
                        FILE_PICKER_REQUEST_CODE,
                    )
                }
            }).apply {
                fileName.set(resources.getString(R.string.account_contact_form_detail_upload_file))
            },
        )

        button.setOnClickListener { sendForm() }
    }

    private fun initCityAutoComplete() {
        binding.accountContactFormDetailCityStoreAutoComplete.setAdapter(autoCompleteCityAdapter)
        binding.accountContactFormDetailCityStoreAutoComplete.setOnItemClickListener { parent, view, position, id ->
            autoCompleteCityAdapter.getItem(position)?.let { cityName ->
                placesQueryList[cityName]?.let {
                    autoCompleteCityAdapter.clear()
                    placesQueryList.clear()
                    viewModel.setSelectedStore(it, getShortReadableNameFromAutocomplete(it))
                    hideKeyBoard()
                    // bindingEdit.addressBillingAutoComplete.dismissDropDown()
                    binding.accountContactFormDetailCityStoreAutoComplete.clearFocus()
                }
            }
        }

        viewModel.configureAutoComplete()
        viewModel.storeAutocompleteOptions.observe(this) { listStores ->
            autoCompleteCityAdapter.clear()
            placesQueryList.clear()
            val listAutocompleteStrings = listStores.map {
                val readableName = getReadableNameFromAutocomplete(it)
                placesQueryList[readableName] = it
                readableName
            }
            autoCompleteCityAdapter.stores = listAutocompleteStrings
            autoCompleteCityAdapter.filter.filter(
                binding.accountContactFormDetailCityStoreAutoComplete.text,
                null,
            )
        }
    }

    private fun getReadableNameFromAutocomplete(store: StoreAutocomplete) =
        store.modelLabel + " " + store.address.townLabel + " " + store.address.postCode + " - " + store.address.address

    private fun getShortReadableNameFromAutocomplete(store: StoreAutocomplete) =
        store.address.townLabel + " " + store.address.postCode

    private fun sendForm() {
        if (formValidator.validateForm()) {
            compositeDisposable += viewModel.sendSavForm(themeName)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { button.post { button.startAnimation() } }
                .doFinally { button.post { button.revertAnimation() } }
                .subscribe(
                    {
                        goTo(
                            AccountHelpActivity.createIntent(this, notLogOnUserUi = true).apply {
                                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                putExtra(
                                    AccountHelpActivity.SHOULD_SHOW_MESSAGE_SUCCESS_SENT_POPUP,
                                    true,
                                )
                            },
                            AccountSavThemesActivity.REQUEST_SHOW_SAV,
                        )
                    },
                    { error ->
                        displaySnackbar(
                            messageString = error.toCommonErrorString(
                                resources,
                                showServiceMessage = true,
                            ),
                            duration = Snackbar.LENGTH_LONG,
                        )
                    },
                )
        }
    }

    private fun showExpirationDatePicker(listener: DatePickerDialog.OnDateSetListener) {
        val expirationDate = viewModel.productExpirationDate.get() ?: LocalDate.now()
        datePickerDialog = showDatePicker(
            listener,
            expirationDate,
            R.string.account_contact_form_detail_product_expiration_date,
            LocalDate.now().plusYears(10).toEpochMilli(),
        )
    }

    private fun startBarcodeScanner(requestCode: Int, title: String) {
        startActivityForResult(SimpleBarCodeScannerActivity.createIntent(this, title), requestCode)
    }

    private fun showOrdersList() {
        goTo(
            OrdersListSavActivity.createIntent(this, title = themeName),
            OrdersListSavActivity.REQUEST_SEND_SAV_ORDER,
        )
    }

    private fun setPickedFile(data: Intent?) {
        val uri = data?.data

        if (uri != null) {
            try {
                data.let {
                    val filename = DocumentFile.fromSingleUri(this, uri)?.name
                    filename?.let {
                        viewModel.filename.set(filename)
                    }
                    viewModel.uploadFileSectionViewModel.get()?.isFileUploaded?.set(true)
                    viewModel.uploadFileSectionViewModel.get()?.fileName?.set(filename)
                    viewModel.uploadFileSectionViewModel.get()?.uploadStateImageRes?.set(R.drawable.ic_check_valid)
                    val inputStream: InputStream? = contentResolver?.openInputStream(uri)
                    inputStream?.let { stream ->
                        viewModel.fileInputStream.set(stream)
                    }
                }
            } catch (error: FileNotFoundException) {
                Timber.e(error)
            }
        }
    }
}
