package com.intermarche.moninter.ui.product.productcell

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFontCondensed

// styleName: action/button/button-L
val actionButtonL = TextStyle(
    fontFamily = opensansFont,
    fontWeight = FontWeight.Bold,
    fontSize = 16.sp,
    lineHeight = 24.sp,
)

// styleName: tuile produit/LV-VF-MOMENT-12;
val moment = TextStyle(
    fontFamily = intermarcheFont,
    fontWeight = FontWeight.Bold,
    fontSize = 12.sp,
    lineHeight = 16.sp,
)
val price = TextStyle(
    fontSize = 24.sp,
    fontFamily = intermarcheFont,
    fontWeight = FontWeight.Bold,
    lineHeight = 24.sp,
)

val priceCart = TextStyle(
    fontSize = 16.sp,
    fontFamily = intermarcheFont,
    fontWeight = FontWeight.Bold,
    lineHeight = 16.sp,
)

// old_price  in figma

val oldPrice = TextStyle(
    fontFamily = intermarcheFont,
    fontSize = 12.sp,
    fontWeight = FontWeight.Bold,
    lineHeight = 16.sp,
)

val oldPriceCart = TextStyle(
    fontFamily = intermarcheFont,
    fontSize = 12.sp,
    fontWeight = FontWeight.Bold,
    lineHeight = 12.sp,
)

// price_by_unit in figma

val priceByUnit = TextStyle(
    fontFamily = intermarcheFont,
    fontSize = 12.sp,
    fontWeight = FontWeight.Normal,
    lineHeight = 16.sp,
)

val riBc12 = TextStyle(
    fontFamily = intermarcheFont,
    fontSize = 12.sp,
    fontWeight = FontWeight.Bold,
    lineHeight = 12.sp,
)

val riBc19 = TextStyle(
    fontFamily = intermarcheFont,
    fontSize = 19.sp,
    fontWeight = FontWeight.Bold,
    lineHeight = 22.8.sp,
)

val marque = TextStyle(
    fontFamily = opensansFont,
    fontSize = 14.sp,
    fontWeight = FontWeight.Bold,
    color = ItmColors.grey700,
    lineHeight = 16.sp,
)

val description = TextStyle(
    fontFamily = opensansFont,
    fontSize = 16.sp,
    fontWeight = FontWeight.Normal,
    color = ItmColors.defaultTextColor,
    lineHeight = 16.sp,
)

val conditionnement = TextStyle(
    fontFamily = opensansFont,
    fontSize = 14.sp,
    fontWeight = FontWeight.Normal,
    color = ItmColors.grey700,
    lineHeight = 16.sp,
)
val paysOrigine24 = TextStyle(
    fontFamily = opensansFontCondensed,
    fontSize = 24.sp,
    fontWeight = FontWeight.W300,
    color = ItmColors.grey300,
    lineHeight = 24.sp,
    letterSpacing = (-0.05).em,
)

val mkpR14 = TextStyle(
    fontFamily = opensansFont,
    fontSize = 14.sp,
    fontWeight = FontWeight.W400,
    lineHeight = 16.sp,
)
val mkpB14 = TextStyle(
    fontFamily = opensansFont,
    fontSize = 14.sp,
    fontWeight = FontWeight.W700,
    lineHeight = 16.sp,
)

val mkpR12 = TextStyle(
    fontFamily = opensansFont,
    fontSize = 12.sp,
    fontWeight = FontWeight.W400,
    lineHeight = 16.sp,
)
