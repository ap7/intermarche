package com.intermarche.moninter.data.network.order.marketplace

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.network.order.marketplace.contact.MkpSellerContactApi
import com.intermarche.moninter.data.network.order.marketplace.contact.MkpSellerContactRepositoryImpl
import com.intermarche.moninter.data.network.order.marketplace.contact.entity.MessageResponse
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.then
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.junit.MockitoJUnitRunner
import retrofit2.HttpException
import retrofit2.Response

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class MkpSellerContactRepositoryImplTest {

    private companion object {
        private const val CUSTOMER_ID = "customerId"
        private const val SUBORDER_ID = "subOrderId"
    }

    lateinit var repository: MkpSellerContactRepositoryImpl

    @Mock
    lateinit var mkpSellerContactApi: MkpSellerContactApi
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() = runTest(testDispatcher) {
        repository = MkpSellerContactRepositoryImpl(
            mkpSellerContactApi = mkpSellerContactApi,
            backgroundDispatcher = testDispatcher,
        )
        given(mkpSellerContactApi.getMkpSellerContactMessages(any(), any(), any())).willReturn(
            MessageResponse(emptyList()),
        )
    }

    @After
    fun tearDown() {
        verifyNoMoreInteractions(mkpSellerContactApi)
    }

    @Test
    fun fetchUserDiscussionForCommandWhenApiSuccess() = runTest(testDispatcher) {
        val result = repository.fetchUserDiscussionForCommand(
            customerId = CUSTOMER_ID,
            orderId = SUBORDER_ID,
        )
        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()).isEmpty()
        then(mkpSellerContactApi).should().getMkpSellerContactMessages(CUSTOMER_ID, SUBORDER_ID)
    }

    @Test
    fun fetchUserDiscussionForCommandWhenApiFail() = runTest(testDispatcher) {
        val responseError = Response.error<MessageResponse>(400, "".toResponseBody())
        given(mkpSellerContactApi.getMkpSellerContactMessages(any(), any(), any())).willThrow(
            HttpException(responseError),
        )
        val result = repository.fetchUserDiscussionForCommand(
            customerId = CUSTOMER_ID,
            orderId = SUBORDER_ID,
        )
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(BadRequestException::class.java)
        then(mkpSellerContactApi).should().getMkpSellerContactMessages(CUSTOMER_ID, SUBORDER_ID)
    }
}
