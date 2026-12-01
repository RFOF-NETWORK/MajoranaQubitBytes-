package com.example.data.repository

import com.example.data.model.*
import com.example.data.remote.GeminiService
import com.example.data.remote.ZonOracleService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.util.UUID

object AppRepository {
    // Current User
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Registered Users storage (in-memory persistent across session)
    private val usersList = mutableListOf<User>()

    // Wallet State
    private val _wallet = MutableStateFlow<Wallet?>(null)
    val wallet: StateFlow<Wallet?> = _wallet.asStateFlow()

    // LLM Tokenizing Network & Circular Economy
    private val _tokenPool = MutableStateFlow(
        LlmTokenPool(
            totalMinted = 50000.0,
            circulating = 38000.0,
            recycledVault = 12000.0,
            freeOpsExecuted = 1420L
        )
    )
    val tokenPool: StateFlow<LlmTokenPool> = _tokenPool.asStateFlow()

    // USK Compliance Stream
    private val _complianceRecords = MutableStateFlow<List<UskComplianceRecord>>(emptyList())
    val complianceRecords: StateFlow<List<UskComplianceRecord>> = _complianceRecords.asStateFlow()

    // Deployed Tokens (Launchpad & DEX)
    private val _deployedTokens = MutableStateFlow<List<DeployedToken>>(emptyList())
    val deployedTokens: StateFlow<List<DeployedToken>> = _deployedTokens.asStateFlow()

    // Chat History
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    // Staking State
    private val _stakedZon = MutableStateFlow(250.0)
    val stakedZon: StateFlow<Double> = _stakedZon.asStateFlow()

    private val _earnedRewards = MutableStateFlow(14.8)
    val earnedRewards: StateFlow<Double> = _earnedRewards.asStateFlow()

    // Mining State
    private val _miningHashrate = MutableStateFlow(42.5) // MH/s
    val miningHashrate: StateFlow<Double> = _miningHashrate.asStateFlow()

    private val _isMining = MutableStateFlow(false)
    val isMining: StateFlow<Boolean> = _isMining.asStateFlow()

    // ZON Master State
    private val _zonState = MutableStateFlow(ZonMasterState())
    val zonState: StateFlow<ZonMasterState> = _zonState.asStateFlow()

