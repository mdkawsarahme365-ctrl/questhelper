package com.xawsar.questhelper.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight

val QuestHelperTypography = Typography(
    headlineLarge = Typography().headlineLarge.copy(
        fontWeight = FontWeight.Bold
    ),
    titleLarge = Typography().titleLarge.copy(
        fontWeight = FontWeight.Bold
    ),
    titleMedium = Typography().titleMedium.copy(
        fontWeight = FontWeight.SemiBold
    )
)
