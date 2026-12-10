package com.onat.plailist.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.onat.plailist.ui.theme.AccentCrimson
import com.onat.plailist.ui.theme.AccentCyan
import com.onat.plailist.ui.theme.AccentViolet
import com.onat.plailist.ui.theme.CardSurface
import com.onat.plailist.ui.theme.ElevatedSurface
import com.onat.plailist.ui.theme.EmeraldNew
import com.onat.plailist.ui.theme.ObsidianBackground
import com.onat.plailist.ui.theme.YouTubeRed
import kotlinx.coroutines.launch

enum class OnboardingStep(
    val badge: String,
    val icon: ImageVector,
    val title: String,
    val text: String
) {
    STEP_1(
        badge = "STEP 1 • 7-DIMENSION DJ STUDIO",
        icon = Icons.Default.Tune,
        title = "Dial In Your Vibe, Skip the Typing",
        text = "No chat boxes or typing needed. Tap a Quick Vibe preset or mix your Mood, Genre, and dynamically filtered Subgenres right from the Studio dashboard."
    ),
    STEP_2(
        badge = "STEP 2 • TEMPO, RHYTHM & VARIANCE",
        icon = Icons.Default.Speed,
        title = "Control BPM, Groove & Discovery Depth",
        text = "Set your Tempo range (60–175 BPM), pick a Rhythm style and Lyrics Theme, then slide Discovery Variance from Chart Hits (0%) to Deep Cuts (100%)."
    ),
    STEP_3(
        badge = "STEP 3 • ON-DEVICE GEMINI NANO AI",
        icon = Icons.Default.AutoAwesome,
        title = "Synthesized Privately on Your Device",
        text = "PlaiList automatically crafts a rich DJ prompt from your choices and runs Google AI Edge & Neural Studio curation to sequence 15 cohesive tracks."
    ),
    STEP_4(
        badge = "STEP 4 • LIVE CHARTS & YOUTUBE MIXES",
        icon = Icons.Default.SmartDisplay,
        title = "Grounded in Live Trends, Ready to Play",
        text = "Our agent fetches live Apple Music RSS charts, iTunes new releases, and YouTube Trending Music—then builds a playable YouTube & YouTube Music mix in one tap."
    ),
    STEP_5(
        badge = "STEP 5 • SAVED MIXES & FRESH DROPS",
        icon = Icons.Default.NotificationsActive,
        title = "Build Your Mix Library & Stay Updated",
        text = "Save your favorite mixes to your local Room Library to replay or share anytime, and enable notifications to catch new preset vibes and weekly trending drops."
    )
}

@Composable
fun OnboardingDialog(
    onFinish: () -> Unit
) {
    val steps = OnboardingStep.entries
    val pagerState = rememberPagerState(pageCount = { steps.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == steps.lastIndex

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onFinish()
    }

    fun finishWithOptionalPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onFinish()
        }
    }

    Dialog(
        onDismissRequest = onFinish,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBackground)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = AccentCrimson,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "PLAIList",
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "STUDIO v2",
                            color = AccentCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(AccentCyan.copy(alpha = 0.14f))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    if (!isLastPage) {
                        Text(
                            text = "Skip",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .clickable { finishWithOptionalPermission() }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Paged Interactive Feature Cards
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { page ->
                    OnboardingStepContent(step = steps[page])
                }

                // Bottom Controls: Animated Page Dots + Primary CTA
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        steps.indices.forEach { dotIndex ->
                            val selected = dotIndex == pagerState.currentPage
                            val width by animateDpAsState(
                                targetValue = if (selected) 26.dp else 8.dp,
                                label = "dotWidth"
                            )
                            Box(
                                modifier = Modifier
                                    .width(width)
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) AccentCrimson else Color.White.copy(alpha = 0.2f)
                                    )
                                    .clickable {
                                        scope.launch { pagerState.animateScrollToPage(dotIndex) }
                                    }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .shadow(16.dp, RoundedCornerShape(16.dp), spotColor = AccentCrimson)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(AccentCrimson, Color(0xFFE01747))
                                )
                            )
                            .clickable {
                                if (isLastPage) {
                                    finishWithOptionalPermission()
                                } else {
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                }
                            },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isLastPage) "Start Mixing in Studio" else "Continue",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = if (isLastPage) {
                                Icons.Default.AutoAwesome
                            } else {
                                Icons.AutoMirrored.Filled.ArrowForward
                            },
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepContent(step: OnboardingStep) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Studio Visual Illustration Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(CardSurface)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.16f),
                            AccentCrimson.copy(alpha = 0.28f),
                            AccentViolet.copy(alpha = 0.18f)
                        )
                    ),
                    shape = RoundedCornerShape(26.dp)
                )
                .padding(20.dp)
        ) {
            when (step) {
                OnboardingStep.STEP_1 -> Step1MixerArtwork()
                OnboardingStep.STEP_2 -> Step2TempoVarianceArtwork()
                OnboardingStep.STEP_3 -> Step3OnDeviceAiArtwork()
                OnboardingStep.STEP_4 -> Step4LiveTrendsYouTubeArtwork()
                OnboardingStep.STEP_5 -> Step5LibraryAlertsArtwork()
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Step Badge
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(AccentCrimson.copy(alpha = 0.14f))
                .border(1.dp, AccentCrimson.copy(alpha = 0.35f), CircleShape)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = step.icon,
                contentDescription = null,
                tint = AccentCrimson,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = step.badge,
                color = AccentCrimson,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.0.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = step.title,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = step.text,
            color = Color.White.copy(alpha = 0.68f),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
    }
}

