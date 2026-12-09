package com.strengthlogz.mobile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun StrengthLogzTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StrengthDarkColorScheme,
        typography = GlassTypography,
        content = content
    )
}
