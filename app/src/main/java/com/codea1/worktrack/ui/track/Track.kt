package com.codea1.worktrack.ui.track

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material.icons.filled.Start
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.getSelectedDate
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.codea1.worktrack.R
import com.codea1.worktrack.data.Work
import com.codea1.worktrack.ui.navigation.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Track(
    navController: NavHostController,
    selectedTrack: Track,
    trackViewModel: TrackViewModel = hiltViewModel()
) {

    val startTimePickerState = rememberTimePickerState(
        initialHour = (LocalTime.now().hour-1) % 24,
        initialMinute = LocalTime.now().minute,
        is24Hour = DateFormat.is24HourFormat(LocalContext.current)
    )

    val endTimePickerState = rememberTimePickerState(
        initialHour = LocalTime.now().hour,
        initialMinute = LocalTime.now().minute,
        is24Hour = DateFormat.is24HourFormat(LocalContext.current)
    )

    val selectedTrackID = selectedTrack.id
    if (selectedTrackID != null) {
        trackViewModel.setCurrentTrack(selectedTrackID, startTimePickerState, endTimePickerState)
    }else{
        trackViewModel.setStartTime((LocalTime.now().hour-1) % 24, LocalTime.now().minute)
        trackViewModel.setEndTime(LocalTime.now().hour, LocalTime.now().minute)
        trackViewModel.loadDefaultWork()
    }

    var rememberOpenDialog by remember { mutableStateOf(false) }

    val selectedLocalDate = trackViewModel.selectedLocalDate.collectAsState()
    val works = trackViewModel.works.collectAsState()
    val selectedWork = trackViewModel.selectedWork.collectAsState()
    val workErrorMessage = trackViewModel.workErrorMessage.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (selectedTrackID != null) stringResource(R.string.edit_recording) else stringResource(
                            R.string.new_recording
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.popBackStack()
                    }) {
                        Icon(
                            Icons.Default.Close,
                            stringResource(R.string.close)
                        )
                    }
                },
                actions = {
                    TextButton(onClick = {
                        CoroutineScope(Dispatchers.Main).launch {
                            if (selectedTrackID == null && trackViewModel.saveTrack()) {
                                navController.popBackStack()
                            }
                            if (selectedTrackID != null && trackViewModel.updateTrack(
                                    selectedTrackID
                                )
                            ) {
                                navController.popBackStack()
                            }
                        }
                    }) {
                        Text(stringResource(R.string.save))
                    }
                }
            )
        },

        ) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding)) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = stringResource(R.string.date),
                        modifier = Modifier.padding(end = 16.dp)
                    )
                    var showDatePicker by remember { mutableStateOf(false) }

                    DatePickerInput(
                        trackViewModel.selectedDateFormatted,
                        selectedLocalDate.value
                    ) { date ->
                        if (date != null) {
                            trackViewModel.setDate(date)
                            showDatePicker = false
                        }
                    }
                }
            }
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Start,
                        contentDescription = stringResource(R.string.start),
                        modifier = Modifier.padding(end = 16.dp)
                    )
                    TimePickerInput(
                        timePickerState = startTimePickerState,
                        selectedStartTimeFormatted = trackViewModel.formatTime(
                            startTimePickerState.getSelectedTime(),
                            DateFormat.is24HourFormat(LocalContext.current)
                        ),
                        onConfirm = {
                            trackViewModel.setStartTime(
                                startTimePickerState.hour,
                                startTimePickerState.minute
                            )
                        }
                    ) {
                        Text(stringResource(R.string.start_time))
                    }
                }
            }
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsScore,
                        contentDescription = stringResource(R.string.end),
                        modifier = Modifier.padding(end = 16.dp)
                    )
                    TimePickerInput(
                        timePickerState = endTimePickerState,
                        selectedStartTimeFormatted = trackViewModel.formatTime(
                            endTimePickerState.getSelectedTime(),
                            DateFormat.is24HourFormat(LocalContext.current)
                        ),
                        onConfirm = {
                            trackViewModel.setEndTime(
                                endTimePickerState.hour,
                                endTimePickerState.minute
                            )
                        }
                    ) {
                        Text(stringResource(R.string.end_time))
                    }
                }
            }
            item {
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Work,
                        contentDescription = stringResource(R.string.work),
                        modifier = Modifier.padding(end = 16.dp)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.work),
                            color = if (workErrorMessage.value != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                        val worksValue = works.value
                        if(worksValue.isEmpty()){
                            Box(
                                modifier = Modifier.height(64.dp).padding(8.dp),
                                contentAlignment = Alignment.Center
                            ){}
                        }else{
                            WorkPicker(
                                modifier = Modifier.padding(top = 8.dp),
                                works = works.value,
                                selectedWork = selectedWork.value,
                                onWorkSelected = { trackViewModel.setSelectedWork(it) }
                            )
                        }
                        if (workErrorMessage.value != null) {
                            Text(
                                text = stringResource(workErrorMessage.value!!),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .align(Alignment.CenterHorizontally),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
            item {
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Notes,
                        contentDescription = stringResource(R.string.notes),
                        modifier = Modifier.padding(top = 8.dp, end = 16.dp)
                    )
                    OutlinedTextField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        state = trackViewModel.descriptionTextFieldState,
                        label = { Text(stringResource(R.string.notes)) }
                    )
                }
            }

            if (selectedTrackID != null) {
                item {
                    Button(
                        onClick = {
                            rememberOpenDialog = true
                        },
                        modifier = Modifier
                            .padding(16.dp, 8.dp)
                            .fillMaxWidth(),
                        colors = ButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            disabledContentColor = MaterialTheme.colorScheme.errorContainer,
                            disabledContainerColor = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.delete_recording),
                                modifier = Modifier.padding(end = 16.dp)
                            )
                            Text(text = stringResource(R.string.delete_recording))
                        }
                    }
                }
            }
        }
        if (rememberOpenDialog && selectedTrackID != null) {
            AlertDialog(
                icon = {
                    Icon(
                        Icons.Outlined.DeleteForever,
                        contentDescription = stringResource(R.string.delete_recording),
                    )
                },
                title = {
                    Text(text = stringResource(R.string.delete_recording_popup_title))
                },
                text = {
                    Text(text = stringResource(R.string.delete_recording_popup_message))
                },
                onDismissRequest = {
                    rememberOpenDialog = false
                },
                confirmButton = {
                    Button(
                        onClick = {
                            CoroutineScope(Dispatchers.Main).launch {
                                trackViewModel.deleteTrack(selectedTrackID)
                                rememberOpenDialog = false
                                navController.popBackStack()
                            }
                        }
                    ) {
                        Text(stringResource(R.string.confirm))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            rememberOpenDialog = false
                        }
                    ) {
                        Text(
                            stringResource(R.string.close),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun WorkPicker(
    modifier: Modifier = Modifier,
    works: List<Work>,
    selectedWork: Work?,
    onWorkSelected: (Work?) -> Unit
) {
    LazyRow(
        modifier = modifier
    ) {
        items(works) { work ->
            InputChip(
                selected = if (selectedWork == null) false else selectedWork.id == work.id,
                onClick = {
                    if (selectedWork?.id == work.id) onWorkSelected(null) else onWorkSelected(
                        work
                    )
                },
                label = { Text(work.name) },
                leadingIcon = {
                    if (selectedWork == null || selectedWork.id != work.id) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(work.color))
                                .border(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    width = 2.dp
                                )
                                .size(18.dp)
                        ) {}
                    } else {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = stringResource(R.string.selected_item)
                        )
                    }
                },
                modifier = Modifier.padding(4.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerInput(
    timePickerState: TimePickerState,
    selectedStartTimeFormatted: String,
    onConfirm: () -> Unit,
    inputLabel: @Composable (() -> Unit)
) {
    var showTimePickerModal by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier.fillMaxWidth(),
    ) {
        OutlinedTextField(
            value = selectedStartTimeFormatted,
            onValueChange = { },
            label = inputLabel,
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { showTimePickerModal = !showTimePickerModal }) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = stringResource(R.string.select_time)
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clickable { showTimePickerModal = !showTimePickerModal }
        )

        val tempTimePickerState = TimePickerState(
            initialHour = timePickerState.hour,
            initialMinute = timePickerState.minute,
            is24Hour = timePickerState.is24hour
        )

        if (showTimePickerModal) {
            TimePickerModal(
                timePickerState = tempTimePickerState,
                onDismiss = { showTimePickerModal = false },
                onConfirm = {
                    timePickerState.hour = tempTimePickerState.hour
                    timePickerState.minute = tempTimePickerState.minute
                    onConfirm()
                    showTimePickerModal = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TimePickerModal(
    timePickerState: TimePickerState,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {

    TimePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        },
        title = {
            Text(
                stringResource(R.string.select_time),
                style = MaterialTheme.typography.titleSmallEmphasized
            )
        },
    ) {
        TimePicker(
            state = timePickerState,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

@Composable
fun DatePickerInput(
    selectedDate: String,
    selectedLocalDate: LocalDate,
    onDateSelected: (LocalDate?) -> Unit
) {
    var showDatePickerModal by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxWidth(),
    ) {
        OutlinedTextField(
            value = selectedDate,
            onValueChange = { },
            label = { Text(stringResource(R.string.date)) },
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { showDatePickerModal = !showDatePickerModal }) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = stringResource(R.string.date)
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
        )

        if (showDatePickerModal) {
            DatePickerModal(
                onDateSelected = onDateSelected,
                onDismiss = { showDatePickerModal = false },
                selectedLocalDate = selectedLocalDate
            )
        }
    }
}

class CurrentOrPreviousDates : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
        val today = LocalDate.now()
        val selectedDate = Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        return !selectedDate.isAfter(today)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerModal(
    onDateSelected: (LocalDate?) -> Unit,
    onDismiss: () -> Unit,
    selectedLocalDate: LocalDate
) {
    val datePickerState = rememberDatePickerState(
        selectableDates = CurrentOrPreviousDates(),
        initialSelectedDate = selectedLocalDate
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onDateSelected(datePickerState.getSelectedDate())
                onDismiss()
            }) {
                Text(stringResource(R.string.confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
fun TimePickerState.getSelectedTime(): LocalTime {
    return LocalTime.of(hour, minute)
}


@Preview
@Composable
fun TrackPreview() {
    Track(navController = rememberNavController(), Track())
}