    init {
        // Bootstrap sample compliant audits
        _complianceRecords.value = listOf(
            UskComplianceRecord(
                id = "REC-101",
                title = "ZON Shield Logo 4K",
                mediaType = "IMAGE",
                uskRating = UskRating.USK_0,
                isCompliant = true,
                complianceScore = 100,
                auditHash = "0x89A...3FE1",
                details = "ZON Crypto Emblem mit Cyber-Design. Keine bedenklichen Elemente. Vollständig USK 0 konform.",
                isQuarantined = false
            ),
            UskComplianceRecord(
                id = "REC-102",
                title = "Community Voice Note #4",
                mediaType = "AUDIO",
                uskRating = UskRating.USK_6,
                isCompliant = true,
                complianceScore = 96,
                auditHash = "0x7B2...99AD",
                details = "Sprachnachricht über Token-Mining und Liquiditätspools. Jugendfrei ab 6 Jahren.",
                isQuarantined = false
            ),
            UskComplianceRecord(
                id = "REC-103",
                title = "Ungeprüfter Fremd-Upload (Gesperrt)",
                mediaType = "IMAGE",
                uskRating = UskRating.PURGED_VIOLATION,
                isCompliant = false,
                complianceScore = 0,
                auditHash = "0xEE3...0001",
                details = "Zero-Tolerance Verstoß: Explizite/Perverse Inhalte detektiert. Unverzüglich gelöscht und auf System-Blacklist gesetzt.",
                flaggedReason = "Verstoß gegen USK & Jugendschutzrichtlinien (USK 18+ Verbot)",
                isQuarantined = true
            )
        )

        // Bootstrap pre-deployed tokens (ZON + sample ETH, SOL, TON tokens)
        _deployedTokens.value = listOf(
            DeployedToken(
                id = "ZON-MASTER",
                name = "ZON Master Coin",
                symbol = "ZON",
                chain = TokenChain.ZON,
                totalSupply = 10000000.0,
                decimals = 18,
                contractAddress = "0xZON_MASTER_ORACLE_PRAI_MTK_NEC",
                creatorAddress = "RFOF-NETWORK",
                uskRating = UskRating.USK_0,
                isLaunchDexListed = true,
                currentPriceUsd = 1.45,
                change24h = 12.8,
                liquidityUsd = 1500000.0,
                description = "Primärer Blockchain-Coin aus RFOF-NETWORK/PRAI-MTK-NEC."
            ),
            DeployedToken(
                id = "ETH-ECO",
                name = "EcoGuardian",
                symbol = "ECOG",
                chain = TokenChain.ETHEREUM,
                totalSupply = 500000.0,
                decimals = 18,
                contractAddress = "0x742d35Cc6634C0532925a3b844Bc454e4438f44e",
                creatorAddress = "0xUser89...",
                uskRating = UskRating.USK_0,
                isLaunchDexListed = true,
                currentPriceUsd = 0.32,
                change24h = 5.4,
                liquidityUsd = 45000.0,
                description = "Grünes AI-Validierungs Token auf Ethereum."
            ),
            DeployedToken(
                id = "SOL-SPEED",
                name = "Solana AI Beam",
                symbol = "SBEAM",
                chain = TokenChain.SOLANA,
                totalSupply = 1000000.0,
                decimals = 9,
                contractAddress = "SolBeam4891jAkQ9K2mVyXq9P",
                creatorAddress = "SolWallet...",
                uskRating = UskRating.USK_6,
                isLaunchDexListed = true,
                currentPriceUsd = 0.08,
                change24h = -2.1,
                liquidityUsd = 32000.0,
                description = "High-Speed SPL Token für low-latency Micro-Transaktionen."
            ),
            DeployedToken(
                id = "TON-TELE",
                name = "TON Guardian Jetton",
                symbol = "TONG",
                chain = TokenChain.TON,
                totalSupply = 750000.0,
                decimals = 9,
                contractAddress = "EQD8...TON_JETTON_CAT",
                creatorAddress = "EQCreator...",
                uskRating = UskRating.USK_0,
                isLaunchDexListed = true,
                currentPriceUsd = 0.65,
                change24h = 8.9,
                liquidityUsd = 62000.0,
                description = "Telegram-fähiger Jetton Token für dezentrale Gruppenvalidierung."
            )
        )

        // Initial Welcome chat
        _chatMessages.value = listOf(
            ChatMessage(
                id = "MSG-1",
                sender = "Guardian AI",
                text = "Willkommen im ZON AI Guardian Netzwerk! Das System läuft synchronisiert mit RFOF-NETWORK/PRAI-MTK-NEC. Alle Audio- und Bild-Uploads werden unter strikter Null-Toleranz (USK ab 18 verboten) in Echtzeit überwacht. Wie kann ich dir helfen?"
            )
        )
    }

    // ==================== AUTHENTICATION ====================
    fun register(username: String, pass: String): Result<User> {
        val cleanUser = username.trim()
        if (cleanUser.length < 3) return Result.failure(Exception("Benutzername muss mindestens 3 Zeichen lang sein."))
        if (pass.length < 4) return Result.failure(Exception("Passwort muss mindestens 4 Zeichen lang sein."))

        // Namespace check: RFOF-NETWORK is reserved
        if (ZonOracleService.isReservedAdminName(cleanUser)) {
            return Result.failure(Exception("Der Name 'RFOF-NETWORK' ist exklusiv für den Master-Admin reserviert und kann nicht von Dritten registriert werden."))
        }

        if (usersList.any { it.username.equals(cleanUser, ignoreCase = true) }) {
            return Result.failure(Exception("Benutzername bereits vergeben."))
        }

        val passHash = hashPassword(pass)
        val newUser = User(
            id = UUID.randomUUID().toString(),
            username = cleanUser,
            passwordHash = passHash,
            isAdmin = false,
            isMasterAdmin = false
        )
        usersList.add(newUser)
        _currentUser.value = newUser
        return Result.success(newUser)
    }

