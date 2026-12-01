package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TokenChain
import com.example.data.model.UskRating
import com.example.ui.theme.*

@Composable
fun UskBadge(rating: UskRating, modifier: Modifier = Modifier) {
    val (bgColor, textColor, label) = when (rating) {
        UskRating.USK_0 -> Triple(UskGreen.copy(alpha = 0.2f), UskGreen, "USK 0 • Freigegeben")
        UskRating.USK_6 -> Triple(UskGreen.copy(alpha = 0.2f), UskGreen, "USK 6 • Freigegeben")
        UskRating.USK_12 -> Triple(UskYellow.copy(alpha = 0.2f), UskYellow, "USK 12 • Jugendkonform")
        UskRating.USK_16 -> Triple(UskOrange.copy(alpha = 0.2f), UskOrange, "USK 16 • Eingeschränkt")
        UskRating.USK_18 -> Triple(UskRed.copy(alpha = 0.3f), UskRed, "USK 18 • VERBOTEN")
        UskRating.PURGED_VIOLATION -> Triple(UskRed.copy(alpha = 0.35f), UskRed, "PURGED • QUARANTÄNE")
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(1.dp, textColor.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ChainBadge(chain: TokenChain, modifier: Modifier = Modifier) {
    val (color, label) = when (chain) {
        TokenChain.ZON -> Pair(GoldZon, "ZON Master")
        TokenChain.ETHEREUM -> Pair(EthColor, "Ethereum")
        TokenChain.SOLANA -> Pair(SolColor, "Solana")
        TokenChain.TON -> Pair(TonColor, "TON Cat")
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun CyberCard(
    modifier: Modifier = Modifier,
    borderColor: Color = DarkCardBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, borderColor, RoundedCornerShape(16.dp)),
        color = DarkCard,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}
