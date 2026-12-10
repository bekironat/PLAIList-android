package com.onat.plailist.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HeartBroken
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.onat.plailist.model.LyricsTheme
import com.onat.plailist.model.PlaylistGenre
import com.onat.plailist.model.PlaylistMood

private val PlaiListDarkColorScheme = darkColorScheme(
    primary = AccentCrimson,
    secondary = AccentViolet,
    tertiary = AccentCyan,
    background = ObsidianBackground,
    surface = CardSurface,
    surfaceVariant = ElevatedSurface,
    onPrimary = TextPrimary,
    onSecondary = TextPrimary,
    onTertiary = ObsidianBackground,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

@Composable
fun PlaiListTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PlaiListDarkColorScheme,
        content = content
    )
}

val PlaylistMood.iconVector: ImageVector
    get() = when (this) {
        PlaylistMood.EUPHORIC -> Icons.Default.AutoAwesome
        PlaylistMood.CHILL -> Icons.Default.Air
        PlaylistMood.ENERGETIC -> Icons.Default.Bolt
        PlaylistMood.MELANCHOLIC -> Icons.Default.Cloud
        PlaylistMood.FOCUS -> Icons.Default.CenterFocusStrong
        PlaylistMood.ROMANTIC -> Icons.Default.Favorite
        PlaylistMood.DARK -> Icons.Default.NightsStay
        PlaylistMood.NOSTALGIC -> Icons.Default.Album
        PlaylistMood.WORKOUT -> Icons.Default.LocalFireDepartment
        PlaylistMood.FEEL_GOOD -> Icons.Default.WbSunny
    }

val PlaylistGenre.iconVector: ImageVector
    get() = when (this) {
        PlaylistGenre.POP -> Icons.Default.Star
        PlaylistGenre.ROCK -> Icons.Default.ElectricBolt
        PlaylistGenre.ELECTRONIC -> Icons.Default.GraphicEq
        PlaylistGenre.HIP_HOP -> Icons.Default.Mic
        PlaylistGenre.RNB -> Icons.Default.QueueMusic
        PlaylistGenre.INDIE -> Icons.Default.Eco
        PlaylistGenre.METAL -> Icons.Default.Bolt
        PlaylistGenre.JAZZ -> Icons.Default.Piano
        PlaylistGenre.LATIN -> Icons.Default.LocalFireDepartment
        PlaylistGenre.KPOP -> Icons.Default.AutoAwesome
        PlaylistGenre.CLASSICAL -> Icons.Default.LibraryMusic
        PlaylistGenre.COUNTRY -> Icons.Default.WbSunny
    }

val LyricsTheme.iconVector: ImageVector
    get() = when (this) {
        LyricsTheme.LOVE -> Icons.Default.FavoriteBorder
        LyricsTheme.HEARTBREAK -> Icons.Default.HeartBroken
        LyricsTheme.HUSTLE -> Icons.Default.Shield
        LyricsTheme.NIGHTLIFE -> Icons.Default.LocalBar
        LyricsTheme.STORYTELLING -> Icons.Default.MenuBook
        LyricsTheme.WANDERLUST -> Icons.Default.FlightTakeoff
        LyricsTheme.EMPOWERMENT -> Icons.Default.AutoAwesome
        LyricsTheme.INSTRUMENTAL -> Icons.Default.GraphicEq
    }

fun presetIconVector(presetId: String): ImageVector = when (presetId) {
    "late_night_drive" -> Icons.Default.DirectionsCar
    "cardio_rush" -> Icons.Default.DirectionsRun
    "sunday_espresso" -> Icons.Default.Coffee
    "golden_hour_indie" -> Icons.Default.WbTwilight
    "deep_focus_flow" -> Icons.Default.Psychology
    else -> Icons.Default.MusicNote
}
