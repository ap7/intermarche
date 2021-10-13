package com.intermarche.moninter.ui.order

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class OrderViewManagerTest {

    val data = Data()
    private val resources = AndroidResources(RuntimeEnvironment.application)
    private val order = data.domain.orders[0]
    private val defaultLocale = Locale.FRANCE

    @Before
    fun setUp() {
        WordingServiceImp.wordingRepository = mock()
    }

    @Test
    fun should_map_order_details_recap() {
        val order = order.copy(status = OrderPlaced.Status.CONFIRMED)
        val expected = UiOrderDetailsRecap(data.domain.orders[0],
                                           orderNumber = "orderNumber",
                                           statusLabel = "Confirmée",
                                           statusColorRes = resources.getColor(R.color.order_status_pending),
                                           pickUpDateTime = "Lundi 06/03 à 10:00",
                                           accessModeLabel = "Drive",
                                           accessModeImageRes = R.drawable.ic_drive,
                                           storeLabel = "Express Bastille",
                                           storeAddress = "34 rue du chemin pourpre, 75011 Bastille",
                                           paymentLabel = "Paiement à la borne",
                                           cartDetails = "10 produits - 35,95 €",
                                           shouldShowCancellationStatus = true,
                                           isCancelable = false,
                                           canHaveEventReminder = true,
                                           canDisplayInvoice = false,
                                           canDisplayBarcode = false,
                                           invoiceUrl = null)

        Truth.assertThat(order.toUiOrderDetailsRecap(resources, defaultLocale)).isEqualTo(expected)
    }

    @Test
    fun should_format_creation_date_time_label() {
        val order = data.domain.orders[0]
        val expected = "04/03 à 10:30"

        Truth.assertThat(order.toCreationDateTimeLabel(defaultLocale)).isEqualTo(expected)
    }

    @Test
    fun should_show_cancellation_status_be_false_for_canceled_order_status() {
        val order = order.copy(status = OrderPlaced.Status.CANCELED)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.shouldShowCancellationStatus).isFalse()
    }

    @Test
    fun should_show_cancellation_status_be_false_for_denied_order_status() {
        val order = order.copy(status = OrderPlaced.Status.DENIED)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.shouldShowCancellationStatus).isFalse()
    }

    @Test
    fun should_show_cancellation_status_be_false_for_delivered_order_status() {
        val order = order.copy(status = OrderPlaced.Status.DELIVERED)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.shouldShowCancellationStatus).isFalse()
    }

    @Test
    fun should_show_cancellation_status_be_true_for_pending_validation_order_status() {
        val order = order.copy(status = OrderPlaced.Status.PENDING_VALIDATION)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.shouldShowCancellationStatus).isTrue()
    }

    @Test
    fun should_show_cancellation_status_be_true_for_confirmed_order_status() {
        val order = order.copy(status = OrderPlaced.Status.CONFIRMED)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.shouldShowCancellationStatus).isTrue()
    }

    @Test
    fun should_show_cancellation_status_be_true_for_in_preparation_order_status() {
        val order = order.copy(status = OrderPlaced.Status.IN_PREPARATION)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.shouldShowCancellationStatus).isTrue()
    }

    @Test
    fun should_show_cancellation_status_be_true_for_ready_order_status() {
        val order = order.copy(status = OrderPlaced.Status.READY)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.shouldShowCancellationStatus).isTrue()
    }

    @Test
    fun should_show_cancellation_status_be_true_for_in_delivery_order_status() {
        val order = order.copy(status = OrderPlaced.Status.IN_DELIVERY)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.shouldShowCancellationStatus).isTrue()
    }

    @Test
    fun should_show_cancellation_status_be_true_for_contact_store_order_status() {
        val order = order.copy(status = OrderPlaced.Status.CONTACT_STORE)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.shouldShowCancellationStatus).isTrue()
    }

    @Test
    fun should_can_have_reminder_be_false_for_canceled_order_status() {
        val order = order.copy(status = OrderPlaced.Status.CANCELED)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canHaveEventReminder).isFalse()
    }

    @Test
    fun should_can_have_reminder_be_false_for_denied_order_status() {
        val order = order.copy(status = OrderPlaced.Status.DENIED)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canHaveEventReminder).isFalse()
    }

    @Test
    fun should_can_have_reminder_be_false_for_delivered_order_status() {
        val order = order.copy(status = OrderPlaced.Status.DELIVERED)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canHaveEventReminder).isFalse()
    }

    @Test
    fun should_can_have_reminder_be_true_for_pending_validation_order_status() {
        val order = order.copy(status = OrderPlaced.Status.PENDING_VALIDATION)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canHaveEventReminder).isTrue()
    }

    @Test
    fun should_can_have_reminder_be_true_for_confirmed_order_status() {
        val order = order.copy(status = OrderPlaced.Status.CONFIRMED)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canHaveEventReminder).isTrue()
    }

    @Test
    fun should_can_have_reminder_be_true_for_in_preparation_order_status() {
        val order = order.copy(status = OrderPlaced.Status.IN_PREPARATION)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canHaveEventReminder).isTrue()
    }

    @Test
    fun should_can_have_reminder_be_true_for_ready_order_status() {
        val order = order.copy(status = OrderPlaced.Status.READY)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canHaveEventReminder).isTrue()
    }

    @Test
    fun should_can_have_reminder_be_false_for_in_delivery_order_status() {
        val order = order.copy(status = OrderPlaced.Status.IN_DELIVERY)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canHaveEventReminder).isFalse()
    }

    @Test
    fun should_can_have_reminder_be_false_for_contact_store_order_status() {
        val order = order.copy(status = OrderPlaced.Status.CONTACT_STORE)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canHaveEventReminder).isFalse()
    }

    @Test
    fun should_be_able_to_download_invoice() {
        val order = order.copy(status = OrderPlaced.Status.DELIVERED, invoiceUrl = "invoice.pdf")
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canDisplayInvoice).isTrue()
    }

    @Test
    fun should_not_be_able_to_download_invoice_with_no_delivery_status() {
        val order = order.copy(status = OrderPlaced.Status.CONFIRMED, invoiceUrl = "invoice.pdf")
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canDisplayInvoice).isFalse()
    }

    @Test
    fun should_not_be_able_to_download_invoice_with_empty_invoice() {
        val order = order.copy(status = OrderPlaced.Status.DELIVERED, invoiceUrl = "")
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canDisplayInvoice).isFalse()
    }

    @Test
    fun should_not_be_able_to_download_invoice_with_null_invoice() {
        val order = order.copy(status = OrderPlaced.Status.DELIVERED, invoiceUrl = null)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canDisplayInvoice).isFalse()
    }

    @Test
    fun should_not_be_able_to_download_invoice_with_null_invoice_not_delivered() {
        val order = order.copy(status = OrderPlaced.Status.CONFIRMED, invoiceUrl = null)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canDisplayInvoice).isFalse()
    }

    @Test
    fun should_not_be_able_to_download_invoice_with_empty_invoice_not_delivered() {
        val order = order.copy(status = OrderPlaced.Status.CONFIRMED, invoiceUrl = "")
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canDisplayInvoice).isFalse()
    }

    @Test
    fun should_not_display_barcode_for_canceled_order_status() {
        val order = order.copy(status = OrderPlaced.Status.CANCELED)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canDisplayBarcode).isFalse()
    }

    @Test
    fun should_not_display_barcode_for_denied_order_status() {
        val order = order.copy(status = OrderPlaced.Status.DENIED)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canDisplayBarcode).isFalse()
    }

    @Test
    fun should_not_display_barcode_for_delivered_order_status() {
        val order = order.copy(status = OrderPlaced.Status.DELIVERED)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canDisplayBarcode).isFalse()
    }

    @Test
    fun should_not_display_barcode_for_pending_validation_order_status() {
        val order = order.copy(status = OrderPlaced.Status.PENDING_VALIDATION)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canDisplayBarcode).isFalse()
    }

    @Test
    fun should_not_display_barcode_for_confirmed_order_status() {
        val order = order.copy(status = OrderPlaced.Status.CONFIRMED)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canDisplayBarcode).isFalse()
    }

    @Test
    fun should_not_display_barcode_for_in_preparation_order_status() {
        val order = order.copy(status = OrderPlaced.Status.IN_PREPARATION)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canDisplayBarcode).isFalse()
    }

    @Test
    fun should_display_barcode_for_ready_order_status() {
        val order = order.copy(status = OrderPlaced.Status.READY)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canDisplayBarcode).isTrue()
    }

    @Test
    fun should_not_display_barcode_for_in_delivery_order_status() {
        val order = order.copy(status = OrderPlaced.Status.IN_DELIVERY)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canDisplayBarcode).isFalse()
    }

    @Test
    fun should_not_display_barcode_for_contact_store_order_status() {
        val order = order.copy(status = OrderPlaced.Status.CONTACT_STORE)
        val uiOrder = order.toUiOrderDetailsRecap(resources, defaultLocale)

        Truth.assertThat(uiOrder.canDisplayBarcode).isFalse()
    }
}