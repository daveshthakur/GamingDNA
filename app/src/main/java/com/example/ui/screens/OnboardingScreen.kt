package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Currencies
import com.example.data.model.Currency
import com.example.data.model.GamingDnaProfile
import com.example.ui.components.CurrencySelectorChip
import com.example.ui.components.CurrencySelectorDialog
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberButton
import com.example.ui.components.GlitchText
import com.example.ui.components.ParallaxCyberCard
import com.example.ui.components.ScanlineOverlay
import com.example.ui.theme.CyberBorderSubtle
import com.example.ui.theme.CyberCardSurface
import com.example.ui.theme.CyberDarkSurface
import com.example.ui.theme.CyberElectricPurple
import com.example.ui.theme.CyberNeonCyan
import com.example.ui.theme.CyberNeonLime
import com.example.ui.theme.CyberSynthPink
import com.example.ui.theme.CyberVoidBlack
import com.example.ui.theme.CyberWarningAmber
import com.example.ui.theme.PlayStationBlue
import com.example.ui.theme.PlayStationCyan
import com.example.ui.theme.SteamAccent
import com.example.ui.theme.SteamBlue
import com.example.ui.theme.SteamNavy
import com.example.ui.theme.TextDisabled
import com.example.ui.theme.TextHighEmphasis
import com.example.ui.theme.TextMediumEmphasis
import com.example.ui.viewmodel.AiAnalysisState
import com.example.ui.viewmodel.GamingDnaViewModel
import com.example.util.SecuritySanitizer
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    viewModel: GamingDnaViewModel,
    onOnboardingFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentProfile by viewModel.profile.collectAsState()
    val aiState by viewModel.aiAnalysisState.collectAsState()
    val currency by viewModel.selectedCurrency.collectAsState()
    var showCurrencyDialog by remember { mutableStateOf(false) }

    var step by remember { mutableIntStateOf(1) }

    // Onboarding form state
    var gamerTag by remember { mutableStateOf(currentProfile.gamerTag) }
    var selectedPlatform by remember { mutableStateOf(currentProfile.primaryPlatform) }
    val selectedGenres = remember { mutableStateListOf<String>().apply { addAll(currentProfile.favoriteGenres) } }
    var selectedPlaystyle by remember { mutableStateOf(currentProfile.playstyle) }
    var weeklyHours by remember { mutableIntStateOf(currentProfile.hoursPerWeek) }
    var selectedBudget by remember { mutableStateOf(currentProfile.budgetPreference) }

    if (showCurrencyDialog) {
        CurrencySelectorDialog(
            selectedCurrency = currency,
            onSelectCurrency = { viewModel.setCurrency(it) },
            onDismiss = { showCurrencyDialog = false }
        )
    }

    // Intercept back key to navigate steps backwards
    BackHandler(enabled = step > 1) {
        step -= 1
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CyberVoidBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("onboarding_screen")
    ) {
        ScanlineOverlay(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 1) {
                    IconButton(
                        onClick = { step -= 1 },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = CyberNeonCyan
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(36.dp))
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "NEURAL CALIBRATION",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = CyberNeonCyan
                    )
                    Text(
                        text = "PHASE 0$step OF 03",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = TextMediumEmphasis
                    )
                }

                Text(
                    text = "SKIP",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDisabled
                    ),
                    modifier = Modifier
                        .clickable {
                            viewModel.completeOnboarding()
                            onOnboardingFinished()
                        }
                        .padding(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress bar
            LinearProgressIndicator(
                progress = { step / 3f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = CyberNeonCyan,
                trackColor = CyberBorderSubtle
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Animated Step Pages
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                                slideOutHorizontally { width -> -width } + fadeOut()
                            )
                        } else {
                            (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(
                                slideOutHorizontally { width -> width } + fadeOut()
                            )
                        }
                    },
                    label = "onboarding_step_transition"
                ) { currentStep ->
                    when (currentStep) {
                        1 -> OnboardingStepIdentity(
                            gamerTag = gamerTag,
                            onGamerTagChange = { gamerTag = SecuritySanitizer.sanitizeGamerTag(it) },
                            selectedPlatform = selectedPlatform,
                            onPlatformSelect = { selectedPlatform = it }
                        )
                        2 -> OnboardingStepGenres(
                            selectedGenres = selectedGenres,
                            onToggleGenre = { genre ->
                                if (selectedGenres.contains(genre)) {
                                    if (selectedGenres.size > 1) selectedGenres.remove(genre)
                                } else {
                                    selectedGenres.add(genre)
                                }
                            }
                        )
                        3 -> OnboardingStepPlaystyle(
                            selectedPlaystyle = selectedPlaystyle,
                            onPlaystyleSelect = { selectedPlaystyle = it },
                            weeklyHours = weeklyHours,
                            onWeeklyHoursChange = { weeklyHours = it },
                            selectedBudget = selectedBudget,
                            onBudgetSelect = { selectedBudget = it },
                            selectedCurrency = currency,
                            onOpenCurrencyDialog = { showCurrencyDialog = true }
                        )
                    }
                }
            }

            // Bottom Navigation Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step < 3) {
                    CyberButton(
                        text = "NEXT PHASE →",
                        onClick = { step += 1 },
                        primaryColor = CyberNeonCyan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_next_button")
                    )
                } else {
                    val isLoading = aiState is AiAnalysisState.Loading
                    CyberButton(
                        text = if (isLoading) "INITIALIZING NEURAL DNA..." else "INITIALIZE GAMING DNA",
                        onClick = {
                            val updatedProfile = currentProfile.copy(
                                gamerTag = gamerTag,
                                primaryPlatform = selectedPlatform,
                                favoriteGenres = selectedGenres.toList(),
                                playstyle = selectedPlaystyle,
                                hoursPerWeek = weeklyHours,
                                budgetPreference = selectedBudget,
                                hasCompletedOnboarding = true
                            )
                            viewModel.updateProfile(updatedProfile)
                            viewModel.runAiDnaAnalysis()
                            onOnboardingFinished()
                        },
                        primaryColor = CyberNeonLime,
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_finish_button"),
                        icon = {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = CyberNeonLime,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = CyberNeonLime,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * Step 1: GamerTag & Platform Ecosystem
 */
@Composable
private fun OnboardingStepIdentity(
    gamerTag: String,
    onGamerTagChange: (String) -> Unit,
    selectedPlatform: String,
    onPlatformSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column {
            GlitchText(
                text = "IDENTIFY YOUR GAMING DNA",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Establish your player handle and preferred hardware ecosystem to align direct store deals.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMediumEmphasis
            )
        }

        // Gamer Tag Input
        Column {
            Text(
                text = "GAMER TAG / CALLSIGN",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CyberNeonCyan
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = gamerTag,
                onValueChange = onGamerTagChange,
                placeholder = { Text("e.g. CyberValkyrie_88", color = TextDisabled) },
                leadingIcon = {
                    Icon(Icons.Default.Fingerprint, contentDescription = null, tint = CyberNeonCyan)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_gamertag_input"),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberNeonCyan,
                    unfocusedBorderColor = CyberBorderSubtle,
                    focusedTextColor = TextHighEmphasis,
                    unfocusedTextColor = TextHighEmphasis,
                    cursorColor = CyberNeonCyan,
                    focusedContainerColor = CyberCardSurface,
                    unfocusedContainerColor = CyberCardSurface
                ),
                singleLine = true
            )
        }

        // Platform Cards
        Column {
            Text(
                text = "PRIMARY GAMING PLATFORMS",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CyberNeonCyan
            )
            Spacer(modifier = Modifier.height(10.dp))

            PlatformOptionCard(
                title = "PC & PlayStation (Hybrid)",
                subtitle = "Steam seasonal bargains + PlayStation HDR exclusive mastery",
                isSelected = selectedPlatform == "PC & PlayStation",
                accentColor = CyberElectricPurple,
                onClick = { onPlatformSelect("PC & PlayStation") }
            )

            Spacer(modifier = Modifier.height(10.dp))

            PlatformOptionCard(
                title = "PC Only (Steam Store)",
                subtitle = "High framerate, mod support, Steam Summer & Winter sale cycles",
                isSelected = selectedPlatform == "PC (Steam)",
                accentColor = SteamAccent,
                onClick = { onPlatformSelect("PC (Steam)") }
            )

            Spacer(modifier = Modifier.height(10.dp))

            PlatformOptionCard(
                title = "PlayStation (PS5 & PS4)",
                subtitle = "DualSense adaptive haptics, PS Plus double discounts & Critics' Choice",
                isSelected = selectedPlatform == "PlayStation (PS5/PS4)",
                accentColor = PlayStationCyan,
                onClick = { onPlatformSelect("PlayStation (PS5/PS4)") }
            )
        }
    }
}

@Composable
private fun PlatformOptionCard(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp),
        color = if (isSelected) accentColor.copy(alpha = 0.18f) else CyberDarkSurface,
        border = BorderStroke(
            if (isSelected) 1.5.dp else 1.dp,
            if (isSelected) accentColor else CyberBorderSubtle
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isSelected) accentColor.copy(alpha = 0.3f) else CyberCardSurface,
                border = BorderStroke(1.dp, if (isSelected) accentColor else CyberBorderSubtle),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isSelected) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                    } else {
                        Icon(Icons.Default.SportsEsports, contentDescription = null, tint = TextDisabled, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isSelected) TextHighEmphasis else TextMediumEmphasis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = TextDisabled
                )
            }
        }
    }
}

