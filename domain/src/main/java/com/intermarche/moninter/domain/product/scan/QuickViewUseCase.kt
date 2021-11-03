package com.intermarche.moninter.domain.product.scan

import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.utils.toEpochMilli
import org.threeten.bp.*
import org.threeten.bp.temporal.TemporalUnit
import java.util.*

const val SCAN_INNIT_NUMBER = 2
const val SCAN_INNIT_WAITING_TIME = 3L

class QuickViewUseCase(
        val repository: ScanInnitFeedbackRepository,
        val now: Now) {

    fun feedbackAnswered() {
        repository.clearScanNumber()
        repository.storeLatestDisplayDate(
            now.zonedDateTime().toInstant().toEpochMilli()
        )
    }

    fun canAskForFeedback(productDetails: ProductDetails): Boolean {
        return if (isDateValid() && productDetails.getScoreInnit() != null) {
            repository.increaseScanNumber()
            isNumberValid()
        } else {
            false
        }
    }

    fun isDateValid(): Boolean {
        val dateDisplay = repository.getLatestDisplayDate()

        return if (dateDisplay == 0L) {
            true
        } else {
            val lastDate = ZonedDateTime.ofInstant(Instant.ofEpochMilli(dateDisplay), ZoneId.systemDefault())
            val dateWithOffset = lastDate.plusMonths(SCAN_INNIT_WAITING_TIME)
            dateWithOffset.isBefore(now.zonedDateTime())
        }
    }

    fun isNumberValid(): Boolean {
        return repository.getScanNumber() >= SCAN_INNIT_NUMBER
    }
}