@Composable
private fun Step1MixerArtwork() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            AccentViolet.copy(alpha = 0.35f),
                            AccentCrimson.copy(alpha = 0.22f),
                            ElevatedSurface
                        )
                    )
                )
                .border(1.2.dp, AccentCrimson.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "QUICK VIBE PRESET",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(AccentCrimson)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "122 BPM",
                    color = AccentCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = null,
                    tint = AccentCrimson,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Late Night Drive",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Synthwave • Dream Pop • Electro Noir",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 11.sp
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "1. SELECT MOOD ATMOSPHERE",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PreviewPill(title = "Euphoric", active = true)
                PreviewPill(title = "Chill", active = true)
                PreviewPill(title = "Energetic", active = false)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "2. PICK GENRE & DYNAMIC SUBGENRES",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PreviewChip(title = "Electronic", color = AccentCrimson)
                PreviewChip(title = "Synthwave", color = AccentViolet)
                PreviewChip(title = "Dream Pop", color = AccentCyan)
            }
        }
    }
}

@Composable
private fun Step2TempoVarianceArtwork() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ElevatedSurface)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Tempo & BPM",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "122 BPM • Upbeat",
                    color = AccentCrimson,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.58f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(AccentCrimson)
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElevatedSurface)
                    .padding(10.dp)
            ) {
                Text(
                    text = "RHYTHM GROOVE",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Driving Pulse",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElevatedSurface)
                    .padding(10.dp)
            ) {
                Text(
                    text = "LYRICS THEME",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Nightlife",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ElevatedSurface)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "DISCOVERY VARIANCE",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "65% • High Discovery",
                    color = AccentCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(AccentCrimson, AccentViolet, AccentCyan)
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun Step3OnDeviceAiArtwork() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(ElevatedSurface)
                .border(
                    1.2.dp,
                    Brush.horizontalGradient(listOf(AccentCrimson, AccentViolet, AccentCyan)),
                    CircleShape
                )
                .padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = AccentCyan,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "GOOGLE AI EDGE • ON-DEVICE STUDIO",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black
            )
        }

        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .border(
                    2.dp,
                    Brush.linearGradient(listOf(AccentCrimson, AccentViolet, AccentCyan)),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.GraphicEq,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(34.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ElevatedSurface)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "AUTO-SYNTHESIZED DJ BRIEF",
                    color = AccentCyan,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = EmeraldNew,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "Private & Local",
                    color = EmeraldNew,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = "\"Curate 15 Euphoric + Chill Electronic tracks (Synthwave, Dream Pop) around 122 BPM...\"",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun Step4LiveTrendsYouTubeArtwork() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "LIVE INTERNET MUSIC TRENDS",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Black
        )

        SampleTrackRow("01", "Midnight City", "M83 • Hurry Up, We're Dreaming", "Top Chart", AccentCrimson)
        SampleTrackRow("02", "After Dark", "Mr.Kitty • Time", "Trending", AccentViolet)
        SampleTrackRow("03", "Nightcall", "Kavinsky • OutRun", "New Release", EmeraldNew)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AccentCrimson),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.SmartDisplay,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "YouTube & YouTube Music Mix",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun Step5LibraryAlertsArtwork() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.LibraryMusic,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Saved Mixes Library",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Room Local DB",
                color = AccentCyan,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AccentCyan.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }

        SampleTrackRow("01", "Neon Horizon Synthwave", "15 tracks • Euphoric • 122 BPM", "Saved", AccentCrimson)
        SampleTrackRow("02", "High-Octane Cardio Rush", "15 tracks • Workout • 142 BPM", "Saved", AccentViolet)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ElevatedSurface)
                .border(1.dp, AccentCrimson.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.NotificationsActive,
                contentDescription = null,
                tint = YouTubeRed,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = "Weekly Trending Drops Ready",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tap Start below to enable fresh vibe alerts",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun PreviewPill(title: String, active: Boolean) {
    Text(
        text = title,
        color = Color.White,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (active) AccentCrimson else ElevatedSurface)
            .padding(horizontal = 11.dp, vertical = 6.dp)
    )
}

@Composable
private fun PreviewChip(title: String, color: Color) {
    Text(
        text = title,
        color = Color.White,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(color.copy(alpha = 0.24f))
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(9.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable
private fun SampleTrackRow(
    num: String,
    title: String,
    artist: String,
    badge: String,
    badgeColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .background(ElevatedSurface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = num,
            color = AccentCrimson,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.width(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = artist,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = badge,
            color = badgeColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(CircleShape)
                .background(badgeColor.copy(alpha = 0.16f))
                .padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}
