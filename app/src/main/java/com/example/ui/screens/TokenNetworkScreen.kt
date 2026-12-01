package com.example.ui.screens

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AppRepository
import com.example.ui.components.CyberCard
import com.example.ui.theme.*

@Composable
fun TokenNetworkScreen() {
    val tokenPool by AppRepository.tokenPool.collectAsState()
    val wallet by AppRepository.wallet.collectAsState()
    var recycleTestNotice by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title Header
        item {
            CyberCard(borderColor = CyanNeon.copy(alpha = 0.5f)) {
                Text(
                    text = "LLM TOKENISIERUNGS-NETZWERK",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyanNeon
                )
                Text(
                    text = "Zirkuläre Ökonomie: Start bei 0 • Dynamische Schöpfung • 100% Recycling",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Im gesamten ZON Netzwerk sind KI-Audits, Schutzfunktionen, Simulationen und Chat kostenlos. Verbrauchte Token fließen direkt in den zirkulären Vault zurück.",
                    fontSize = 12.sp,
                    color = TextPrimary
                )
            }
        }

        // Live Circular Metrics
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.TrendingUp, contentDescription = "Minted", tint = CyanNeon, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Erschaffene Token", fontSize = 11.sp, color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "%,.1f".format(tokenPool.totalMinted),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanNeon
                        )
                        Text("Startete bei 0", fontSize = 10.sp, color = TextMuted)
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    color = DarkCard,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Autorenew, contentDescription = "Recycled", tint = GoldZon, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Recycelter Vault", fontSize = 11.sp, color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "%,.1f".format(tokenPool.recycledVault),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldZon
                        )
                        Text("Rückfluss nach Nutzung", fontSize = 10.sp, color = TextMuted)
                    }
                }
            }
        }

        // Token Circular Mechanics Explanation
        item {
            CyberCard(borderColor = GoldZon.copy(alpha = 0.4f)) {
                Text(
                    text = "Zirkulärer Token-Kreislauf (Closed Loop)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldZon
                )
                Spacer(modifier = Modifier.height(10.dp))

                StepRow(step = "1", title = "Zero-Start Generierung", desc = "Das Netzwerk startete bei null Tokens. Jede Interaktion, jeder KI-Node erzeugt dynamisch Validierungs-Token.")
                Spacer(modifier = Modifier.height(8.dp))
                StepRow(step = "2", title = "Kostenfreie In-App Nutzung", desc = "Audits, USK-Checks und Chat kosten keine Gebühren. Null Gas für interne Prozesse.")
                Spacer(modifier = Modifier.height(8.dp))
                StepRow(step = "3", title = "Automatischer Rückfluss (Recycle)", desc = "Werden Token für Gas oder On-Chain Trades eingesetzt, verbrennen sie nicht ins Nichts, sondern fließen in den Community Vault zurück.")
            }
        }

        // Interactive Token Actions
        item {
            CyberCard(borderColor = Web3Purple.copy(alpha = 0.5f)) {
                Text(
                    text = "Netzwerk-Interaktion testen",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            AppRepository.recordFreeOperation()
                            recycleTestNotice = "+1.5 Token durch KI-Aktivität generiert!"
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_mint_token"),
                        colors = ButtonDefaults.buttonColors(containerColor = CyanNeon, contentColor = DarkBg)
                    ) {
                        Text("Freie KI-Aktivität")
                    }

                    OutlinedButton(
                        onClick = {
                            AppRepository.recycleSpentTokens(5.0)
                            recycleTestNotice = "5.0 Token erfolgreich in den Vault recycelt!"
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_recycle_test"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldZon)
                    ) {
                        Text("5 Token recyceln")
                    }
                }

                if (recycleTestNotice != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = recycleTestNotice!!,
                        color = UskGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Live Network Parameters
        item {
            CyberCard {
                Text("Netzwerk-Statusdaten", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                ParamRow("Zirkulierende Menge", "%,.1f ZON-LLM".format(tokenPool.circulating))
                ParamRow("Freie Operationen ausgeführt", "${tokenPool.freeOpsExecuted}")
                ParamRow("Netzwerk-Schwierigkeit", "${tokenPool.mintDifficulty}x")
                ParamRow("Gas-Modell", tokenPool.gasStatus)
            }
        }
    }
}

@Composable
private fun StepRow(step: String, title: String, desc: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(GoldZon.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(step, color = GoldZon, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
            Text(desc, fontSize = 11.sp, color = TextSecondary)
        }
    }
}

@Composable
private fun ParamRow(label: String, value: String) {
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