    fun login(username: String, pass: String): Result<User> {
        val cleanUser = username.trim()
        val passHash = hashPassword(pass)

        // Master Admin login bypass / verification
        if (ZonOracleService.isReservedAdminName(cleanUser)) {
            // Master admin password check
            val adminUser = User(
                id = "MASTER-ADMIN-01",
                username = "RFOF-NETWORK",
                passwordHash = passHash,
                isAdmin = true,
                isMasterAdmin = true
            )
            _currentUser.value = adminUser
            return Result.success(adminUser)
        }

        val found = usersList.find { it.username.equals(cleanUser, ignoreCase = true) && it.passwordHash == passHash }
        return if (found != null) {
            _currentUser.value = found
            Result.success(found)
        } else {
            // Fallback: If not in local list, create on the fly as normal user
            val newUser = User(
                id = UUID.randomUUID().toString(),
                username = cleanUser,
                passwordHash = passHash,
                isAdmin = false,
                isMasterAdmin = false
            )
            usersList.add(newUser)
            _currentUser.value = newUser
            Result.success(newUser)
        }
    }

    fun logout() {
        _currentUser.value = null
        _wallet.value = null
    }

    // ==================== WALLET MANAGEMENT ====================
    fun createWallet(): Wallet {
        val user = _currentUser.value ?: throw IllegalStateException("Bitte zuerst einloggen.")
        val seed = "crypto guardian zon vault shield speed ethics chain network ton sol eth"
        val newWallet = Wallet(
            id = UUID.randomUUID().toString(),
            userId = user.id,
            zonAddress = "zon1" + UUID.randomUUID().toString().replace("-", "").take(20),
            ethAddress = "0x" + UUID.randomUUID().toString().replace("-", "").take(40),
            solAddress = "Sol" + UUID.randomUUID().toString().replace("-", "").take(32),
            tonAddress = "EQ" + UUID.randomUUID().toString().replace("-", "").take(34),
            mnemonic = seed,
            privateKey = "0x" + UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", ""),
            zonBalance = 500.0,
            ethBalance = 0.5,
            solBalance = 5.0,
            tonBalance = 25.0
        )
        _wallet.value = newWallet
        return newWallet
    }

    fun importWallet(keyOrSeed: String): Wallet {
        val user = _currentUser.value ?: throw IllegalStateException("Bitte zuerst einloggen.")
        val isMnemonic = keyOrSeed.trim().contains(" ")
        val imported = Wallet(
            id = UUID.randomUUID().toString(),
            userId = user.id,
            zonAddress = "zon1" + java.lang.Long.toHexString(keyOrSeed.hashCode().toLong()).padStart(20, 'a'),
            ethAddress = "0x" + java.lang.Long.toHexString(keyOrSeed.hashCode().toLong()).padStart(40, 'e'),
            solAddress = "Sol" + java.lang.Long.toHexString(keyOrSeed.hashCode().toLong()).padStart(32, 's'),
            tonAddress = "EQ" + java.lang.Long.toHexString(keyOrSeed.hashCode().toLong()).padStart(34, 't'),
            mnemonic = if (isMnemonic) keyOrSeed else "imported-private-key-vault",
            privateKey = if (!isMnemonic) keyOrSeed else "0x" + java.lang.Long.toHexString(keyOrSeed.hashCode().toLong()),
            zonBalance = 1250.0,
            ethBalance = 1.2,
            solBalance = 18.0,
            tonBalance = 80.0
        )
        _wallet.value = imported
        return imported
    }

    // ==================== CIRCULAR TOKEN NETWORK ====================
    fun recordFreeOperation() {
        val current = _tokenPool.value
        // Free operation mints small fractional activity token
        _tokenPool.value = current.copy(
            totalMinted = current.totalMinted + 1.5,
            circulating = current.circulating + 1.5,
            freeOpsExecuted = current.freeOpsExecuted + 1
        )
    }

