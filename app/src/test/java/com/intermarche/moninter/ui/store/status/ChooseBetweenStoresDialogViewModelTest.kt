package com.intermarche.moninter.ui.store.status

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.ui.store.status.ChooseBetweenStoresDialogViewModel.Listener
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verifyNoInteractions

@RunWith(MockitoJUnitRunner::class)
class ChooseBetweenStoresDialogViewModelTest {

    @Mock
    private lateinit var interactor: SaveUserDriveStoreInteractor

    @Mock
    private lateinit var userProfile: UserProfile

    @Mock
    private lateinit var productSearchRepository: ProductSearchRepository
    private lateinit var viewModel: ChooseBetweenStoresDialogViewModel

    private val store1 = store.copy(id = "store1")
    private val store2 = store.copy(id = "store2")

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        viewModel = ChooseBetweenStoresDialogViewModel(
            interactor,
            arrayOf(store1, store2),
            userProfile,
            productSearchRepository,
        )
    }

    @Test
    fun should_do_nothing_when_no_store_is_selected() {
        // Given

        // When
        viewModel.terminate()

        // Then
        assertThat(viewModel.isValid.get()).isFalse()
        verifyNoInteractions(interactor)
    }

    @Test
    fun should_save_drive_when_one_store_is_selected() {
        // Given
        given(interactor.execute(any(), any(), any())).willReturn(Completable.complete())
        viewModel.candidates.first().isChosen.set(true)
        viewModel.onCheckChanged()
        val listener = mock<Listener>()
        viewModel.listener = listener

        // When
        viewModel.terminate()

        // Then
        inOrder(interactor, listener) {
            verify(interactor).execute(eq(store1), any(), any())
            verify(listener).onStoreChosen()
        }
    }
}