/**
 * Step 2: Favorite Genres & Mood Tags
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingStepGenres(
    selectedGenres: List<String>,
    onToggleGenre: (String) -> Unit
) {
    val genreCatalog = listOf(
        "Souls-like",
        "Cyberpunk RPG",
        "Tactical Action",
        "Roguelike",
        "Open World",
        "Mecha / Sci-Fi",
        "CRPG / Turn-Based",
        "Horror",
        "Competitive Shooter",
        "Co-op PvE",
        "Indie Masterpiece",
        "Hack & Slash",
        "Stealth Action",
        "JRPG / Story-Rich"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            GlitchText(
                text = "TARGET GENRES & THEMES",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Select all genres that ignite your passion. The AI recommendation algorithm calibrates directly against your selections.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMediumEmphasis
            )
        }

        Surface(
            color = CyberCardSurface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CyberBorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ACTIVE SELECTIONS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberNeonCyan
                    )
                    Text(
                        text = "${selectedGenres.size} SELECTED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = CyberNeonLime
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    genreCatalog.forEach { genre ->
                        val isSelected = selectedGenres.contains(genre)
                        FilterChip(
                            selected = isSelected,
                            onClick = { onToggleGenre(genre) },
                            label = {
                                Text(
                                    text = genre,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberNeonCyan.copy(alpha = 0.25f),
                                selectedLabelColor = CyberNeonCyan,
                                containerColor = CyberDarkSurface,
                                labelColor = TextMediumEmphasis
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) CyberNeonCyan else CyberBorderSubtle
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Step 3: Playstyle, Playtime & Budget Sensitivity
 */
