package com.intermarche.moninter.ui.account.sav

import android.annotation.SuppressLint
import android.app.Application
import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.domain.UnexpectedException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.sav.ContactFormType
import com.intermarche.moninter.domain.sav.Demand
import com.intermarche.moninter.domain.sav.SavContactFormClient
import com.intermarche.moninter.domain.sav.SavContactFormInformations
import com.intermarche.moninter.domain.sav.SavContactFormRequest
import com.intermarche.moninter.domain.sav.SavContactFormThemeType
import com.intermarche.moninter.domain.sav.SavRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreAutocomplete
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.PlacesViewModel
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.capitalize
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Completable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import org.threeten.bp.LocalDate
import timber.log.Timber
import java.io.InputStream
import java.util.concurrent.TimeUnit

class AccountContactFormDetailsViewModelFactory(
    private val savRepository: SavRepository,
    private val localStoreRepository: UserLocalStoreRepository,
    private val userProfile: UserProfile,
    private val googlePlaceSearch: PlaceSearch,
    private val locationSource: LocationSource,
    private val application: Application,
) {
    fun supply(contactFormTypesList: List<ContactFormType>, theme: SavContactFormThemeType) =
        AccountContactFormDetailsViewModel(
            savRepository,
            localStoreRepository,
            userProfile,
            googlePlaceSearch,
            locationSource,
            contactFormTypesList,
            theme,
            application = application,
        )
}

