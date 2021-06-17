package com.intermarche.moninter.analytics

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.some
import io.reactivex.Observable
import org.junit.Test

import org.junit.Assert.*
import org.junit.Before
import org.threeten.bp.LocalDate

class TagContextTest {

    val store = Store(
            id = "storeId",
            tradeNameLabel = "tradeNameLabel",
            modelLabel = "modelLabel",
            contact = null,
            address = Store.Address(address = "address",
                    latLon = LatLon(0.0, 0.0),
                    townLabel = "townLabel",
                    postCode = "12345"),
            services = emptyList(),
            eCommerceServices = emptyList(),
            openingDays = emptyList(),
            distance = null,
            exceptionalDates = emptyList()
    )
    val partAccount = Account(
            isPro = false,
            email = "part@part.fr",
            password = "password",
            gender = Account.Gender(1, "Unknown"),
            address = null,
            birthDate = LocalDate.of(2000, 1, 1),
            cellPhone = null,
            corporation = null,
            firstName = "FirstName",
            lastName = "LastName",
            isLoyaltyPending = false,
            loyaltyCard = null,
            optins = null,
            phone = "0100000000",
            storeId = "StoreId",
            optOuts = Account.OptOuts()
    )

    lateinit var tagContext: TagContext

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        val productCategoryRepository: ProductCategoryRepository = mock()
        val onlinePreferences: OnlinePreferences = mock()
        given(productCategoryRepository.observeCategories()).willReturn(Observable.just(emptyList()))
        given(onlinePreferences.observeLoyaltyStore()).willReturn(Observable.just(StorePresent(store)))
        given(onlinePreferences.observeAccount()).willReturn(Observable.just(some(partAccount)))

        tagContext = TagContext(productCategoryRepository, mock(), mock(), onlinePreferences, mock())
    }

    @Test
    fun updatePageName() {
        //given
        val pageName = "questions_frequentes_%thematique_name%"

        // when
        tagContext.updateFaqEntry("Mon score init")

        tagContext.updatePageName(pageName)

        // then
        Truth.assertThat(tagContext.screensVariables[TagContext.PAGE_NAME_KEY]).isEqualTo("questions_frequentes_mon_score_init")
    }
}
