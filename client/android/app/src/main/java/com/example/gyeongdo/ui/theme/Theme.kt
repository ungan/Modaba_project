package com.example.gyeongdo.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.example.gyeongdo.R

// Google Fonts Provider
val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

// Nanum Pen Script 폰트
val NanumPenScript = FontFamily(
    Font(googleFont = GoogleFont("Nanum Pen Script"), fontProvider = provider)
)

// 기본 Typography with custom font
val AppTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = NanumPenScript),
        displayMedium = displayMedium.copy(fontFamily = NanumPenScript),
        displaySmall = displaySmall.copy(fontFamily = NanumPenScript),
        headlineLarge = headlineLarge.copy(fontFamily = NanumPenScript),
        headlineMedium = headlineMedium.copy(fontFamily = NanumPenScript),
        headlineSmall = headlineSmall.copy(fontFamily = NanumPenScript),
        titleLarge = titleLarge.copy(fontFamily = NanumPenScript),
        titleMedium = titleMedium.copy(fontFamily = NanumPenScript),
        titleSmall = titleSmall.copy(fontFamily = NanumPenScript)
    )
}

@Composable
fun GyeongdoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> darkColorScheme()
        else -> lightColorScheme()
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