@Composable
private fun OnboardingStepPlaystyle(
    selectedPlaystyle: String,
    onPlaystyleSelect: (String) -> Unit,
    weeklyHours: Int,
    onWeeklyHoursChange: (Int) -> Unit,
    selectedBudget: String,
    onBudgetSelect: (String) -> Unit,
    selectedCurrency: Currency,
    onOpenCurrencyDialog: () -> Unit
) {
    val playstyles = listOf(
        "High Challenge & Reflexes" to "Boss choreography, unforgiving parry timing, mechanical perfection",
        "Story-Driven & Cinematic" to "Deep narrative consequence, rich dialogue, atmospheric worldbuilding",
        "Tactical Squad & Co-op" to "Team coordination, synergies, role optimization, PvE progression",
        "Open World Completionist" to "Vast exploration, secret hunting, build crafting, limitless freedom"
    )

    val budgetOptions = listOf(
        "Target 50%+ Historical Sale Drops",
        "Aggressive Bargain Hunter (<$20 All-Time Lows)",
        "Day 1 Full Price Buyer (Premium Releases)"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column {
            GlitchText(
                text = "PLAYSTYLE & BUDGET LOGIC",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tunes the 'Buy Now vs Wait' predictive algorithm to your exact financial cadence.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMediumEmphasis
            )
        }

        // Playstyle Selection
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "PRIMARY PLAYSTYLE MOTIVATION",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CyberNeonCyan
            )

            playstyles.forEach { (styleTitle, styleDesc) ->
                val isSelected = selectedPlaystyle == styleTitle
                Surface(
                    onClick = { onPlaystyleSelect(styleTitle) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) CyberElectricPurple.copy(alpha = 0.2f) else CyberDarkSurface,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) CyberElectricPurple else CyberBorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = styleTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected) CyberNeonCyan else TextHighEmphasis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = styleDesc,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = TextDisabled
                        )
                    }
                }
            }
        }

        // Weekly Playtime Slider
        Surface(
            color = CyberCardSurface,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, CyberBorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "WEEKLY PLAYTIME CAPACITY",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextHighEmphasis
                    )
                    Text(
                        text = "$weeklyHours HOURS / WEEK",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = CyberNeonLime
                    )
                }

                Slider(
                    value = weeklyHours.toFloat(),
                    onValueChange = { onWeeklyHoursChange(it.roundToInt()) },
                    valueRange = 2f..50f,
                    colors = SliderDefaults.colors(
                        thumbColor = CyberNeonLime,
                        activeTrackColor = CyberNeonLime,
                        inactiveTrackColor = CyberBorderSubtle
                    )
                )
            }
        }

        // Budget Preference
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "PRICE TRACKER PURCHASE SENSITIVITY",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CyberNeonCyan
            )

            budgetOptions.forEach { opt ->
                val isSelected = selectedBudget == opt
                Surface(
                    onClick = { onBudgetSelect(opt) },
                    shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                    color = if (isSelected) CyberNeonCyan.copy(alpha = 0.15f) else CyberDarkSurface,
                    border = BorderStroke(1.dp, if (isSelected) CyberNeonCyan else CyberBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (isSelected) CyberNeonCyan else Color.Transparent,
                            border = BorderStroke(1.dp, CyberNeonCyan),
                            modifier = Modifier.size(16.dp)
                        ) {
                            if (isSelected) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = CyberVoidBlack,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isSelected) TextHighEmphasis else TextMediumEmphasis
                        )
                    }
                }
            }
        }

        // Preferred Store Currency
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "STORE PRICING CURRENCY",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CyberNeonCyan
            )

            Surface(
                onClick = onOpenCurrencyDialog,
                shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                color = CyberDarkSurface,
                border = BorderStroke(1.dp, CyberNeonCyan.copy(alpha = 0.8f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_currency_selector")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = selectedCurrency.flag, fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "${selectedCurrency.name} (${selectedCurrency.code} ${selectedCurrency.symbol.trim()})",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = CyberNeonCyan
                            )
                            Text(
                                text = if (selectedCurrency.code == "INR") "India Pricing Active (₹) • Live Converted" else "Real-time store conversion active",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = TextMediumEmphasis
                            )
                        }
                    }

                    CurrencySelectorChip(
                        selectedCurrency = selectedCurrency,
                        onClick = onOpenCurrencyDialog
                    )
                }
            }
        }
    }
}
