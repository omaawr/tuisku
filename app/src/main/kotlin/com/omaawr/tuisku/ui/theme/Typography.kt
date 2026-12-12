/*
 * Tuisku, a silly notes app
 * Copyright (c) 2026 Omar
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.omaawr.tuisku.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.omaawr.tuisku.R

val defaultTypography = Typography()

fun getTypography(useGoogleFont: Boolean): Typography {
    val font =
        if (useGoogleFont) FontFamily(Font(resId = R.font.google_sans)) else FontFamily.Default

    return Typography(
        displayLarge = defaultTypography.displayLarge.copy(
            fontFamily = font,
        ),
        displayMedium = defaultTypography.displayMedium.copy(
            fontFamily = font,
        ),
        displaySmall = defaultTypography.displaySmall.copy(
            fontFamily = font,
        ),
        headlineLarge = defaultTypography.headlineLarge.copy(
            fontFamily = font,
        ),
        headlineMedium = defaultTypography.headlineMedium.copy(
            fontFamily = font
        ),
        headlineSmall = defaultTypography.headlineSmall.copy(
            fontFamily = font
        ),
        titleLarge = defaultTypography.titleLarge.copy(
            fontFamily = font
        ),
        titleMedium = defaultTypography.titleMedium.copy(
            fontFamily = font
        ),
        titleSmall = defaultTypography.titleSmall.copy(
            fontFamily = font
        ),
        bodyLarge = defaultTypography.bodyLarge.copy(
            fontFamily = font
        ),
        bodyMedium = defaultTypography.bodyMedium.copy(
            fontFamily = font
        ),
        bodySmall = defaultTypography.bodySmall.copy(
            fontFamily = font
        ),
        labelLarge = defaultTypography.labelLarge.copy(
            fontFamily = font
        ),
        labelMedium = defaultTypography.labelMedium.copy(
            fontFamily = font
        ),
        labelSmall = defaultTypography.labelSmall.copy(
            fontFamily = font
        )
    )
}