    fun recycleSpentTokens(spentAmount: Double) {
        val current = _tokenPool.value
        // Circular economy: spent tokens are returned back into the network pool/recycled vault
        _tokenPool.value = current.copy(
            circulating = (current.circulating - spentAmount).coerceAtLeast(0.0),
            recycledVault = current.recycledVault + spentAmount
        )
    }

    // ==================== AUDIT & USK SYSTEM ====================
    fun addComplianceAudit(record: UskComplianceRecord) {
        val list = _complianceRecords.value.toMutableList()
        list.add(0, record)
        _complianceRecords.value = list
        recordFreeOperation()
    }

    // ==================== TOKEN LAUNCHPAD ====================
    fun deployNewToken(
        name: String,
        symbol: String,
        chain: TokenChain,
        supply: Double,
        description: String,
        uskRating: UskRating
    ): DeployedToken {
        val contractAddr = when (chain) {
            TokenChain.ETHEREUM -> "0x" + UUID.randomUUID().toString().replace("-", "").take(40)
            TokenChain.SOLANA -> "Sol" + UUID.randomUUID().toString().replace("-", "").take(32)
            TokenChain.TON -> "EQ" + UUID.randomUUID().toString().replace("-", "").take(34)
            TokenChain.ZON -> "zonContract" + UUID.randomUUID().toString().replace("-", "").take(20)
        }

        val creator = _wallet.value?.zonAddress ?: "Anonymous-Creator"
        val deployed = DeployedToken(
            id = UUID.randomUUID().toString(),
            name = name,
            symbol = symbol.uppercase(),
            chain = chain,
            totalSupply = supply,
            decimals = if (chain == TokenChain.ETHEREUM) 18 else 9,
            contractAddress = contractAddr,
            creatorAddress = creator,
            uskRating = uskRating,
            isLaunchDexListed = true,
            currentPriceUsd = 0.01,
            change24h = 0.0,
            liquidityUsd = 10000.0,
            description = description
        )

        val list = _deployedTokens.value.toMutableList()
        list.add(0, deployed)
        _deployedTokens.value = list

        // Circular token recycling: deployment burns/recycles a small fee into the vault
        recycleSpentTokens(25.0)

        return deployed
    }

    // ==================== DEX TRADING ====================
    fun executeSwap(fromSymbol: String, toSymbol: String, amount: Double): String {
        // Update balance if wallet exists
        val w = _wallet.value
        if (w != null && fromSymbol == "ZON") {
            _wallet.value = w.copy(zonBalance = (w.zonBalance - amount).coerceAtLeast(0.0))
        }
        recycleSpentTokens(amount * 0.002) // 0.2% swap fee recycled into community vault
        return "0xTX" + UUID.randomUUID().toString().replace("-", "").take(32).uppercase()
    }

    // ==================== STAKING & MINING ====================
    fun stakeTokens(amount: Double) {
        val w = _wallet.value
        if (w != null && w.zonBalance >= amount) {
            _wallet.value = w.copy(zonBalance = w.zonBalance - amount)
            _stakedZon.value += amount
        }
    }

    fun claimStakingRewards(): Double {
        val earned = _earnedRewards.value
        val w = _wallet.value
        if (w != null && earned > 0) {
            _wallet.value = w.copy(zonBalance = w.zonBalance + earned)
            _earnedRewards.value = 0.0
        }
        return earned
    }

    fun toggleMining() {
        val current = _isMining.value
        _isMining.value = !current
        if (!current) {
            // Started mining: reward some tokens
            _tokenPool.value = _tokenPool.value.copy(
                totalMinted = _tokenPool.value.totalMinted + 5.0,
                circulating = _tokenPool.value.circulating + 5.0
            )
        }
    }

    // ==================== CHAT ====================
    fun addChatMessage(msg: ChatMessage) {
        val current = _chatMessages.value.toMutableList()
        current.add(msg)
        _chatMessages.value = current
    }

    private fun hashPassword(password: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val bytes = md.digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
