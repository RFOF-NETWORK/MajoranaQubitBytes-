package com.example.data.model

enum class UskRating(val displayName: String, val level: Int, val isAllowed: Boolean) {
    USK_0("USK 0 (Freigegeben ohne Altersbeschränkung)", 0, true),
    USK_6("USK 6 (Freigegeben ab 6 Jahren)", 6, true),
    USK_12("USK 12 (Freigegeben ab 12 Jahren)", 12, true),
    USK_16("USK 16 (Freigegeben ab 16 Jahren)", 16, true),
    USK_18("USK 18 (Strengstens Untersagt - 0 Toleranz)", 18, false),
    PURGED_VIOLATION("PURGED (Ethischer Verstoß / NSFW Quarantäne)", 99, false)
}

enum class TokenChain(val displayName: String, val explorerName: String, val explorerBaseUrl: String) {
    ZON("ZON Mainnet (Master)", "PRAI-MTK Oracle", "https://rfof-network.github.io/PRAI-MTK-NEC/"),
    ETHEREUM("Ethereum (ERC-20)", "Etherscan", "https://etherscan.io"),
    SOLANA("Solana (SPL)", "Solscan", "https://solscan.io"),
    TON("TON Network (Jetton)", "TON Viewer & TONCat", "https://tonviewer.com")
}

data class User(
    val id: String,
    val username: String,
    val passwordHash: String,
    val isAdmin: Boolean = false,
    val isMasterAdmin: Boolean = false, // Exclusively RFOF-NETWORK
    val createdAt: Long = System.currentTimeMillis()
)

data class Wallet(
    val id: String,
    val userId: String,
    val zonAddress: String,
    val ethAddress: String,
    val solAddress: String,
    val tonAddress: String,
    val mnemonic: String,
    val privateKey: String,
    val zonBalance: Double = 1000.0,
    val ethBalance: Double = 0.85,
    val solBalance: Double = 14.5,
    val tonBalance: Double = 65.0,
    val isConnected: Boolean = true
)

data class UskComplianceRecord(
    val id: String,
    val title: String,
    val mediaType: String, // "IMAGE", "AUDIO", "TOKEN_METADATA", "TEXT"
    val uskRating: UskRating,
    val isCompliant: Boolean,
    val complianceScore: Int, // 0 - 100
    val auditHash: String,
    val timestamp: Long = System.currentTimeMillis(),
    val details: String,
    val flaggedReason: String? = null,
    val isQuarantined: Boolean = false,
    val mediaPreviewUrl: String? = null
)

data class LlmTokenPool(
    val totalMinted: Double = 1250000.0,
    val circulating: Double = 940000.0,
    val recycledVault: Double = 310000.0, // Recycled back when spent
    val freeOpsExecuted: Long = 18450L,
    val mintDifficulty: Double = 1.042,
    val gasStatus: String = "Free Inside Network (Zero Gas for AI/DEX/Sim)"
)

data class DeployedToken(
    val id: String,
    val name: String,
    val symbol: String,
    val chain: TokenChain,
    val totalSupply: Double,
    val decimals: Int = 9,
    val contractAddress: String,
    val creatorAddress: String,
    val uskRating: UskRating,
    val isLaunchDexListed: Boolean = true,
    val currentPriceUsd: Double = 0.05,
    val change24h: Double = 4.2,
    val liquidityUsd: Double = 25000.0,
    val description: String = ""
)

data class DexSwapPair(
    val id: String,
    val fromSymbol: String,
    val toSymbol: String,
    val rate: Double,
    val chain: TokenChain,
    val isLaunchDex: Boolean = false
)

data class ChatMessage(
    val id: String,
    val sender: String, // "User" or "Guardian AI"
    val text: String,
    val isThinking: Boolean = false,
    val thinkingProcess: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class ZonMasterState(
    val repoUrl: String = "https://github.com/RFOF-NETWORK/PRAI-MTK-NEC",
    val websiteUrl: String = "https://rfof-network.github.io/PRAI-MTK-NEC/",
    val masterAdmin: String = "RFOF-NETWORK",
    val primaryCoin: String = "ZON Coin (Autonomous Primary Basis)",
    val blockHeight: Long = 4892140L,
    val masterHash: String = "0x7F9B1E4A...C03E",
    val syncStatus: String = "Synchronized (100% In Integrity)",
    val isOracleHealthy: Boolean = true
)
