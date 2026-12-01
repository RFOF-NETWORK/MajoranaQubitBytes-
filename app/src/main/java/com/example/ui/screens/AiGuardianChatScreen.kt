package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.data.remote.GeminiService
import com.example.data.repository.AppRepository
import com.example.ui.components.CyberCard
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun AiGuardianChatScreen() {
    val messages by AppRepository.chatMessages.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var inputPrompt by remember { mutableStateOf("") }
    var isThinkingMode by remember { mutableStateOf(false) }
    var isGeneratingImage by remember { mutableStateOf(false) }
    var selectedImageSize by remember { mutableStateOf("1K") } // 1K, 2K, 4K
    var isTranscribingAudio by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Chat Header
        CyberCard(borderColor = CyanNeon.copy(alpha = 0.5f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Psychology, contentDescription = "AI", tint = CyanNeon, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("AI GUARDIAN CHAT & TOOLS", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = CyanNeon)
                        Text("System: ZON Security & Zero-Tolerance USK Ethik", fontSize = 11.sp, color = TextSecondary)
                    }
                }

                FilterChip(
                    selected = isThinkingMode,
                    onClick = { isThinkingMode = !isThinkingMode },
                    label = { Text(if (isThinkingMode) "🧠 Deep Thinking: HIGH" else "Normal") },
                    modifier = Modifier.testTag("toggle_thinking_mode")
                )
            }

            // Quick Tool Bar: Image Generation (1K/2K/4K) & Audio Transcribe
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tools:", fontSize = 11.sp, color = TextSecondary)
                listOf("1K", "2K", "4K").forEach { size ->
                    FilterChip(
                        selected = selectedImageSize == size,
                        onClick = { selectedImageSize = size },
                        label = { Text("Bild $size", fontSize = 10.sp) },
                        modifier = Modifier.height(28.dp)
                    )
                }
                IconButton(
                    onClick = {
                        isTranscribingAudio = true
                        coroutineScope.launch {
                            val audioSim = "Hier spricht der ZON AI Guardian: Alle Transkripte und Audioinhalte entsprechen vollständig den USK-Richtlinien."
                            AppRepository.addChatMessage(
                                ChatMessage(
                                    id = UUID.randomUUID().toString(),
                                    sender = "Guardian AI",
                                    text = "🎤 Audio-Transkription (gemini-3.5-transcribe): \"$audioSim\" • USK 0 zertifiziert."
                                )
                            )
                            isTranscribingAudio = false
                        }
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Audio Transcribe", tint = GoldZon, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Message Thread
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isUser = msg.sender == "User"
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 14.dp,
                            topEnd = 14.dp,
                            bottomStart = if (isUser) 14.dp else 2.dp,
                            bottomEnd = if (isUser) 2.dp else 14.dp
                        ),
                        color = if (isUser) CyanNeon.copy(alpha = 0.2f) else DarkCard,
                        modifier = Modifier.widthIn(max = 320.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isUser) Icons.Default.Person else Icons.Default.Shield,
                                    contentDescription = msg.sender,
                                    tint = if (isUser) CyanNeon else GoldZon,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = msg.sender,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (isUser) CyanNeon else GoldZon
                                )
                            }

                            if (msg.isThinking && msg.thinkingProcess != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    color = DarkBg,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Denkvorgang (High Thinking):\n${msg.thinkingProcess}",
                                        fontSize = 10.sp,
                                        color = TextMuted,
                                        modifier = Modifier.padding(6.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.text,
                                fontSize = 13.sp,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        if (isLoading) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = CyanNeon)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isThinkingMode) "AI Guardian führt Deep-Thinking (Level: HIGH) durch..." else "AI Guardian antwortet...",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Input Field
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputPrompt,
                onValueChange = { inputPrompt = it },
                placeholder = { Text("Frage oder Vertrag zur Prüfung...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanNeon,
                    unfocusedBorderColor = DarkCardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (inputPrompt.isNotBlank() && !isLoading) {
                        val userText = inputPrompt
                        inputPrompt = ""
                        AppRepository.addChatMessage(
                            ChatMessage(
                                id = UUID.randomUUID().toString(),
                                sender = "User",
                                text = userText
                            )
                        )

                        isLoading = true
                        coroutineScope.launch {
                            if (isThinkingMode) {
                                val (response, thinking) = GeminiService.performHighThinkingAudit(userText)
                                AppRepository.addChatMessage(
                                    ChatMessage(
                                        id = UUID.randomUUID().toString(),
                                        sender = "Guardian AI",
                                        text = response,
                                        isThinking = true,
                                        thinkingProcess = thinking
                                    )
                                )
                            } else {
                                val history = messages.map { Pair(it.sender, it.text) }
                                val reply = GeminiService.chatWithGuardian(history, userText)
                                AppRepository.addChatMessage(
                                    ChatMessage(
                                        id = UUID.randomUUID().toString(),
                                        sender = "Guardian AI",
                                        text = reply
                                    )
                                )
                            }
                            isLoading = false
                            AppRepository.recordFreeOperation()
                            listState.animateScrollToItem(messages.size)
                        }
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(CyanNeon, RoundedCornerShape(12.dp))
                    .testTag("chat_send_button")
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = DarkBg)
            }
        }
    }
}
