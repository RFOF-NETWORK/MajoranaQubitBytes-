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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AppRepository
import com.example.ui.components.CyberCard
import com.example.ui.theme.*

@Composable
fun DexScreen() {
    var selectedTab by remember { mutableStateOf(0) } // 0: DEX Swap, 1: Staking, 2: Mining
    var isLaunchDexMode by remember { mutableStateOf(false) }

    // DEX Swap State
    val wallet by AppRepository.wallet.collectAsState()
    val deployedTokens by AppRepository.deployedTokens.collectAsState()

    var fromToken by remember { mutableStateOf("ZON") }
    var toToken by remember { mutableStateOf("ETH") }
    var swapAmount by remember { mutableStateOf("50") }
    var swapTxResult by remember { mutableStateOf<String?>(null) }

    // Staking State
    val stakedAmount by AppRepository.stakedZon.collectAsState()
    val earnedRewards by AppRepository.earnedRewards.collectAsState()
    var stakeInput by remember { mutableStateOf("100") }
    var stakeNotice by remember { mutableStateOf<String?>(null) }

    // Mining State
    val isMining by AppRepository.isMining.collectAsState()
    val hashrate by AppRepository.miningHashrate.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tab Selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("DEX Swap & Launch-DEX") },
                    modifier = Modifier.testTag("tab_dex_swap")
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("Staking (18.5% APY)") },
                    modifier = Modifier.testTag("tab_staking")
                )
                FilterChip(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    label = { Text("AI Node Mining") },
                    modifier = Modifier.testTag("tab_mining")
                )
            }
        }

        when (selectedTab) {
            0 -> {
                // DEX SWAP TAB
                item {
                    CyberCard(borderColor = CyanNeon.copy(alpha = 0.5f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isLaunchDexMode) "LAUNCH-DEX (Anfänger Tokens)" else "PRIMÄR-DEX (Alle Kryptowährungen)",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLaunchDexMode) GoldZon else CyanNeon
                                )
                                Text(
                                    text = "Dezentraler Multi-Chain Swap • ETH, SOL, TON & ZON",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }

                            FilterChip(
                                selected = isLaunchDexMode,
                                onClick = {
                                    isLaunchDexMode = !isLaunchDexMode
                                    if (isLaunchDexMode) {
                                        toToken = deployedTokens.firstOrNull { it.chain.name != "ZON" }?.symbol ?: "ECOG"
                                    } else {
                                        toToken = "ETH"
                                    }
                                },
                                label = { Text(if (isLaunchDexMode) "★ Launch-DEX" else "Standard DEX", fontSize = 11.sp) },
                                modifier = Modifier.testTag("toggle_launch_dex")
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // From Token Box
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Du zahlst", fontSize = 11.sp, color = TextSecondary)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = swapAmount,
                                        onValueChange = { swapAmount = it },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color.Transparent,
                                            unfocusedBorderColor = Color.Transparent,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        )
                                    )
                                    Text(
                                        text = fromToken,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = GoldZon
                                    )
                                }
                                Text(
                                    text = "Guthaben: %,.1f ZON".format(wallet?.zonBalance ?: 0.0),
                                    fontSize = 10.sp,
                                    color = TextMuted
                                )
                            }
                        }

                        // Swap Divider Icon
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(onClick = {
                                val temp = fromToken
                                fromToken = toToken
                                toToken = temp
                            }) {
                                Icon(Icons.Default.SwapVert, contentDescription = "Swap", tint = CyanNeon)
                            }
                        }

                        // To Token Box
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Du erhältst geschätzt", fontSize = 11.sp, color = TextSecondary)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val amountDouble = swapAmount.toDoubleOrNull() ?: 0.0
                                    val estimate = amountDouble * 0.024
                                    Text(
                                        text = "%,.4f".format(estimate),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = toToken,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = CyanNeon
                                    )
                                }
                                Text(
                                    text = "Slippage Toleranz: 0.5% • Gebühr zu 100% recycelt",
                                    fontSize = 10.sp,
                                    color = TextMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                val amt = swapAmount.toDoubleOrNull() ?: 10.0
                                val tx = AppRepository.executeSwap(fromToken, toToken, amt)
                                swapTxResult = "Swap erfolgreich! TX: $tx (0.2% Gebühr zurück in den zirkulären Vault geflossen)."
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_execute_swap"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isLaunchDexMode) GoldZon else CyanNeon,
                                contentColor = DarkBg
                            )
                        ) {
                            Text(
                                text = if (isLaunchDexMode) "Launch-DEX Swap ausführen" else "Im Primär-DEX tauschen",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (swapTxResult != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = swapTxResult!!,
                                color = UskGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                item {
                    CyberCard {
                        Text("Verfügbare Launch-DEX Anfänger-Paare", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        deployedTokens.forEach { token ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${token.symbol} / ZON", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
                                    Text("${token.chain.displayName} • Liquidity: $%,.0f".format(token.liquidityUsd), fontSize = 10.sp, color = TextSecondary)
                                }
                                Button(
                                    onClick = {
                                        toToken = token.symbol
                                        isLaunchDexMode = true
                                    },
                                    modifier = Modifier.height(30.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkCardBorder, contentColor = CyanNeon),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("Auswählen", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // STAKING TAB
                item {
                    CyberCard(borderColor = GoldZon.copy(alpha = 0.5f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccountBalance, contentDescription = "Staking", tint = GoldZon, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("ZON STAKING POOL", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldZon)
                                Text("18.5% APY • Täglicher Zinseszins • Keine Lockup-Strafe", fontSize = 11.sp, color = TextSecondary)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = DarkBg,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Gestakted ZON", fontSize = 11.sp, color = TextSecondary)
                                    Text("%,.1f".format(stakedAmount), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GoldZon)
                                }
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = DarkBg,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Verdiente Belohnung", fontSize = 11.sp, color = TextSecondary)
                                    Text("%,.2f ZON".format(earnedRewards), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = UskGreen)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = stakeInput,
                            onValueChange = { stakeInput = it },
                            label = { Text("Betrag zum Staken (ZON)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldZon,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val amt = stakeInput.toDoubleOrNull() ?: 50.0
                                    AppRepository.stakeTokens(amt)
                                    stakeNotice = "$amt ZON erfolgreich gestakt!"
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_stake"),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldZon, contentColor = DarkBg)
                            ) {
                                Text("ZON Staken", fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    val claimed = AppRepository.claimStakingRewards()
                                    stakeNotice = "%,.2f ZON Belohnung in deine Wallet ausgezahlt!".format(claimed)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_claim_rewards"),
                                colors = ButtonDefaults.buttonColors(containerColor = UskGreen, contentColor = DarkBg)
                            ) {
                                Text("Ertrag claimen", fontWeight = FontWeight.Bold)
                            }
                        }

                        if (stakeNotice != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(stakeNotice!!, color = UskGreen, fontSize = 12.sp)
                        }
                    }
                }
            }
            2 -> {
                // MINING TAB
                item {
                    CyberCard(borderColor = Web3Purple.copy(alpha = 0.5f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Memory, contentDescription = "Mining", tint = Web3Purple, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("AI GUARDIAN NODE MINING", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Web3Purple)
                                Text("Proof-of-AI Contribution • Sichere das ZON Netzwerk & schürfe Coins", fontSize = 11.sp, color = TextSecondary)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = DarkBg,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Knoten-Status", fontSize = 11.sp, color = TextSecondary)
                                    Text(
                                        text = if (isMining) "AKTIV (MINING)" else "PAUSIERT",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isMining) UskGreen else UskRed
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = DarkBg,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Validierungs-Hashrate", fontSize = 11.sp, color = TextSecondary)
                                    Text(
                                        text = if (isMining) "$hashrate MH/s" else "0.0 MH/s",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CyanNeon
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { AppRepository.toggleMining() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("btn_toggle_mining"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isMining) UskRed else Web3Purple,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                if (isMining) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Toggle"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isMining) "Mining Node stoppen" else "AI Guardian Node starten")
                        }
                    }
                }
            }
        }
    }
}
