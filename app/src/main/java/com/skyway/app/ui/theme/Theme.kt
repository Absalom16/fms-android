package com.skyway.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SkyWayColorScheme = lightColorScheme(
    primary          = Brand600,
    onPrimary        = Brand50,
    primaryContainer = Brand100,
    secondary        = Slate700,
    background       = Slate50,
    surface          = Brand50,
    onBackground     = Slate900,
    onSurface        = Slate900,
    surfaceVariant   = Slate100,
    outline          = Slate200,
    error            = Red500,
)

val SkyWayShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small      = RoundedCornerShape(12.dp),
    medium     = RoundedCornerShape(16.dp),
    large      = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

val SkyWayTypography = Typography(
    displayLarge  = TextStyle(fontWeight = FontWeight.Black,   fontSize = 32.sp, lineHeight = 40.sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold,    fontSize = 24.sp, lineHeight = 32.sp),
    headlineMedium= TextStyle(fontWeight = FontWeight.Bold,    fontSize = 20.sp, lineHeight = 28.sp),
    titleLarge    = TextStyle(fontWeight = FontWeight.SemiBold,fontSize = 18.sp, lineHeight = 26.sp),
    titleMedium   = TextStyle(fontWeight = FontWeight.SemiBold,fontSize = 16.sp, lineHeight = 24.sp),
    bodyLarge     = TextStyle(fontWeight = FontWeight.Normal,  fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium    = TextStyle(fontWeight = FontWeight.Normal,  fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall     = TextStyle(fontWeight = FontWeight.Normal,  fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge    = TextStyle(fontWeight = FontWeight.SemiBold,fontSize = 14.sp),
    labelMedium   = TextStyle(fontWeight = FontWeight.SemiBold,fontSize = 12.sp),
    labelSmall    = TextStyle(fontWeight = FontWeight.Medium,  fontSize = 11.sp),
)

@Composable
fun SkyWayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SkyWayColorScheme,
        shapes      = SkyWayShapes,
        typography  = SkyWayTypography,
        content     = content
    )
}
