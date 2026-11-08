package com.saltech.urdocs.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

internal data class SponsoredAd(
    val advertiser: String, val headline: String, val body: String, val button: String, val link: String
)

internal val SampleSponsoredAd = SponsoredAd(
    "Sample Sponsor", "Your ad here", "Advertise on UR JobRes. Message our Page.", "Message us", ""
)

@Composable
internal fun SponsoredCard(ad: SponsoredAd, onLockChange: (Boolean) -> Unit = {}) {
    var unlocked by remember(ad) { mutableStateOf(false) }
    LaunchedEffect(ad) {
        onLockChange(true)
        delay(3000)
        unlocked = true
        onLockChange(false)
    }
    val a by animateFloatAsState(if (unlocked) 1f else 0f, tween(700), label = "adFade")
    val ctx = LocalContext.current
    Box(Modifier.fillMaxSize().background(Color(0xFF0B1B3F))) {
        Column(
            Modifier.align(Alignment.Center).padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(ad.headline, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Text(ad.body, color = Color(0xFFB8C4E0), fontSize = 16.sp, textAlign = TextAlign.Center)
        }
        Column(
            Modifier.align(Alignment.BottomStart).padding(start = 20.dp, end = 20.dp, bottom = 40.dp).alpha(a)
        ) {
            Text(ad.advertiser, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Sponsored", color = Color(0xFFB8C4E0), fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier.fillMaxWidth()
                    .background(Color(0xFF1A5CFF), RoundedCornerShape(10.dp))
                    .clickable(enabled = unlocked && ad.link.isNotBlank()) {
                        try {
                            ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(ad.link)))
                        } catch (e: Exception) {}
                    }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(ad.button, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
