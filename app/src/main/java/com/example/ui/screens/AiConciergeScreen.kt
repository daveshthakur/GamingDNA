package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.AiChatMessage
import com.example.data.model.WebSourceCitation
import com.example.ui.components.CyberBadge
import com.example.ui.components.GlitchText
import com.example.ui.theme.CyberBorderSubtle
import com.example.ui.theme.CyberCardSurface
import com.example.ui.theme.CyberDarkSurface
import com.example.ui.theme.CyberElectricPurple
import com.example.ui.theme.CyberGlitchRed
import com.example.ui.theme.CyberNeonCyan
import com.example.ui.theme.CyberNeonLime
import com.example.ui.theme.CyberSynthPink
import com.example.ui.theme.CyberVoidBlack
import com.example.ui.theme.CyberWarningAmber
import com.example.ui.theme.PlayStationBlue
import com.example.ui.theme.SteamBlue
import com.example.ui.theme.SteamNavy
import com.example.ui.theme.TextDisabled
import com.example.ui.theme.TextHighEmphasis
import com.example.ui.theme.TextMediumEmphasis
import com.example.ui.viewmodel.GamingDnaViewModel
import com.example.util.AudioRecorderHelper

@Composable
fun AiConciergeScreen(
    viewModel: GamingDnaViewModel,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.aiChatMessages.collectAsState()
    val isLoading by viewModel.isChatLoading.collectAsState()
    val isTranscribing by viewModel.isAudioTranscribing.collectAsState()
    val transcriptionError by viewModel.transcriptionError.collectAsState()
    val profile by viewModel.profile.collectAsState()
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val context = LocalContext.current

    // Audio recorder helper
    val audioRecorder = remember { AudioRecorderHelper(context) }
    var isRecordingAudio by remember { mutableStateOf(false) }

    // Clean up recorder on leave
    DisposableEffect(Unit) {
        onDispose {
            if (audioRecorder.isRecording) {
                audioRecorder.cancelRecording()
            }
        }
    }

    // Permission launcher for RECORD_AUDIO
    val recordPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val file = audioRecorder.startRecording()
            if (file != null) {
                isRecordingAudio = true
            } else {
                Toast.makeText(context, "Could not initialize microphone", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Microphone permission is required for voice transcription", Toast.LENGTH_LONG).show()
        }
    }

    val quickPrompts = listOf(
        "When is the next Steam Seasonal Sale?",
        "Is Elden Ring at all-time low price?",
        "Find top PS5 RPG deals right now",
        "Upcoming major PC releases this season",
        "Compare Cyberpunk 2077 Steam vs PS Store price"
    )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("ai_concierge_screen")
            .padding(horizontal = 16.dp)
            .imePadding()
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // HUD Header with Google Search Grounding badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = CyberNeonCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    GlitchText(
                        text = "DNA-CORE AI",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    )
                }
                Text(
                    text = "SEARCH LIVE DEALS IN-APP // NO GOOGLING REQUIRED",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberNeonCyan
                )
            }

            // Search Grounding Live Indicator Badge
            Surface(
                color = CyberNeonLime.copy(alpha = 0.15f),
                shape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
                border = BorderStroke(1.dp, CyberNeonLime),
                modifier = Modifier.testTag("search_grounding_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = CyberNeonLime,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "GOOGLE SEARCH ON",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp
                        ),
                        color = CyberNeonLime
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Suggestion Search Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(quickPrompts) { prompt ->
                Surface(
                    onClick = { viewModel.sendAiChatMessage(prompt) },
                    shape = RoundedCornerShape(16.dp),
                    color = CyberDarkSurface,
                    border = BorderStroke(1.dp, CyberBorderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = CyberSynthPink,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = TextHighEmphasis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Chat Message List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatMessageBubble(
                    message = msg,
                    onOpenUrl = { url ->
                        com.example.util.SecuritySanitizer.openSecureExternalUrl(context, url)
                    }
                )
            }

            if (isLoading) {
                item {
                    Surface(
                        color = CyberDarkSurface,
                        shape = CutCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomEnd = 12.dp),
                        border = BorderStroke(1.dp, CyberNeonCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = CyberNeonCyan,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Grounding query via Google Search...",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberNeonCyan
                            )
                        }
                    }
                }
            }
        }

        // Active Voice Recording Panel or Transcribing Indicator
        AnimatedVisibility(visible = isRecordingAudio) {
            Surface(
                color = CyberGlitchRed.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, CyberGlitchRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .testTag("audio_recording_panel")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(CyberGlitchRed)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = CyberGlitchRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "RECORDING SPEECH (MIC ACTIVE)...",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            color = CyberGlitchRed
                        )
                    }

                    Row {
                        // Cancel button
                        IconButton(
                            onClick = {
                                audioRecorder.cancelRecording()
                                isRecordingAudio = false
                            },
                            modifier = Modifier.size(32.dp).testTag("ai_recording_cancel_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cancel",
                                tint = TextDisabled,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // Stop & Transcribe button
                        Surface(
                            onClick = {
                                val recordedFile = audioRecorder.stopRecording()
                                isRecordingAudio = false
                                if (recordedFile != null) {
                                    viewModel.transcribeAudio(recordedFile) { transcribed ->
                                        inputText = transcribed
                                    }
                                }
                            },
                            shape = RoundedCornerShape(6.dp),
                            color = CyberGlitchRed,
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("ai_recording_stop_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stop,
                                    contentDescription = "Stop & Transcribe",
                                    tint = CyberVoidBlack,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "DONE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    color = CyberVoidBlack
                                )
                            }
                        }
                    }
                }
            }
        }

        // Transcribing Progress Indicator
        AnimatedVisibility(visible = isTranscribing) {
            Surface(
                color = CyberSynthPink.copy(alpha = 0.15f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CyberSynthPink),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = CyberSynthPink,
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Transcribing voice via gemini-3.5-transcribe...",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberSynthPink
                    )
                }
            }
        }

        // Transcription Error Banner
        transcriptionError?.let { err ->
            Surface(
                color = CyberWarningAmber.copy(alpha = 0.15f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, CyberWarningAmber),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberWarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { viewModel.clearTranscriptionError() },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = CyberWarningAmber, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        // Input Field & Action Buttons Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Text Input Box
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = {
                    Text(
                        "Search games, prices, sales or speak...",
                        color = TextDisabled,
                        fontSize = 13.sp
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberNeonCyan,
                    unfocusedBorderColor = CyberBorderSubtle,
                    focusedTextColor = TextHighEmphasis,
                    unfocusedTextColor = TextHighEmphasis,
                    cursorColor = CyberNeonCyan,
                    focusedContainerColor = CyberCardSurface,
                    unfocusedContainerColor = CyberCardSurface
                ),
                maxLines = 3
            )

            Spacer(modifier = Modifier.width(6.dp))

            // Microphone Voice Input Button
            Surface(
                onClick = {
                    val permissionCheck = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    )
                    if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
                        if (!isRecordingAudio) {
                            val file = audioRecorder.startRecording()
                            if (file != null) {
                                isRecordingAudio = true
                            }
                        } else {
                            val recordedFile = audioRecorder.stopRecording()
                            isRecordingAudio = false
                            if (recordedFile != null) {
                                viewModel.transcribeAudio(recordedFile) { transcribed ->
                                    inputText = transcribed
                                }
                            }
                        }
                    } else {
                        recordPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                shape = RoundedCornerShape(10.dp),
                color = if (isRecordingAudio) CyberGlitchRed else CyberDarkSurface,
                border = BorderStroke(1.dp, if (isRecordingAudio) CyberGlitchRed else CyberSynthPink),
                modifier = Modifier
                    .size(46.dp)
                    .testTag("ai_mic_record_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isRecordingAudio) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = "Voice Input",
                        tint = if (isRecordingAudio) CyberVoidBlack else CyberSynthPink,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Send Prompt Button
            Surface(
                onClick = {
                    if (inputText.isNotBlank() && !isLoading) {
                        val text = inputText
                        inputText = ""
                        viewModel.sendAiChatMessage(text)
                    }
                },
                enabled = inputText.isNotBlank() && !isLoading,
                shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                color = if (inputText.isNotBlank() && !isLoading) CyberNeonCyan else CyberDarkSurface,
                border = BorderStroke(1.dp, if (inputText.isNotBlank()) CyberNeonCyan else CyberBorderSubtle),
                modifier = Modifier
                    .size(46.dp)
                    .testTag("ai_chat_send_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = if (inputText.isNotBlank()) CyberVoidBlack else TextDisabled,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatMessageBubble(
    message: AiChatMessage,
    onOpenUrl: (String) -> Unit
) {
    val isUser = message.isFromUser

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (isUser) CyberElectricPurple.copy(alpha = 0.25f) else CyberDarkSurface,
            shape = CutCornerShape(
                topStart = 12.dp,
                topEnd = 12.dp,
                bottomStart = if (isUser) 12.dp else 2.dp,
                bottomEnd = if (isUser) 2.dp else 12.dp
            ),
            border = BorderStroke(
                1.dp,
                if (isUser) CyberElectricPurple.copy(alpha = 0.7f) else CyberBorderSubtle
            ),
            modifier = Modifier.widthIn(max = 330.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Header badge inside bubble
                if (!isUser) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DNA-CORE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            ),
                            color = CyberNeonCyan
                        )

                        // Google Grounding Tag
                        Surface(
                            color = CyberNeonLime.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, CyberNeonLime.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "GOOGLE GROUNDED",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = CyberNeonLime,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                } else if (message.isAudioTranscribed) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = null,
                            tint = CyberSynthPink,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "TRANSCRIBED VOICE",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                            color = CyberSynthPink
                        )
                    }
                }

                // Main Message Text
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = TextHighEmphasis
                )

                // Search Queries used by Google Search Grounding
                if (!isUser && message.searchQueries.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CyberVoidBlack.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = CyberNeonLime,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "SEARCH QUERIES EXECUTED:",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = CyberNeonLime
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        message.searchQueries.take(3).forEach { query ->
                            Text(
                                text = "• \"$query\"",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = TextMediumEmphasis
                            )
                        }
                    }
                }

                // Verified Web Sources from Google Grounding
                if (!isUser && message.sources.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "WEB SOURCES:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = CyberNeonCyan
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(message.sources.take(4)) { src ->
                            Surface(
                                onClick = { onOpenUrl(src.url) },
                                shape = RoundedCornerShape(4.dp),
                                color = CyberVoidBlack,
                                border = BorderStroke(1.dp, CyberNeonCyan.copy(alpha = 0.4f)),
                                modifier = Modifier.testTag("grounding_source_${src.title.hashCode()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Language,
                                        contentDescription = null,
                                        tint = CyberNeonCyan,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = src.title,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = TextHighEmphasis,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.widthIn(max = 120.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Icon(
                                        imageVector = Icons.Default.OpenInNew,
                                        contentDescription = null,
                                        tint = TextDisabled,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Detect official Steam & PlayStation store links in message
                if (!isUser) {
                    val steamMatches = "https://store\\.steampowered\\.com/[^\\s)]+".toRegex().findAll(message.text).toList()
                    val psMatches = "https://store\\.playstation\\.com/[^\\s)]+".toRegex().findAll(message.text).toList()

                    if (steamMatches.isNotEmpty() || psMatches.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            steamMatches.take(1).forEach { match ->
                                Surface(
                                    onClick = { onOpenUrl(match.value) },
                                    shape = RoundedCornerShape(4.dp),
                                    color = SteamNavy,
                                    border = BorderStroke(1.dp, SteamBlue)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.OpenInNew, contentDescription = null, tint = SteamBlue, modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("STEAM STORE", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = SteamBlue)
                                    }
                                }
                            }

                            psMatches.take(1).forEach { match ->
                                Surface(
                                    onClick = { onOpenUrl(match.value) },
                                    shape = RoundedCornerShape(4.dp),
                                    color = PlayStationBlue,
                                    border = BorderStroke(1.dp, CyberNeonCyan)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.OpenInNew, contentDescription = null, tint = TextHighEmphasis, modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("PS STORE", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = TextHighEmphasis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
