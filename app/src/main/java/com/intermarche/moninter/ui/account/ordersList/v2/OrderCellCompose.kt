package com.intermarche.moninter.ui.account.ordersList.v2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.TagAccent
import com.intermarche.moninter.ui.designsystem.atoms.TagDisabled
import com.intermarche.moninter.ui.designsystem.atoms.TagPositive
import com.intermarche.moninter.ui.designsystem.atoms.TagWarning
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.quantityStringResource
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString
import com.intermarche.moninter.ui.designsystem.utils.toString

@Composable
fun CellOrderHistory(cellUi: CellOrderDataUi, listenerClick: () -> Unit) {
    ItmCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 16.dp),
        withElevation = true,
        onClick = { listenerClick.invoke() },
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            // Status
            cellUi.statusInfos?.let {
                OrderCellHistoryStatus(it)
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.align(Alignment.TopStart),
                ) {
                    // Store
                    cellUi.pdvLabel?.takeUnless { it.isEmpty() }?.let {
                        Column {
                            val annotatedPdv = buildAnnotatedString {
                                if (cellUi.pdvVocation?.isNotEmpty() == true) {
                                    withStyle(style = SpanStyle(color = ItmColors.primary)) {
                                        append("${cellUi.pdvVocation} ")
                                    }
                                }
                                append(cellUi.pdvLabel)
                            }
                            if (cellUi.mkpOrder) {
                                TextContentSR(labelRes = R.string.mkp_detail_title_four_section)
                            }
                            TextTitle2(labelAnnotatedString = annotatedPdv)
                        }
                    } ?: kotlin.run {
                        if (cellUi.mkpOrder && cellUi.orderNumber != null) {
                            TextTitle2(
                                labelString =
                                stringResource(id = R.string.order_recap_number, cellUi.orderNumber),
                            )
                        } else {
                            TextTitle2(labelRes = R.string.account_tickets_no_tickets_no_data)
                        }
                    }
                    cellUi.optionnalDesc?.let {
                        TextContentMR(labelAnnotatedString = toAnnotatedString(labelResData = it))
                    }
                    // Time
                    if (cellUi.orderDay != null && cellUi.orderTime != null) {
                        val annotatedTime = buildAnnotatedString {
                            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                append(cellUi.orderDay)
                            }
                            append(" ${stringResource(id = R.string.at)} ")
                            append(cellUi.orderTime)
                        }
                        TextContentMR(labelAnnotatedString = annotatedTime)
                    }

                    // Order number
                    cellUi.orderNumber?.let {
                        val annotatedNumber = buildAnnotatedString {
                            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                append(stringResource(id = R.string.order_recap_number_prefix))
                            }
                            append(" $it")
                        }
                        TextContentMR(labelAnnotatedString = annotatedNumber)
                    }

                    // Number of products
                    if (cellUi.orderSize > 0) {
                        val annotatedProducts = buildAnnotatedString {
                            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                append(
                                    quantityStringResource(
                                        id = R.plurals.order_recap_number_products,
                                        quantity = cellUi.orderSize,
                                    ),
                                )
                            }
                            append(" ${cellUi.orderSize}")
                        }
                        TextContentMR(labelAnnotatedString = annotatedProducts)
                    }
                }
                // Price
                TextTitle2(cellUi.price, modifier = Modifier.align(Alignment.CenterEnd))
            }
        }
    }
}

@Composable
fun OrderCellHistoryStatus(statusInfos: Pair<CellOrderStatusType, LabelHolder>) {
    var statusLabel: String
    statusInfos.second.let { labelHolder ->
        statusLabel = toString(labelResData = labelHolder)
    }
    when (statusInfos.first) {
        CellOrderStatusType.POSITIVE -> {
            TagPositive(statusLabel, Modifier)
        }
        CellOrderStatusType.WARNING -> {
            TagWarning(statusLabel, Modifier)
        }
        CellOrderStatusType.ERROR -> {
            TagAccent(statusLabel, Modifier)
        }
        CellOrderStatusType.DISABLED -> {
            TagDisabled(statusLabel, Modifier)
        }
    }
}

enum class CellOrderStatusType {
    POSITIVE,
    WARNING,
    DISABLED,
    ERROR,
}

data class CellOrderDataUi(
    val statusInfos: Pair<CellOrderStatusType, LabelHolder>?,
    val pdvLabel: String?,
    val orderDay: String?,
    val orderTime: String?,
    val orderNumber: String?,
    val orderSize: Int,
    val price: String?,
    val mkpOrder: Boolean = false,
    val pdvVocation: String?,
    val optionnalDesc: LabelHolder? = null,
)

private val previewOrderCell = CellOrderDataUi(
    Pair(CellOrderStatusType.POSITIVE, LabelHolder.StringData("Validée")),
    "Mandelieu",
    "19/08/1990",
    "à 09h15",
    "123456789",
    5,
    "98,45€",
    false,
    "Hyper",
)

@Preview
@Composable
fun CreateCellOrderPreview() {
    MonInterTheme {
        CellOrderHistory(
            previewOrderCell,
        ) {}
    }
}

@Preview
@Composable
fun CreateCellOrderPreviewNoSize() {
    MonInterTheme {
        CellOrderHistory(
            previewOrderCell.copy(
                orderSize = 0,
                statusInfos = Pair(
                    CellOrderStatusType.WARNING,
                    LabelHolder.StringData("En cours de validation"),
                ),
            ),
        ) {}
    }
}

@Preview
@Composable
fun CreateCellOrderPreviewMkp() {
    MonInterTheme {
        CellOrderHistory(
            previewOrderCell.copy(
                statusInfos = Pair(
                    CellOrderStatusType.ERROR,
                    LabelHolder.StringData("Annulée"),
                ),
                mkpOrder = true,
                pdvVocation = null,
            ),
        ) {}
    }
}

@Preview
@Composable
fun CreateCellOrderPreviewMkpCancelled() {
    MonInterTheme {
        CellOrderHistory(
            CellOrderDataUi(
                Pair(
                    CellOrderStatusType.DISABLED,
                    LabelHolder.StringData("Annulée"),
                ),
                null,
                null,
                null,
                "123456-A",
                0,
                null,
                true,
                null,
                stringRes(R.string.order_aborted_info),
            ),
        ) {}
    }
}

@Preview
@Composable
fun CreateCellOrderPreviewTickets() {
    MonInterTheme {
        CellOrderHistory(
            previewOrderCell.copy(
                statusInfos = null,
                orderSize = 0,
            ),
        ) {}
    }
}
