package com.example.shifttracker.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.shifttracker.R
import com.example.shifttracker.domain.model.MonthlyStatistics
import com.example.shifttracker.domain.model.WorkStatus

@Composable
fun StatisticsCard(stats: MonthlyStatistics, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.statistics),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // General days section
            StatRow(stringResource(R.string.stat_working), stats.workingDays)
            StatRow(stringResource(R.string.stat_working_hours), stats.totalWorkingHours)
            StatRow(stringResource(R.string.stat_non_working), stats.nonWorkingDays)
            StatRow(stringResource(R.string.stat_unrecorded), stats.unrecordedDays)

            HorizontalDivider(Modifier.padding(vertical = 4.dp))

            // Shift breakdown with status colors
            StatRowWithDot(stringResource(R.string.status_first_shift), stats.firstShifts, WorkStatus.FIRST_SHIFT.color())
            StatRowWithDot(stringResource(R.string.status_second_shift), stats.secondShifts, WorkStatus.SECOND_SHIFT.color())
            StatRowWithDot(stringResource(R.string.status_third_shift), stats.thirdShifts, WorkStatus.THIRD_SHIFT.color())
            StatRowWithDot(stringResource(R.string.status_sick_leave), stats.sickLeave, WorkStatus.SICK_LEAVE.color())
            StatRowWithDot(stringResource(R.string.status_day_off), stats.daysOff, WorkStatus.DAY_OFF.color())
            StatRowWithDot(stringResource(R.string.status_annual_leave), stats.annualLeave, WorkStatus.ANNUAL_LEAVE.color())

            HorizontalDivider(Modifier.padding(vertical = 4.dp))

            StatRow(stringResource(R.string.stat_public_holidays), stats.publicHolidays)
        }
    }
}

@Composable
private fun StatRow(label: String, value: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = MaterialTheme.shapes.small
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StatRowWithDot(label: String, value: Int, dotColor: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = MaterialTheme.shapes.small
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
