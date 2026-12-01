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
import com.example.data.repository.AppRepository
import com.example.ui.components.CyberCard
import com.example.ui.theme.*

@Composable
fun WalletScreen() {
    val wallet by AppRepository.wallet.collectAsState()
    val currentUser by AppRepository.currentUser.collectAsState()
    val context = LocalContext.current

    var showImportDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var importKeyText by remember { mutableStateOf("") }
    var isWalletConnectActive by remember { mutableStateOf(false) }
    var walletConnectNotice by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // User & Wallet Header
        item {
            CyberCard(borderColor = CyanNeon.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "WEB3 MULTI-CHAIN WALLET",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanNeon
                        )
                        Text(
                            text = "Angemeldet als: ${currentUser?.username ?: "Gast"}" + if (currentUser?.isMasterAdmin == true) " (MASTER ADMIN)" else "",
                            fontSize = 12.sp,
                            color = if (currentUser?.isMasterAdmin == true) GoldZon else TextSecondary,
                            fontWeight = if (currentUser?.isMasterAdmin == true) FontWeight.Bold else FontWeight.Normal
                        )
                    }

                    if (wallet != null) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = UskGreen.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "Verbunden",
                                color = UskGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // If no wallet created yet: Offer Create or Import
        if (wallet == null) {
            item {
                CyberCard(borderColor = GoldZon.copy(alpha = 0.5f)) {
                    Text(
                        text = "Noch keine Wallet verknüpft",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldZon
                    )
                    Text(
                        text = "Erstelle eine neue Multi-Chain Wallet oder importiere eine bestehende über Seed-Phrase oder Private Key.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { AppRepository.createWallet() },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_create_wallet"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyanNeon, contentColor = DarkBg)
                        ) {
                            Icon(Icons.Default.AddCard, contentDescription = "Create", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Neu erstellen", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { showImportDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_import_wallet"),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldZon)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "Import", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Importieren", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // WALLET ACTIVE: SHOW BALANCES & ADDRESSES
            item {
                CyberCard {
                    Text("Multi-Chain Guthaben", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                    Spacer(modifier = Modifier.height(12.dp))

                    BalanceItem("ZON Master Coin", "%,.2f ZON".format(wallet!!.zonBalance), "$%,.2f".format(wallet!!.zonBalance * 1.45), GoldZon)
                    Divider(color = DarkCardBorder, modifier = Modifier.padding(vertical = 8.dp))
                    BalanceItem("Ethereum (ERC-20)", "%,.4f ETH".format(wallet!!.ethBalance), "$%,.2f".format(wallet!!.ethBalance * 2600.0), EthColor)
                    Divider(color = DarkCardBorder, modifier = Modifier.padding(vertical = 8.dp))
                    BalanceItem("Solana (SPL)", "%,.2f SOL".format(wallet!!.solBalance), "$%,.2f".format(wallet!!.solBalance * 150.0), SolColor)
                    Divider(color = DarkCardBorder, modifier = Modifier.padding(vertical = 8.dp))
                    BalanceItem("TON Network (Jetton)", "%,.1f TON".format(wallet!!.tonBalance), "$%,.2f".format(wallet!!.tonBalance * 5.2), TonColor)
                }
            }

            // WALLET CONNECT & W3 CONNECT
            item {
                CyberCard(borderColor = Web3Purple.copy(alpha = 0.5f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("WalletConnect / W3 Connect", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Web3Purple)
                            Text("DApp-Bridge für dApps im Browser & Mobile", fontSize = 11.sp, color = TextSecondary)
                        }
                        Switch(
                            checked = isWalletConnectActive,
                            onCheckedChange = {
                                isWalletConnectActive = it
                                walletConnectNotice = if (it) "WalletConnect v2 Session aktiv • Bereit für Browser dApp Verbindung!" else "Getrennt."
                            }
                        )
                    }

                    if (walletConnectNotice != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(walletConnectNotice!!, color = if (isWalletConnectActive) UskGreen else TextSecondary, fontSize = 11.sp)
                    }
                }
            }

            // ADDRESSES & EXPLORER VIEWS
            item {
                CyberCard {
                    Text("Adressen & Externe Explorer Integration", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
                    Text("Direktes Rendern der offiziellen Explorer für maximale Transparenz.", fontSize = 11.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(10.dp))

                    AddressExplorerRow("ZON", wallet!!.zonAddress, "https://rfof-network.github.io/PRAI-MTK-NEC/", "PRAI-MTK Oracle", context)
                    Divider(color = DarkCardBorder, modifier = Modifier.padding(vertical = 8.dp))
                    AddressExplorerRow("ETH", wallet!!.ethAddress, "https://etherscan.io/address/${wallet!!.ethAddress}", "Etherscan", context)
                    Divider(color = DarkCardBorder, modifier = Modifier.padding(vertical = 8.dp))
                    AddressExplorerRow("SOL", wallet!!.solAddress, "https://solscan.io/account/${wallet!!.solAddress}", "Solscan", context)
                    Divider(color = DarkCardBorder, modifier = Modifier.padding(vertical = 8.dp))
                    AddressExplorerRow("TON", wallet!!.tonAddress, "https://tonviewer.com/${wallet!!.tonAddress}", "TON Viewer & TONCat", context)
                }
            }

            // EXPORT KEYS BUTTON
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showExportDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_export_keys"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldZon)
                    ) {
                        Icon(Icons.Default.Key, contentDescription = "Key", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Keys exportieren")
                    }

                    OutlinedButton(
                        onClick = { showImportDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_import_another"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanNeon)
                    ) {
                        Icon(Icons.Default.SyncAlt, contentDescription = "Switch", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Wallet wechseln")
                    }
                }
            }
        }
    }

    // IMPORT DIALOG
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Wallet importieren") },
            text = {
                Column {
                    Text("Gib deine 12-Wort Seed-Phrase oder den Private Key ein:", fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = importKeyText,
                        onValueChange = { importKeyText = it },
                        placeholder = { Text("z.B. 12 Wörter oder 0x...") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (importKeyText.isNotBlank()) {
                        AppRepository.importWallet(importKeyText)
                        showImportDialog = false
                        importKeyText = ""
                    }
                }) {
                    Text("Importieren")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Abbrechen")
                }
            }
        )
    }

    // EXPORT DIALOG
    if (showExportDialog && wallet != null) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Sicherheits-Export") },
            text = {
                Column {
                    Text("WARNUNG: Teile diese Daten niemals mit unbefugten Personen!", color = UskRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Mnemonic Seed Phrase:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextSecondary)
                    Surface(color = DarkBg, shape = RoundedCornerShape(6.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(wallet!!.mnemonic, fontSize = 11.sp, color = CyanNeon, modifier = Modifier.padding(8.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Private Key:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextSecondary)
                    Surface(color = DarkBg, shape = RoundedCornerShape(6.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(wallet!!.privateKey, fontSize = 10.sp, color = GoldZon, modifier = Modifier.padding(8.dp))
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showExportDialog = false }) {
                    Text("Verstanden & Schließen")
                }
            }
        )
    }
}

@Composable
private fun BalanceItem(name: String, balance: String, usdVal: String, accentColor: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(8.dp).background(accentColor, RoundedCornerShape(4.dp)))
            Spacer(modifier = Modifier.width(8.dp))
            Text(name, fontSize = 13.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(balance, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(usdVal, fontSize = 10.sp, color = TextSecondary)
        }
    }
}

@Composable
private fun AddressExplorerRow(
    chainTag: String,
    address: String,
    explorerUrl: String,
    explorerName: String,
    context: android.content.Context
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("[$chainTag] ${address.take(10)}...${address.takeLast(6)}", fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text("Explorer: $explorerName", fontSize = 10.sp, color = TextSecondary)
        }
        Button(
            onClick = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(explorerUrl))
                context.startActivity(intent)
            },
            modifier = Modifier.height(30.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DarkCardBorder, contentColor = CyanNeon),
            shape = RoundedCornerShape(6.dp)
        ) {
            Icon(Icons.Default.OpenInNew, contentDescription = "Open", modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Öffnen", fontSize = 10.sp)
        }
    }
}
