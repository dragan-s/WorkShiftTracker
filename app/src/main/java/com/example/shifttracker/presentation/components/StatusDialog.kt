package com.example.shifttracker.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.shifttracker.R
import com.example.shifttracker.domain.model.WorkStatus
import com.example.shifttracker.presentation.calendar.DayDialogState
import androidx.compose.ui.Modifier
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun StatusDialog(
    state: DayDialogState,
    onSelect: (WorkStatus) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(state.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))) },
        text = {
            Column {
                state.holiday?.let { Text(stringResource(it.id.nameRes())) }
                WorkStatus.entries.forEach { status ->
                    TextButton(onClick = { onSelect(status) }, modifier = Modifier.fillMaxWidth()) {
                        val selected = if (status == state.currentStatus) "✓ " else ""
                        Text(selected + stringResource(status.labelRes()))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}
