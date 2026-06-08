package com.ebrar.newz.ui.newslist.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun DateRangePickerDialog(
    onDismiss: () -> Unit,
    onDateRangeSelected: (String?, String?) -> Unit
) {
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var startDate by remember { mutableStateOf<LocalDate?>(null) }
    var endDate by remember { mutableStateOf<LocalDate?>(null) }
    var shouldClose by remember { mutableStateOf(false) }

    LaunchedEffect(shouldClose) {
        if (shouldClose) {
            delay(400)
            onDateRangeSelected(startDate.toString(), endDate.toString())
            onDismiss()
        }
    }

    Popup(
        alignment = Alignment.TopCenter,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true)
    ) {
        Column(
            modifier = Modifier
                .padding(top = 120.dp, start = 48.dp, end = 48.dp)
                .shadow(4.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = Color(0xFF333333)
                    )
                }
                Text(
                    text = "${currentMonth.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())}  ${currentMonth.year}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = Color(0xFF333333)
                )
                IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFF333333)
                    )
                }
            }

            val weekDays = listOf("S", "M", "T", "W", "T", "F", "S")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                weekDays.forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF333333),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            val firstDayOfMonth = currentMonth.atDay(1)
            val daysInMonth = currentMonth.lengthOfMonth()
            val startDayOfWeek = (firstDayOfMonth.dayOfWeek.value % 7)

            val previousMonth = currentMonth.minusMonths(1)
            val daysInPreviousMonth = previousMonth.lengthOfMonth()

            val totalCells = ((startDayOfWeek + daysInMonth + 6) / 7) * 7
            val weeks = totalCells / 7

            for (week in 0 until weeks) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (dayOfWeek in 0..6) {
                        val cellIndex = week * 7 + dayOfWeek
                        val dayNumber = cellIndex - startDayOfWeek + 1

                        if (dayNumber in 1..daysInMonth) {
                            val date = currentMonth.atDay(dayNumber)
                            val isStart = date == startDate
                            val isEnd = date == endDate
                            val isInRange = startDate != null && endDate != null &&
                                    date.isAfter(startDate) && date.isBefore(endDate)

                            val bgModifier = when {
                                isStart || isEnd -> Modifier.background(
                                    MaterialTheme.colorScheme.primary,
                                    CircleShape
                                )
                                isInRange -> Modifier.background(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    CircleShape
                                )
                                else -> Modifier
                            }

                            val borderModifier = if (isStart && endDate == null) {
                                Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                            } else {
                                Modifier
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .then(bgModifier)
                                    .then(borderModifier)
                                    .clickable {
                                        if (!shouldClose) {
                                            when {
                                                startDate == null -> {
                                                    startDate = date
                                                }
                                                endDate == null -> {
                                                    if (date.isBefore(startDate)) {
                                                        endDate = startDate
                                                        startDate = date
                                                    } else if (date == startDate) {
                                                        startDate = null
                                                    } else {
                                                        endDate = date
                                                    }
                                                    if (startDate != null && endDate != null) {
                                                        shouldClose = true
                                                    }
                                                }
                                                else -> {
                                                    startDate = date
                                                    endDate = null
                                                }
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$dayNumber",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                    color = when {
                                        isStart || isEnd -> Color.White
                                        isInRange -> MaterialTheme.colorScheme.primary
                                        else -> Color(0xFF333333)
                                    }
                                )
                            }
                        } else {
                            val overflowDay = if (dayNumber < 1) {
                                daysInPreviousMonth + dayNumber
                            } else {
                                dayNumber - daysInMonth
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .size(36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$overflowDay",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                    color = Color(0xFFCCCCCC)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
