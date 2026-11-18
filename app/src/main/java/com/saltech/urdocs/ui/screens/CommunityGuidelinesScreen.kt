package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal const val CG_OUTRO = "Posts and comments that break these rules are removed. Depending on how serious it is, an account may get a warning, be muted from commenting, be put on hold for a set time, or be disabled permanently. You'll see the reason in the app. Reports are reviewed by the app owner."

internal val CgRules = listOf(
    "No scam job posts" to "Employers can't ask applicants for money, such as placement, training, or deposit fees.",
    "Real jobs only" to "No illegal, adult, or misleading offers, and no pretending to be another company.",
    "No discrimination" to "Posts and comments can't attack people for who they are.",
    "No harassment, threats, or spam" to "Be respectful. Repeated or off-topic posting will be removed.",
    "Protect personal information" to "Don't share other people's private details without their consent.",
    "No minors" to "Don't post jobs, photos, or content involving minors.",
    "You're responsible for your posts" to "The app doesn't verify employers, so applicants should stay careful and never pay to get hired."
)
