package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.utils.capture
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import io.reactivex.subjects.BehaviorSubject
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.BDDMockito
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class PaymentMethodUseCaseTest {

    @Mock
    lateinit var checkoutInfosRepository: CheckoutInfosRepository

    val checkoutDataBehavior = BehaviorSubject.create<CheckoutData>()

    lateinit var useCase: PaymentMethodUseCase

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()

        checkoutDataBehavior.onNext(Data.checkoutData)
        given(checkoutInfosRepository.checkoutData).willReturn(Data.checkoutData)


        useCase = PaymentMethodUseCase(checkoutInfosRepository)
    }

    @Test
    fun should_set_payment_store_data() {
        // Given
        val paymentType = DeliveryMethod.PaymentOption.Type.ONLINE
        val paymentCard = DeliveryMethod.PaymentOption.PaymentCard.VISA

        // When
        useCase.setPayment(paymentType, paymentCard)

        // Then
        val arg: ArgumentCaptor<CheckoutData> = ArgumentCaptor.forClass(CheckoutData::class.java)

        Mockito.verify(checkoutInfosRepository).updateData(capture(arg))
        Assert.assertEquals(paymentType, arg.value.paymentType)
        Assert.assertEquals(paymentCard, arg.value.paymentCard)
    }
}
