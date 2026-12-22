package com.example.collegequeue.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.collegequeue.data.model.QueueStatus
import com.example.collegequeue.ui.theme.StatusHighContainer
import com.example.collegequeue.ui.theme.StatusHighContainerDark
import com.example.collegequeue.ui.theme.StatusHighText
import com.example.collegequeue.ui.theme.StatusHighTextDark
import com.example.collegequeue.ui.theme.StatusLowContainer
import com.example.collegequeue.ui.theme.StatusLowContainerDark
import com.example.collegequeue.ui.theme.StatusLowText
import com.example.collegequeue.ui.theme.StatusLowTextDark
import com.example.collegequeue.ui.theme.StatusMediumContainer
import com.example.collegequeue.ui.theme.StatusMediumContainerDark
import com.example.collegequeue.ui.theme.StatusMediumText
import com.example.collegequeue.ui.theme.StatusMediumTextDark

@Composable
fun QueueStatusBadge(
    statusLabel: String,
    modifier: Modifier = Modifier
) {
    val status = QueueStatus.fromLabel(statusLabel)
    val isDark = isSystemInDarkTheme()

    val (containerColor, textColor) = when (status) {
        QueueStatus.LOW -> if (isDark) StatusLowContainerDark to StatusLowTextDark else StatusLowContainer to StatusLowText
        QueueStatus.MEDIUM -> if (isDark) StatusMediumContainerDark to StatusMediumTextDark else StatusMediumContainer to StatusMediumText
        QueueStatus.HIGH -> if (isDark) StatusHighContainerDark to StatusHighTextDark else StatusHighContainer to StatusHighText
    }

    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = "● ${status.label}",
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
