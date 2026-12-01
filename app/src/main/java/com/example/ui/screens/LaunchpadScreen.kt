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
import com.example.data.model.DeployedToken
import com.example.data.model.TokenChain
import com.example.data.model.UskRating
import com.example.data.remote.GeminiService
import com.example.data.repository.AppRepository
import com.example.ui.components.ChainBadge
import com.example.ui.components.CyberCard
import com.example.ui.components.UskBadge
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun LaunchpadScreen(onNavigateToDex: () -> Unit) {
    val deployedTokens by AppRepository.deployedTokens.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var tokenName by remember { mutableStateOf("") }
    var tokenSymbol by remember { mutableStateOf("") }
    var selectedChain by remember { mutableStateOf(TokenChain.ETHEREUM) }
    var initialSupply by remember { mutableStateOf("1000000") }
    var tokenDescription by remember { mutableStateOf("") }

    var isDeploying by remember { mutableStateOf(false) }
    var deployError by remember { mutableStateOf<String?>(null) }
    var deploySuccessNotice by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Launchpad Header
        item {
            CyberCard(borderColor = CyanNeon.copy(alpha = 0.5f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.RocketLaunch, contentDescription = "Launchpad", tint = CyanNeon, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "MULTI-CHAIN TOKEN LAUNCHPAD",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanNeon
                        )
                        Text(
                            text = "Deploy in Ethereum, Solana & TON • Automatische Launch-DEX Notierung",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Deploy Form
        item {
            CyberCard(borderColor = Web3Purple.copy(alpha = 0.5f)) {
                Text(
                    text = "Neuen Token konfigurieren & launchen",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Jeder Token durchläuft vor dem Deployment die ZON USK-Ethikprüfung.",
                    fontSize = 11.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Chain Selector
                Text("Ziel-Blockchain auswählen:", fontSize = 12.sp, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TokenChain.values().forEach { chain ->
                        FilterChip(
                            selected = selectedChain == chain,
                            onClick = { selectedChain = chain },
                            label = { Text(chain.displayName.split(" ").first(), fontSize = 11.sp) },
                            modifier = Modifier.testTag("chip_chain_${chain.name}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = tokenName,
                    onValueChange = { tokenName = it; deployError = null },
                    label = { Text("Token Name (z.B. CyberShield)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_token_name"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanNeon,
                        unfocusedBorderColor = DarkCardBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = tokenSymbol,
                        onValueChange = { tokenSymbol = it.uppercase(); deployError = null },
                        label = { Text("Symbol (z.B. CSHLD)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_token_symbol"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    OutlinedTextField(
                        value = initialSupply,
                        onValueChange = { initialSupply = it },
                        label = { Text("Total Supply") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = tokenDescription,
                    onValueChange = { tokenDescription = it },
                    label = { Text("Projektbeschreibung & Verwendungszweck") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanNeon,
                        unfocusedBorderColor = DarkCardBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                if (deployError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "FEHLER: $deployError",
                        color = UskRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (deploySuccessNotice != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = deploySuccessNotice!!,
                        color = UskGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (tokenName.isBlank() || tokenSymbol.isBlank()) {
                            deployError = "Bitte Token Name und Symbol eingeben."
                            return@Button
                        }

                        isDeploying = true
                        deployError = null
                        deploySuccessNotice = null

                        coroutineScope.launch {
                            // 1. Mandatory USK Audit
                            val (rating, _, verdict) = GeminiService.auditUskCompliance(
                                contentDescription = "Token Launch: Name: $tokenName, Symbol: $tokenSymbol, Info: $tokenDescription",
                                mediaType = "TOKEN_METADATA"
                            )

                            if (!rating.isAllowed) {
                                isDeploying = false
                                deployError = "Deployment abgebrochen! USK Null-Toleranz Verstoß: $verdict (USK 18+ oder pervers). Token-Metadaten wurden verworfen."
                                return@launch
                            }

                            // 2. Deploy Token
                            val supplyNum = initialSupply.toDoubleOrNull() ?: 1000000.0
                            val deployed = AppRepository.deployNewToken(
                                name = tokenName,
                                symbol = tokenSymbol,
                                chain = selectedChain,
                                supply = supplyNum,
                                description = tokenDescription,
                                uskRating = rating
                            )

                            isDeploying = false
                            deploySuccessNotice = "Erfolgreich gelauncht! ${deployed.name} (${deployed.symbol}) auf ${deployed.chain.displayName} deployed und im Launch-DEX gelistet!"
                            tokenName = ""
                            tokenSymbol = ""
                            tokenDescription = ""
                        }
                    },
                    enabled = !isDeploying,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_deploy_token"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanNeon,
                        contentColor = DarkBg
                    )
                ) {
                    if (isDeploying) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = DarkBg)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Guardian auditiert & deployt...")
                    } else {
                        Icon(Icons.Default.CloudUpload, contentDescription = "Deploy", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Token auf ${selectedChain.displayName.split(" ").first()} deployen")
                    }
                }
            }
        }

        // Deployed Tokens Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Gelaunchte Tokens & Anfänger Launch-DEX",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                TextButton(onClick = onNavigateToDex) {
                    Text("Im DEX handeln →", color = GoldZon, fontSize = 12.sp)
                }
            }
        }

        items(deployedTokens, key = { it.id }) { token ->
            CyberCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(token.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(token.symbol, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = CyanNeon)
                        }
                        Text(
                            text = "Supply: %,.0f • $${token.currentPriceUsd}".format(token.totalSupply),
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        ChainBadge(chain = token.chain)
                        Spacer(modifier = Modifier.height(4.dp))
                        UskBadge(rating = token.uskRating)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Contract: ${token.contractAddress}",
                    fontSize = 10.sp,
                    color = TextMuted
                )

                if (token.description.isNotBlank()) {
                    Text(
                        text = token.description,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Explorer: ${token.chain.explorerName}",
                        fontSize = 10.sp,
                        color = GoldZon
                    )
                    Button(
                        onClick = onNavigateToDex,
                        modifier = Modifier.height(32.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkCardBorder, contentColor = TextPrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Handeln", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
