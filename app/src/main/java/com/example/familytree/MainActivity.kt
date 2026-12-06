package com.example.familytree

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** নতুন থিম: "বনসবুজ" — গাঢ় সবুজ প্রধান রং, হালকা ক্রিম/গাঢ় সবুজাভ কালো ব্যাকগ্রাউন্ড */
private val LightColors = lightColorScheme(
    primary = Color(0xFF1B6B5A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCDEBDD),
    onPrimaryContainer = Color(0xFF00201A),
    secondary = Color(0xFF8A6A2F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF6E3BC),
    onSecondaryContainer = Color(0xFF2B1D00),
    tertiary = Color(0xFF3F6B8C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCFE5F8),
    onTertiaryContainer = Color(0xFF001E31),
    background = Color(0xFFFBF8F1),
    onBackground = Color(0xFF1C1B17),
    surface = Color(0xFFFBF8F1),
    onSurface = Color(0xFF1C1B17),
    surfaceVariant = Color(0xFFE6E3D6),
    onSurfaceVariant = Color(0xFF49473E),
    surfaceTint = Color(0xFF1B6B5A),
    outline = Color(0xFF7A776C),
    outlineVariant = Color(0xFFCAC7B9),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7FD6B8),
    onPrimary = Color(0xFF00382C),
    primaryContainer = Color(0xFF0F5142),
    onPrimaryContainer = Color(0xFFCDEBDD),
    secondary = Color(0xFFE2C58A),
    onSecondary = Color(0xFF45300A),
    secondaryContainer = Color(0xFF5F4A1B),
    onSecondaryContainer = Color(0xFFF6E3BC),
    tertiary = Color(0xFF9FCAEB),
    onTertiary = Color(0xFF003350),
    tertiaryContainer = Color(0xFF204B69),
    onTertiaryContainer = Color(0xFFCFE5F8),
    background = Color(0xFF0E1511),
    onBackground = Color(0xFFE1E8E3),
    surface = Color(0xFF0E1511),
    onSurface = Color(0xFFE1E8E3),
    surfaceVariant = Color(0xFF3B4A43),
    onSurfaceVariant = Color(0xFFBFC9C2),
    surfaceTint = Color(0xFF7FD6B8),
    outline = Color(0xFF85948C),
    outlineVariant = Color(0xFF3B4A43),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

class MainActivity : ComponentActivity() {
    private val viewModel: FamilyViewModel by viewModels()
    private val settings by lazy { AppSettings(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val dark = when (settings.theme) {
                "day" -> false
                "night" -> true
                else -> isSystemInDarkTheme()
            }
            MaterialTheme(
                colorScheme = if (dark) DarkColors else LightColors,
                shapes = AppShapes
            ) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    FamilyTreeScreen(viewModel, settings)
                }
            }
        }
    }
}
