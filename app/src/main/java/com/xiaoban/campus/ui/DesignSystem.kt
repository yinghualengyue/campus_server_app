package com.xiaoban.campus.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Teal = Color(0xFF098A88)
val TealDark = Color(0xFF075A68)
val TealPale = Color(0xFFE7F4EF)
val BluePale = Color(0xFFEDF3F7)
val Amber = Color(0xFFE98A14)
val AmberPale = Color(0xFFFFF3DD)
val Ink = Color(0xFF0D253D)
val Muted = Color(0xFF81909F)
val Line = Color(0xFFE4EBE7)
val Canvas = Color(0xFFF7FAF9)

private val palette = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = TealPale,
    onPrimaryContainer = TealDark,
    secondary = TealDark,
    onSecondary = Color.White,
    secondaryContainer = BluePale,
    onSecondaryContainer = Ink,
    tertiary = Amber,
    onTertiary = Color.White,
    tertiaryContainer = AmberPale,
    onTertiaryContainer = Amber,
    background = Canvas,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = TealPale,
    surfaceDim = Line,
    surfaceBright = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Canvas,
    surfaceContainer = Canvas,
    surfaceContainerHigh = TealPale,
    surfaceContainerHighest = Line,
    onSurfaceVariant = Muted,
    outline = Line
)

private val type = Typography(
    displayLarge = referenceTextStyle(40.sp, 48.sp, FontWeight.SemiBold),
    displayMedium = referenceTextStyle(36.sp, 44.sp, FontWeight.Bold),
    displaySmall = referenceTextStyle(32.sp, 40.sp, FontWeight.Bold),
    headlineLarge = referenceTextStyle(28.sp, 36.sp, FontWeight.Bold),
    headlineMedium = referenceTextStyle(24.sp, 32.sp, FontWeight.Bold),
    headlineSmall = referenceTextStyle(22.sp, 28.sp, FontWeight.Bold),
    titleLarge = referenceTextStyle(20.sp, 26.sp, FontWeight.Bold),
    titleMedium = referenceTextStyle(16.sp, 22.sp, FontWeight.SemiBold),
    titleSmall = referenceTextStyle(14.sp, 20.sp, FontWeight.SemiBold),
    bodyLarge = referenceTextStyle(16.sp, 24.sp),
    bodyMedium = referenceTextStyle(14.sp, 20.sp),
    bodySmall = referenceTextStyle(12.sp, 16.sp).copy(color = Muted),
    labelLarge = referenceTextStyle(14.sp, 20.sp, FontWeight.SemiBold),
    labelMedium = referenceTextStyle(12.sp, 16.sp, FontWeight.Medium),
    labelSmall = referenceTextStyle(10.sp, 14.sp, FontWeight.Medium)
)

@Composable
fun XiaoBanTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = palette, typography = type) {
        CompositionLocalProvider(LocalContentColor provides Ink,
            LocalTextStyle provides referenceTextStyle(14.sp).copy(color = Ink), content = content)
    }
}

@Composable
fun WhiteCard(modifier: Modifier = Modifier.fillMaxWidth(), content: @Composable () -> Unit) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = null,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) { content() }
}

@Composable
fun Pill(label: String, tint: Color = Teal, background: Color = TealPale, modifier: Modifier = Modifier, leadingIcon: ImageVector? = null) {
    Surface(modifier = modifier, shape = CircleShape, color = background) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            if(leadingIcon != null) { Icon(leadingIcon, null, Modifier.size(12.dp), tint = tint); Spacer(Modifier.width(3.dp)) }
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = tint, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun SectionHeading(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Muted)
    }
}

@Composable
fun DemoNote(modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth().background(BluePale, RoundedCornerShape(12.dp)).padding(10.dp)) {
        Text("开发测试版本 · 请勿在测试内容中填写敏感信息", style = MaterialTheme.typography.bodyMedium, color = TealDark)
    }
}