@Suppress("LongParameterList")
class AccountContactFormDetailsViewModel(
    private val savRepository: SavRepository,
    localStoreRepository: UserLocalStoreRepository,
    private val userProfile: UserProfile,
    placeSearch: PlaceSearch,
    locationSource: LocationSource,
    private val contactFormTypesList: List<ContactFormType>,
    private val theme: SavContactFormThemeType,
    application: Application,
) : PlacesViewModel(placeSearch, locationSource, application = application), LifecycleObserver {

    companion object {
        private const val CAPTCHA = "captchaResponse"
    }

    val formType = ObservableField<ContactFormType>()
    val demandType = ObservableField<Demand>()
    var demandValues = ObservableField<List<Pair<Demand, String?>>?>()
    var firstname = ObservableString(userProfile.getAccount()?.firstName ?: "")
    var lastname = ObservableString(userProfile.getAccount()?.lastName ?: "")
    var email = ObservableString(userProfile.getAccount()?.email ?: "")
    var phone = ObservableString(
        userProfile.getAccount()?.cellPhone ?: userProfile.getAccount()?.phone ?: "",
    )
    var cityStore = ObservableString(getStoreInformation(localStoreRepository.getLocalStore()))
    var orderNumber = ObservableString("")
    var fidNumber = ObservableString(userProfile.getAccount()?.loyaltyCard?.cardNumber ?: "")
    var operationName = ObservableString("")
    var productName = ObservableString("")
    var productBarcode = ObservableString("")
    var productBatchNumber = ObservableString("")
    var productExpirationDate = ObservableField<LocalDate>()
    var reason = ObservableString("")
    var fileInputStream = ObservableField<InputStream>()
    var filename = ObservableString("")

    var isFormTypeFilled = ObservableBoolean(false)
    var isDemandFilled = ObservableBoolean(false)
    var isLoggedIn = ObservableBoolean(userProfile.getAccount() != null)

    var uploadFileSectionViewModel = ObservableField<UploadFileSectionViewModel>()

    val isThemeTypeOrderNumber =
        theme == SavContactFormThemeType.BasktClick || theme == SavContactFormThemeType.Gift
    val isThemeTypeFID = theme == SavContactFormThemeType.Loyalty ||
        theme == SavContactFormThemeType.Filters ||
        theme == SavContactFormThemeType.Receipts
    val isThemeTypeOperation = theme == SavContactFormThemeType.Promo
    val isThemeTypeProduct =
        theme == SavContactFormThemeType.Store || theme == SavContactFormThemeType.Conso

    var getPlacesAutoComplete = true
    private val autoCompletePublishSubject = PublishRelay.create<String>()
    val storeAutocompleteOptions = MutableLiveData<List<StoreAutocomplete>>(arrayListOf())
    var currentStoreIdSelected: String? = localStoreRepository.getLocalStore()?.id
    var currentCitySelected: String? = localStoreRepository.getLocalStore()?.address?.townLabel

    fun getContactFormTypeValues(): List<Pair<ContactFormType, String?>> {
        if (contactFormTypesList.size == 1) {
            formType.set(contactFormTypesList.first())
        }
        return contactFormTypesList.map { it to it.name?.capitalize() }
    }

    init {
        formType.addOnPropertyChangedCallback(object : Observable.OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                val demandList = formType.get()?.demandList
                demandValues.set(demandList?.map { it to it.name?.capitalize() })
                if (demandList?.size == 1) {
                    demandType.set(demandList.first())
                }
                isFormTypeFilled.set(formType.get() != null)
            }
        })

        demandType.addOnPropertyChangedCallback(object : Observable.OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                if (!isDemandFilled.get()) {
                    isDemandFilled.set(demandType.get() != null)
                }
            }
        })

        cityStore.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                if (!getPlacesAutoComplete) {
                    getPlacesAutoComplete = true
                } else {
                    onCityStoreStateChanged(cityStore.get())
                }
            }
        })
    }

    fun sendSavForm(themeName: String?): Completable {
        return savRepository.uploadContactForm(
            SavContactFormRequest(
                CAPTCHA,
                themeName,
                formType.get()?.name,
                demandType.get()?.name,
                reason.get(),
                SavContactFormClient(
                    lastname.get(),
                    firstname.get(),
                    email.get(),
                    phone.get().checkNotEmpty(),
                ),
                SavContactFormInformations(
                    currentCitySelected,
                    operationName.get().checkNotEmpty(),
                    orderNumber.get().checkNotEmpty(),
                    fidNumber.get().checkNotEmpty(),
                    productName.get().checkNotEmpty(),
                    productBarcode.get().checkNotEmpty(),
                    productBatchNumber.get().checkNotEmpty(),
                    currentStoreIdSelected,
                    productExpirationDate.get()?.let { DateFormatter.format(it) }.checkNotEmpty(),
                ),
            ),
            fileInputStream.get(),
            filename.get(),
        )
    }

    override fun newAutoCompleteQuery(text: String): Boolean {
        cityStore.set(text)
        return super.newAutoCompleteQuery(text)
    }

    fun setSelectedStore(storeSelected: StoreAutocomplete, cityText: String) {
        currentStoreIdSelected = storeSelected.storeId
        currentCitySelected = storeSelected.address.townLabel
        getPlacesAutoComplete = false
        cityStore.set(cityText)
    }

    private fun String?.checkNotEmpty(): String? {
        return if (this?.isBlank() == true) null else this
    }

    @SuppressLint("CheckResult")
    fun configureAutoComplete() {
        autoCompletePublishSubject
            .debounce(300, TimeUnit.MILLISECONDS)
            .distinctUntilChanged()
            .switchMap {
                savRepository.getPdvForSav(it).toObservable()
            }
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ result ->
                handlePdvsResponses(result)
            }, { t: Throwable? ->
                if (t is UnexpectedException) {
                    configureAutoComplete()
                }
                Timber.w(t, "Failed to get search results")
            })
    }

    fun onCityStoreStateChanged(query: String) {
        autoCompletePublishSubject.accept(query.trim())
    }

    private fun handlePdvsResponses(result: List<StoreAutocomplete>) {
        storeAutocompleteOptions.value = result
    }

    private fun getStoreInformation(store: Store?): String {
        store?.let {
            return it.address.townLabel + " " + it.address.postCode
        }
        return ""
    }
}
