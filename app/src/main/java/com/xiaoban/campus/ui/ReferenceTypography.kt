@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package com.xiaoban.campus.ui

import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.xiaoban.campus.R

/** Bundle one SC variable face so OEM themes cannot change the app's Chinese glyphs. */
val CampusFontFamily = FontFamily(
    *listOf(400, 500, 600, 700).map { weight ->
        Font(R.font.campus_sans_sc, weight = FontWeight(weight),
            variationSettings = FontVariation.Settings(FontVariation.weight(weight)))
    }.toTypedArray()
)

internal fun referenceTextStyle(size: TextUnit, height: TextUnit = TextUnit.Unspecified,
    weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = CampusFontFamily, fontSize = size, lineHeight = height,
    fontWeight = weight, letterSpacing = 0.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both)
)
