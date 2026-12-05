package com.example.shifttracker.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.shifttracker.presentation.calendar.CalendarDayUi

@Composable
fun DayCell(day: CalendarDayUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(8.dp)
    val nonWorkingHoliday = day.holiday?.isNonWorking == true
    val textColor = when {
        day.status != null -> Color.Black
        nonWorkingHoliday -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .alpha(if (day.isInTrackingPeriod) 1f else 0.38f)
            .clip(shape)
            .then(if (day.isToday) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, shape) else Modifier)
            .clickable(enabled = day.isEditable, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (day.secondaryStatus != null && day.secondaryHours > 0 && day.status != null) {
            Column(Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(day.hours.toFloat())
                        .background(day.status.color())
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(day.secondaryHours.toFloat())
                        .background(day.secondaryStatus.color())
                )
            }
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(day.status?.color() ?: Color.Transparent)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(day.date.dayOfMonth.toString(), color = textColor, style = MaterialTheme.typography.bodyLarge)
            val codeText = if (day.secondaryStatus != null && day.secondaryHours > 0) {
                "${day.status?.shortCode()}/${day.secondaryStatus.shortCode()}"
            } else {
                day.status?.shortCode().orEmpty()
            }
            Text(codeText, color = textColor, style = MaterialTheme.typography.labelSmall)
        }
        if (day.holiday != null) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(4.dp).size(6.dp)
                    .background(
                        if (nonWorkingHoliday) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                        CircleShape
                    )
            )
        }
    }
}
