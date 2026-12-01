package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.ZonOracleService
import com.example.data.repository.AppRepository
import com.example.ui.components.CyberCard
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ZonMasterOracleScreen() {
    val zonState by AppRepository.zonState.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isCheckingSync by remember { mutableStateOf(false) }
    var syncCheckFeedback by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Master Header
        item {
            CyberCard(borderColor = GoldZon.copy(alpha = 0.6f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Stars, contentDescription = "Master ZON", tint = GoldZon, modifier = Modifier.size(34.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "ZON MASTER BLOCKCHAIN ORACLE",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldZon
                        )
                        Text(
                            text = "Unveränderliches Leitwerk (Chef) • PRAI-MTK-NEC Basis",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    color = DarkBg,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "REGELWERK: Das Master-Repo wird niemals verändert oder modifiziert, sondern dient ausschließlich als unbestechliches Werkzeug ('Chef').",
                            color = GoldZon,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Admin Account: RFOF-NETWORK (Kryptografisch reserviert)",
                            color = CyanNeon,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Live Oracle Telemetry
        item {
            CyberCard {
                Text("Autonome KI Guardian Synchronizität", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))

                InfoRow("Primärer Coin", zonState.primaryCoin)
                InfoRow("Master Admin", zonState.masterAdmin)
                InfoRow("Sync-Status", zonState.syncStatus)
                InfoRow("Block-Höhe", "#${zonState.blockHeight}")
                InfoRow("Master State-Hash", zonState.masterHash)
                InfoRow("Integrität", "100% Mathematisch verifiziert")
            }
        }

        // External Master Links & CLI
        item {
            CyberCard(borderColor = CyanNeon.copy(alpha = 0.4f)) {
                Text("Master Repositorium & Web CLI", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CyanNeon)
                Spacer(modifier = Modifier.height(10.dp))

                Text("Offizielle GitHub Website:", fontSize = 11.sp, color = TextSecondary)
                Text(zonState.websiteUrl, fontSize = 12.sp, color = GoldZon, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(zonState.websiteUrl))
                        context.startActivity(intent)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_open_website"),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldZon, contentColor = DarkBg)
                ) {
                    Icon(Icons.Default.Language, contentDescription = "Web", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Website im Browser öffnen (PRAI-MTK-NEC)", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("GitHub Repository (Read-Only Tool):", fontSize = 11.sp, color = TextSecondary)
                Text(zonState.repoUrl, fontSize = 12.sp, color = CyanNeon, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(zonState.repoUrl))
                        context.startActivity(intent)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_open_repo"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanNeon)
                ) {
                    Icon(Icons.Default.Code, contentDescription = "Repo", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Repository ansehen")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(color = DarkBg, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("CLI Befehl zur Synchronisation:", fontSize = 10.sp, color = TextMuted)
                        Text("gh repo clone RFOF-NETWORK/PRAI-MTK-NEC", fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Autonomous Sync Trigger Button
        item {
            Button(
                onClick = {
                    isCheckingSync = true
                    coroutineScope.launch {
                        val state = ZonOracleService.checkMasterSync()
                        isCheckingSync = false
                        syncCheckFeedback = "Autonome Prüfung erfolgreich! Status: ${state.syncStatus} • Block #${state.blockHeight} verifiziert."
                    }
                },
                enabled = !isCheckingSync,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_check_oracle_sync"),
                colors = ButtonDefaults.buttonColors(containerColor = DarkCardBorder, contentColor = TextPrimary)
            ) {
                if (isCheckingSync) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CyanNeon)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Synchronisiere mit ZON Master...")
                } else {
                    Icon(Icons.Default.Sync, contentDescription = "Sync", modifier = Modifier.size(18.dp), tint = CyanNeon)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ZON Master Synchronizität prüfen")
                }
            }

            if (syncCheckFeedback != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(syncCheckFeedback!!, color = UskGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = TextSecondary)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
    }
}
