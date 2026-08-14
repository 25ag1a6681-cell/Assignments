package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.SuccessGreenText
import com.example.ui.theme.UrgentRed
import com.example.ui.theme.UrgentRedContainer
import com.example.ui.theme.UrgentRedText
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.theme.WarningAmberText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DeadlineBadge(
    dueDateEpochMs: Long,
    isCompleted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val currentTime = 1786713720000L // current app reference time
    val diffMs = dueDateEpochMs - currentTime
    val diffHours = diffMs / (1000 * 3600)
    val diffDays = diffHours / 24

    val (bgColor, textColor, icon, label) = when {
        isCompleted -> Quadruple(
            SuccessGreenContainer,
            SuccessGreenText,
            Icons.Default.CheckCircle,
            "Completed"
        )
        diffMs < 0 -> Quadruple(
            UrgentRedContainer,
            UrgentRedText,
            Icons.Default.Warning,
            "Overdue"
        )
        diffHours <= 24 -> Quadruple(
            UrgentRedContainer,
            UrgentRedText,
            Icons.Default.AccessTime,
            if (diffHours <= 1) "Due in < 1 hr" else "Due in ${diffHours}h"
        )
        diffDays <= 3 -> Quadruple(
            WarningAmberContainer,
            WarningAmberText,
            Icons.Default.AccessTime,
            "Due in ${diffDays} days"
        )
        else -> {
            val dateStr = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(dueDateEpochMs))
            Quadruple(
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.onSurfaceVariant,
                Icons.Default.AccessTime,
                "Due $dateStr"
            )
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = " $label",
                color = textColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
