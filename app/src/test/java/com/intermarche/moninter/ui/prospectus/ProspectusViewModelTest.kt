package com.intermarche.moninter.ui.prospectus

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.prospectus.Data.Domain
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ProspectusViewModelTest {

    @Mock private lateinit var repository: ProspectusRepository

    private lateinit var viewModel: ProspectusViewModel
    private val domain = Domain()


    @Before
    fun before() {
        ItmSchedulers.initForTests()
        viewModel = ProspectusViewModel(title = "Prospectus de ouf", id = 12345, prospectusRepository = repository, period = prospectusPeriod)
    }

    @Test
    fun should_get_errorState_when_repository_failed_to_fetch_data() {
        // Given
        given(repository.getProspectus(any(), any())).willReturn(Single.error(RuntimeException("Error response.")))

        // When
        viewModel.refreshData()

        // Then
        assertThat(viewModel.emptyState.get()).isNotNull()
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.prospectusPages).hasSize(0)
        assertThat(viewModel.prospectusThumbnails).hasSize(0)
    }

    @Test
    fun should_get_prospectus_pages_and_thumbnails_when_fetch_data_succeeded() {
        // Given
        given(repository.getProspectus(any(), any())).willReturn(Single.just(domain.prospectus))

        // When
        viewModel.refreshData()

        // Then
        assertThat(viewModel.emptyState.get()).isNull()
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.prospectusPages).hasSize(domain.prospectus.pages.size)
        assertThat(viewModel.prospectusThumbnails).hasSize(domain.prospectus.pages.size)

    }

    @Test
    fun should_update_text_when_unique_pagination_changes() {
        // Given
        val countPages = domain.prospectus.pages.count()
        given(repository.getProspectus(any(), any())).willReturn(Single.just(domain.prospectus))

        // When
        viewModel.refreshData()
        viewModel.uniquePageShown = 10

        // Then
        assertThat(viewModel.pagePositionDisplay.get()).isEqualTo("11/$countPages")
        assertThat(viewModel.firstPageShown).isEqualTo(10)
        assertThat(viewModel.lastPageShown).isEqualTo(10)
    }

    @Test
    fun should_update_text_when_multiple_items_pagination_change() {
        // Given
        val countPages = domain.prospectus.pages.count()
        given(repository.getProspectus(any(), any())).willReturn(Single.just(domain.prospectus))

        // When
        viewModel.refreshData()
        viewModel.firstPageShown = 10
        viewModel.lastPageShown = 14

        // Then
        assertThat(viewModel.pagePositionDisplay.get()).isEqualTo("11-15/$countPages")
        assertThat(viewModel.firstPageShown).isEqualTo(10)
        assertThat(viewModel.lastPageShown).isEqualTo(14)
    }
}