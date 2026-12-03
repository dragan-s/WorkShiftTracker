package com.example.shifttracker.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.shifttracker.R
import com.example.shifttracker.domain.model.MonthlyStatistics

@Composable
fun StatisticsCard(stats: MonthlyStatistics, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.statistics), style = MaterialTheme.typography.titleMedium)
            Row2(R.string.stat_working, stats.workingDays)
            Row2(R.string.stat_non_working, stats.nonWorkingDays)
            Row2(R.string.stat_unrecorded, stats.unrecordedDays)
            HorizontalDivider(Modifier.padding(vertical = 4.dp))
            Row2(R.string.status_first_shift, stats.firstShifts)
            Row2(R.string.status_second_shift, stats.secondShifts)
            Row2(R.string.status_third_shift, stats.thirdShifts)
            Row2(R.string.status_sick_leave, stats.sickLeave)
            Row2(R.string.status_day_off, stats.daysOff)
            Row2(R.string.status_annual_leave, stats.annualLeave)
            Row2(R.string.stat_public_holidays, stats.publicHolidays)
        }
    }
}

@Composable
private fun Row2(label: Int, value: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(stringResource(label))
        Text(value.toString(), style = MaterialTheme.typography.titleSmall)
    }
}
