package com.intermarche.moninter.ui.mkpSellerInfo

import android.graphics.drawable.LayerDrawable
import androidx.appcompat.widget.AppCompatRatingBar
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.BlendModeColorFilterCompat
import androidx.core.graphics.BlendModeCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.mkpSellerInfo.MkpSellerInfo
import com.intermarche.moninter.domain.mkpSellerInfo.ShippingMkpSellerInfo
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.mkpSellerInfo.MkpSellerInfoItemConst.NUMBER_OF_STARS
import com.intermarche.moninter.ui.mkpSellerInfo.MkpSellerInfoItemConst.SHIPPING_STORE_CODE
import com.skydoves.landscapist.CircularReveal
import timber.log.Timber

@Composable
fun MkpSellerInfoItem(
    mkpSellerInfo: MkpSellerInfo
) {
    val listState = rememberLazyListState()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState
    ) {

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .padding(top = 15.dp),
            ) {
                CardImgSeller(mkpSellerInfo, Modifier.align(Center))
            }

            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = mkpSellerInfo.name,
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                fontWeight = FontWeight.Bold,
                fontFamily = intermarcheFont,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = CenterVertically,
            ) {
                val rate = mkpSellerInfo.rate
                if (rate != null) {
                    RatingBarComposable(rating = rate.toFloat(), color = R.color.yellow900)
                    Text(
                        text = "($rate/5)",
                        fontSize = 16.sp,
                        fontFamily = opensansFont,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            mkpSellerInfo.evaluationsCount?.let {
                if (it > 0) {
                    SecondaryButton(
                        label = stringResource(
                            R.string.see_all_review_mkp_seller,
                            it.toString()
                        ),
                        onClick = {
                        },
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            mkpSellerInfo.shippingCountry?.let {
                Text(
                    text = buildAnnotatedString {
                        pushStyle(
                            SpanStyle(
                                color = Color.Black,
                                fontSize = 16.sp,
                                fontFamily = opensansFont
                            )
                        )
                        append(
                            stringResource(
                                R.string.mkp_seller_country_shipping,
                            )
                        )
                        pop()
                        pushStyle(
                            SpanStyle(
                                color = Color.Black,
                                fontSize = 16.sp,
                                fontFamily = opensansFont,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        append(" $it")
                    },
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            DividingLine()
        }
        var indexItem = 0
        if (mkpSellerInfo.shippingMkpSellerInfoList.isNotEmpty()) {
            indexItem += 1
            item {
                DropDownInfo(
                    title = stringResource(R.string.mkp_seller_shipping_title)
                ) {
                    DividingLine()
                    ShippingMethod(mkpSellerInfo.shippingMkpSellerInfoList)
                }
                DividingLine()
            }
        }
        mkpSellerInfo.description?.let {
            indexItem += 1
            item {
                DropDownInfo(
                    title = stringResource(R.string.mkp_seller_description),
                    content = {
                        DividingLine()
                        Text(
                            it,
                            fontFamily = opensansFont,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                )
                DividingLine()
            }
        }
        mkpSellerInfo.returnPolicy?.let {
            indexItem += 1
            item {
                DropDownInfo(
                    title = stringResource(R.string.mkp_seller_return_policy)
                ) {
                    DividingLine()
                    Text(
                        it,
                        fontFamily = opensansFont,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                DividingLine()
            }
        }
    }
}

@Composable
fun CardImgSeller(mkpSellerInfo: MkpSellerInfo, modifier: Modifier) {
    Box(
        modifier = Modifier
            .width(200.dp)
            .height(170.dp)
            .border(1.dp, ItmColors.grey200, RoundedCornerShape(8.dp))
            .then(modifier)
    ) {

        LoadImage(
            imageUrl = mkpSellerInfo.image,
            placeHolder = R.drawable.bg_product_placeholder,
            error = R.drawable.ic_product_error,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .align(Center),
            contentScale = ContentScale.Inside,
            circularReveal = CircularReveal(),
            previewPlaceHolder = R.drawable.ic_product_error
        )
    }
}

@Composable
fun DropDownInfo(
    title: String,
    content: @Composable () -> Unit,
) {
    var expanded by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable {
                    expanded = !expanded
                }
                .padding(16.dp),
            verticalAlignment = CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween

        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1.0f),
                fontSize = 16.sp,
                fontFamily = opensansFont
            )
            Icon(
                painter = painterResource(
                    id = if (expanded) R.drawable.ic_keyboard_arrow_up
                    else R.drawable.ic_keyboard_arrow_down
                ),
                contentDescription = "",
            )
        }

        AnimatedVisibility(expanded) {
            content()
        }
    }
}

@Composable
fun ShippingMethod(shippingMkpSellerInfoList: List<ShippingMkpSellerInfo>) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {

        shippingMkpSellerInfoList.forEach {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {

                Image(
                    painter = painterResource(
                        id =
                        if (it.code != SHIPPING_STORE_CODE) R.drawable.ic_mode_de_livraison
                        else R.drawable.ic_magasin
                    ),
                    contentDescription = "",
                    modifier = Modifier
                        .width(24.dp)
                        .height(24.dp)
                )
                Text(
                    text = it.label,
                    fontSize = 14.sp,
                    fontFamily = opensansFont,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                )
            }
        }
    }
}

@Composable
fun DividingLine(thickness: Dp = 1.dp) {
    Divider(
        color = ItmColors.grey300,
        modifier = Modifier
            .fillMaxWidth(),
        thickness = thickness
    )
}

@Suppress("TooGenericExceptionCaught")
@Composable
fun RatingBarComposable(rating: Float, color: Int?) {
    AndroidView(factory = { context ->
        AppCompatRatingBar(context, null, android.R.attr.ratingBarStyleSmall).apply {
            setIsIndicator(true)
            this.rating = rating
            if (color != null) {
                try {
                    (progressDrawable as LayerDrawable).getDrawable(2)
                        .colorFilter =
                        BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                            ContextCompat.getColor(context, color),
                            BlendModeCompat.SRC_ATOP
                        )
                } catch (e: Throwable) {
                    Timber.e("failed to set color ")
                }
            }
            numStars = NUMBER_OF_STARS
        }
    })
}

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun MkpSellerInfoItemPreview() {

    val shippingList = listOf(
        ShippingMkpSellerInfo("3", "Livraison au pied du domicile"),
        ShippingMkpSellerInfo("4", "Livraison dans la pièce de votre choix"),
        ShippingMkpSellerInfo("5", "Standard"),
        ShippingMkpSellerInfo("RETPDV", "En magasin")
    )

    val mkpSellerInfoPreview = MkpSellerInfo(
        image = "R.drawable.banner",
        name = "Nouveaux Marchand",
        rate = 3.5,
        evaluationsCount = 234,
        shippingCountry = "FRA",
        description = "Lorem Ipsum is simply dummy text of the printing and typesetting industry. " +
            "Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, " +
            "when an unknown printer took a galley of type and scrambled it to make a type " +
            "specimen book. It has survived not only five centuries, but also " +
            "the leap into electronic typesetting, remaining essentially unchanged. " +
            "It was popularised in the 1960s with the release of Letraset sheets " +
            "containing Lorem Ipsum passages, and more recently with desktop " +
            "publishing software like Aldus PageMaker including versions of Lorem Ipsum.",
        returnPolicy = "No return policy",
        shippingMkpSellerInfoList = shippingList
    )

    MkpSellerInfoItem(mkpSellerInfoPreview)
}

object MkpSellerInfoItemConst {
    const val NUMBER_OF_STARS = 5
    const val SHIPPING_STORE_CODE = "RETPDV"
}
