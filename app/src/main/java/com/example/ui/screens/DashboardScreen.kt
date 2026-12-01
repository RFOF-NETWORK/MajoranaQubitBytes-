package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.data.model.UskComplianceRecord
import com.example.data.model.UskRating
import com.example.data.remote.GeminiService
import com.example.data.repository.AppRepository
import com.example.ui.components.CyberCard
import com.example.ui.components.UskBadge
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun DashboardScreen() {
    val complianceRecords by AppRepository.complianceRecords.collectAsState()
    val tokenPool by AppRepository.tokenPool.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var testInput by remember { mutableStateOf("") }
    var selectedMediaType by remember { mutableStateOf("IMAGE") }
    var isAuditing by remember { mutableStateOf(false) }
    var latestAuditResult by remember { mutableStateOf<String?>(null) }

    val safeCount = complianceRecords.count { it.isCompliant }
    val quarantinedCount = complianceRecords.count { it.isQuarantined }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            CyberCard(borderColor = CyanNeon.copy(alpha = 0.5f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "Shield",
                        tint = CyanNeon,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "AI GUARDIAN COMPLIANCE DASHBOARD",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanNeon
                        )
                        Text(
                            text = "Kontinuierliche Echtzeit-Überwachung nach USK Richtlinien",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Zero-Tolerance Notice
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = UskRed.copy(alpha = 0.15f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = "Zero Tolerance",
                            tint = UskRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "NULL-TOLERANZ: Perverse oder USK ab 18 Inhalte werden automatisch und unwiderruflich aus dem gesamten System gelöscht.",
                            color = UskRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Live Counters
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    color = DarkCard,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Verifizierte Medien", fontSize = 11.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("$safeCount", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = UskGreen)
                        Text("100% Ethisch konform", fontSize = 10.sp, color = TextMuted)
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    color = DarkCard,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Quarantäne / Gelöscht", fontSize = 11.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("$quarantinedCount", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = UskRed)
                        Text("Sofortige Purge-Aktion", fontSize = 10.sp, color = TextMuted)
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    color = DarkCard,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Freie AI-Audits", fontSize = 11.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${tokenPool.freeOpsExecuted}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = GoldZon)
                        Text("Kostenlos für User", fontSize = 10.sp, color = TextMuted)
                    }
                }
            }
        }

        // Interactive Audit Sandbox
        item {
            CyberCard(borderColor = Web3Purple.copy(alpha = 0.5f)) {
                Text(
                    text = "Live USK-Prüfstand (Audio & Bild)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Prüfe Medien oder Metadaten mit dem neuronalen AI Guardian auf Konformität.",
                    fontSize = 11.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedMediaType == "IMAGE",
                        onClick = { selectedMediaType = "IMAGE" },
                        label = { Text("Bild / Grafik") }
                    )
                    FilterChip(
                        selected = selectedMediaType == "AUDIO",
                        onClick = { selectedMediaType = "AUDIO" },
                        label = { Text("Audio / Sprache") }
                    )
                    FilterChip(
                        selected = selectedMediaType == "TOKEN_METADATA",
                        onClick = { selectedMediaType = "TOKEN_METADATA" },
                        label = { Text("Token Metadaten") }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = testInput,
                    onValueChange = { testInput = it },
                    placeholder = { Text("Medienbeschreibung oder Audio-Prompt zur Prüfung eingeben...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("audit_input_field"),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanNeon,
                        unfocusedBorderColor = DarkCardBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (testInput.isNotBlank()) {
                            isAuditing = true
                            coroutineScope.launch {
                                val (rating, score, verdict) = GeminiService.auditUskCompliance(
                                    contentDescription = testInput,
                                    mediaType = selectedMediaType
                                )
                                isAuditing = false
                                latestAuditResult = verdict

                                val isQuarantined = !rating.isAllowed
                                val record = UskComplianceRecord(
                                    id = "AUD-" + UUID.randomUUID().toString().take(6).uppercase(),
                                    title = if (testInput.length > 25) testInput.take(25) + "..." else testInput,
                                    mediaType = selectedMediaType,
                                    uskRating = rating,
                                    isCompliant = rating.isAllowed,
                                    complianceScore = score,
                                    auditHash = "0x" + UUID.randomUUID().toString().replace("-", "").take(16).uppercase(),
                                    details = verdict,
                                    flaggedReason = if (isQuarantined) "Verstoß gegen USK Jugendschutz" else null,
                                    isQuarantined = isQuarantined
                                )
                                AppRepository.addComplianceAudit(record)
                                testInput = ""
                            }
                        }
                    },
                    enabled = !isAuditing && testInput.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_audit_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanNeon,
                        contentColor = DarkBg
                    )
                ) {
                    if (isAuditing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = DarkBg)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Guardian scannt...")
                    } else {
                        Icon(Icons.Default.Security, contentDescription = "Scan", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Jetzt auf USK-Konformität prüfen (Kostenlos)")
                    }
                }

                if (latestAuditResult != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Ergebnis: $latestAuditResult",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Real-time Audit Ledger Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Echtzeit-Überwachungsstream",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "${complianceRecords.size} Einträge",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        // List of compliance records
        items(complianceRecords, key = { it.id }) { record ->
            CyberCard(
                borderColor = if (record.isQuarantined) UskRed.copy(alpha = 0.6f) else DarkCardBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (record.mediaType) {
                                "AUDIO" -> Icons.Default.VolumeUp
                                "TOKEN_METADATA" -> Icons.Default.Token
                                else -> Icons.Default.Image
                            },
                            contentDescription = record.mediaType,
                            tint = if (record.isQuarantined) UskRed else CyanNeon,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = record.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextPrimary
                        )
                    }
                    UskBadge(rating = record.uskRating)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = record.details,
                    fontSize = 12.sp,
                    color = if (record.isQuarantined) UskRed else TextSecondary
                )

                if (record.isQuarantined) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "STATUS: SYSTEM-PURGED • Nicht mehr öffentlich abrufbar.",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = UskRed
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Hash: ${record.auditHash}",
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                    Text(
                        text = "Score: ${record.complianceScore}/100",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (record.complianceScore >= 70) UskGreen else UskRed
                    )
                }
            }
        }
    }
}
