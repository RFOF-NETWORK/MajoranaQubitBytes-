package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AppRepository
import com.example.ui.theme.*

enum class AppTab(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    DASHBOARD("USK Monitor", Icons.Default.Shield),
    LAUNCHPAD("Launchpad", Icons.Default.RocketLaunch),
    DEX("DEX & Staking", Icons.Default.SwapHoriz),
    NETWORK("LLM Token", Icons.Default.GeneratingTokens),
    WALLET("Wallet", Icons.Default.AccountBalanceWallet),
    AI_GUARDIAN("AI Chat", Icons.Default.Psychology),
    ZON_ORACLE("ZON Oracle", Icons.Default.Stars)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen() {
    val currentUser by AppRepository.currentUser.collectAsState()
    var currentTab by remember { mutableStateOf(AppTab.DASHBOARD) }

    // If no user is logged in, show AuthScreen
    if (currentUser == null) {
        AuthScreen(onAuthSuccess = {
            currentTab = AppTab.DASHBOARD
        })
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(UskGreen)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ZON AI GUARDIAN",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanNeon
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        if (currentUser?.isMasterAdmin == true) {
                            Surface(
                                shape = CircleShape,
                                color = GoldZon.copy(alpha = 0.2f),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Text(
                                    text = "RFOF-NETWORK (ADMIN)",
                                    fontSize = 10.sp,
                                    color = GoldZon,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { AppRepository.logout() },
                        modifier = Modifier.testTag("btn_logout")
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSurface,
                    titleContentColor = TextPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                contentColor = TextPrimary
            ) {
                AppTab.values().forEach { tab ->
                    val isSelected = currentTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentTab = tab },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DarkBg,
                            selectedTextColor = CyanNeon,
                            indicatorColor = CyanNeon,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name}")
                    )
                }
            }
        },
        containerColor = DarkBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                AppTab.DASHBOARD -> DashboardScreen()
                AppTab.LAUNCHPAD -> LaunchpadScreen(onNavigateToDex = { currentTab = AppTab.DEX })
                AppTab.DEX -> DexScreen()
                AppTab.NETWORK -> TokenNetworkScreen()
                AppTab.WALLET -> WalletScreen()
                AppTab.AI_GUARDIAN -> AiGuardianChatScreen()
                AppTab.ZON_ORACLE -> ZonMasterOracleScreen()
            }
        }
    }
}
