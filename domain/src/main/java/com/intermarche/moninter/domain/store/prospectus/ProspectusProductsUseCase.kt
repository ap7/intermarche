package com.intermarche.moninter.domain.store.prospectus

import com.intermarche.moninter.domain.product.FiltrableProductListUseCase
import com.intermarche.moninter.domain.product.ProductsFilters
import com.intermarche.moninter.domain.product.Sort
import com.intermarche.moninter.domain.product.search.FilterType
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.StoreNotSelectedException
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.utils.RequestState
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject

class ProspectusProductsUseCase(
    private val userLocalStoreRepository: UserLocalStoreRepository,
    private val prospectusRepository: ProspectusRepository,
) : FiltrableProductListUseCase {

    override var currentSort: Sort = Sort.DEFAULT
    override val userSelectedFilters: MutableList<Query.Filter> = mutableListOf()
    override var forceUpdate: Boolean = false

    override var filters: List<Query.Filter> = emptyList()
    private val stateSubject =
        BehaviorSubject.createDefault<RequestState<ProspectusProducts>>(RequestState.Loading())
    val state: Observable<RequestState<ProspectusProducts>> = stateSubject

    override val isSortable: Boolean = false

    override fun setSort(sort: Sort) {}
    override fun clearFilterAndSort(): Completable {
        return updateFilters()
    }

    override fun toggleOnlyItmProductsOptin(onlyItmProducts: Boolean) {
        // Nothing to do
    }

    override val filtersState: Observable<RequestState<ProductsFilters>> = stateSubject.map {
        when (it) {
            is RequestState.Success -> RequestState.Success(
                ProductsFilters(
                    filters = it.data.filters,
                    totalProductCount = it.data.products.size,
                ),
            )
            is RequestState.Loading -> RequestState.Loading()
            is RequestState.Error -> RequestState.Error(it.throwable)
        }
    }

    var prospectusId: Long = 0

    // Init
    fun getProspectusAndInitFilters(prospectusId: Long): Single<Prospectus> {
        this.prospectusId = prospectusId
        return getStoreIdProspectus().flatMap { storeId ->
            prospectusRepository.getProspectus(prospectusId, false, storeId)
                .zipWith(
                    prospectusRepository.getProspectusProductsAndFilters(
                        prospectusId = prospectusId,
                        storeId = storeId,
                        universes = emptyList(),
                        brands = emptyList(),
                        forceLoad = false,
                    ).onErrorReturn { ProspectusProducts(emptyList(), emptyList()) },
                ) { prospectus, products ->
                    prospectus.prospectusProducts = products
                    prospectus.hasFilter = products.filters.isNotEmpty()
                    filters = products.filters
                    stateSubject.onNext(RequestState.Success(products))
                    prospectus
                }
        }.doOnError {
            stateSubject.onNext(RequestState.Error(it))
        }
    }

    override fun updateFilters(): Completable {
        val brands = getCurrentSelectedFilters()
            .filter { it.type == FilterType.BRAND }
            .map { it.name }.toList()

        val universes = getCurrentSelectedFilters()
            .filter { it.type == FilterType.UNIVERSE }
            .map { it.id.toInt() }.toList()

        return getStoreIdProspectus().flatMap {
            prospectusRepository.getProspectusProductsAndFilters(
                prospectusId = prospectusId,
                storeId = it,
                universes = universes,
                brands = brands,
                forceLoad = true,
            )
        }
            .map { products ->
                filters = updateFiltersWithResponse(products.filters)
                products.copy(filters = filters)
            }
            .subscribeOn(ItmSchedulers.io())
            .doOnSubscribe { stateSubject.onNext(RequestState.Loading()) }
            .doOnSuccess {
                stateSubject.onNext(RequestState.Success(it))
            }
            .doOnError { stateSubject.onNext(RequestState.Error(it)) }
            .ignoreElement()
    }

    fun getStoreIdProspectus(): Single<String> {
        return Single.fromCallable {
            val localStore = userLocalStoreRepository.getLocalStore()
            localStore?.storeCode
                ?: localStore?.id ?: run {
                throw StoreNotSelectedException()
            }
        }
    }
}
