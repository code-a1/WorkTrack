package com.codea1.worktrack.ui.track

import android.text.format.DateFormat
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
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
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackScreen(
    navController: NavHostController,
    selectedTrack: Track,
    trackScreenViewModel: TrackScreenViewModel = hiltViewModel()
) {

    val startTimePickerState = rememberTimePickerState(
        initialHour = (((LocalTime.now().hour - 1) % 24) + 24) % 24,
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
        trackScreenViewModel.setCurrentTrack(
            selectedTrackID,
            startTimePickerState,
            endTimePickerState
        )
    } else {
        trackScreenViewModel.setStartTime(
            (((LocalTime.now().hour - 1) % 24) + 24) % 24,
            LocalTime.now().minute
        )
        trackScreenViewModel.setEndTime(LocalTime.now().hour, LocalTime.now().minute)
        trackScreenViewModel.loadDefaultWork()
    }

    val selectedLocalDate = trackScreenViewModel.selectedLocalDate.collectAsState()
    val works = trackScreenViewModel.works.collectAsState()
    val selectedWork = trackScreenViewModel.selectedWork.collectAsState()
    val workErrorMessage = trackScreenViewModel.workErrorMessage.collectAsState()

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
                            if (selectedTrackID == null && trackScreenViewModel.saveTrack()) {
                                navController.popBackStack()
                            }
                            if (selectedTrackID != null && trackScreenViewModel.updateTrack(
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
        TrackScreenContent(
            innerPadding = innerPadding,
            selectedLocalDate = selectedLocalDate.value,
            startTimePickerState = startTimePickerState,
            endTimePickerState = endTimePickerState,
            workErrorMessage = workErrorMessage,
            works = works.value,
            selectedWork = selectedWork.value,
            selectedTrackID = selectedTrackID,
            onSetDate = { date -> trackScreenViewModel.setDate(date) },
            selectedDateFormatted = trackScreenViewModel.selectedDateFormatted,
            formatTime = { time, is24Hour -> trackScreenViewModel.formatTime(time, is24Hour) },
            onStartTimeConfirm = { hour, minute ->
                trackScreenViewModel.setStartTime(hour, minute)
            },
            onEndTimeConfirm = { hour, minute -> trackScreenViewModel.setEndTime(hour, minute) },
            onWorkSelected = { work -> trackScreenViewModel.setSelectedWork(work) },
            descriptionTextFieldState = trackScreenViewModel.descriptionTextFieldState,
            onTrackDelete = { trackID -> trackScreenViewModel.deleteTrack(trackID) },
            onTrackDeleteComplete = { navController.popBackStack() }
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun TrackScreenContent(
    innerPadding: PaddingValues,
    selectedLocalDate: LocalDate,
    startTimePickerState: TimePickerState,
    endTimePickerState: TimePickerState,
    workErrorMessage: State<Int?>,
    works: List<Work>,
    selectedWork: Work?,
    selectedTrackID: Int?,
    onSetDate: (LocalDate) -> Unit,
    selectedDateFormatted: String,
    formatTime: (LocalTime, Boolean) -> String,
    onStartTimeConfirm: (Int, Int) -> Unit,
    onEndTimeConfirm: (Int, Int) -> Unit,
    onWorkSelected: (Work?) -> Unit,
    descriptionTextFieldState: TextFieldState,
    onTrackDelete: suspend (Int) -> Unit,
    onTrackDeleteComplete: () -> Unit,
) {
    var rememberOpenDialog by remember { mutableStateOf(false) }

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

                DatePickerInput(
                    selectedDateFormatted,
                    selectedLocalDate
                ) { date ->
                    if (date != null) {
                        onSetDate(date)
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
                    selectedStartTimeFormatted = formatTime(
                        startTimePickerState.getSelectedTime(),
                        DateFormat.is24HourFormat(LocalContext.current)
                    ),
                    onConfirm = {
                        onStartTimeConfirm(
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
                    selectedStartTimeFormatted = formatTime(
                        endTimePickerState.getSelectedTime(),
                        DateFormat.is24HourFormat(LocalContext.current)
                    ),
                    onConfirm = {
                        onEndTimeConfirm(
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
                    val worksValue = works
                    if (worksValue.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .height(64.dp)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {}
                    } else {
                        WorkPicker(
                            modifier = Modifier.padding(top = 8.dp),
                            works = works,
                            selectedWork = selectedWork,
                            onWorkSelected = onWorkSelected
                        )
                    }
                    if (workErrorMessage.value != null) {
                        Text(
                            text = stringResource(workErrorMessage.value!!),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .padding(top = 8.dp),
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
                    state = descriptionTextFieldState,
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
                            onTrackDelete(selectedTrackID)
                            rememberOpenDialog = false
                            onTrackDeleteComplete()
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
        val interactionSource = remember { MutableInteractionSource() }

        OutlinedTextField(
            value = selectedStartTimeFormatted,
            onValueChange = { },
            label = inputLabel,
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { showTimePickerModal = true }) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = stringResource(R.string.select_time)
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            interactionSource = interactionSource
        )

        if (interactionSource.collectIsPressedAsState().value) {
            showTimePickerModal = true
        }

        val tempTimePickerState = TimePickerState(
            initialHour = timePickerState.hour,
            initialMinute = timePickerState.minute,
            is24Hour = timePickerState.is24hour
        )

        val focusManager = LocalFocusManager.current

        if (showTimePickerModal) {
            TimePickerModal(
                timePickerState = tempTimePickerState,
                onDismiss = { showTimePickerModal = false; focusManager.clearFocus() },
                onConfirm = {
                    timePickerState.hour = tempTimePickerState.hour
                    timePickerState.minute = tempTimePickerState.minute
                    onConfirm()
                    showTimePickerModal = false
                    focusManager.clearFocus()
                }
            )
        }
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
        val interactionSource = remember { MutableInteractionSource() }

        OutlinedTextField(
            value = selectedDate,
            onValueChange = { },
            label = { Text(stringResource(R.string.date)) },
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { showDatePickerModal = true }) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = stringResource(R.string.date)
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            interactionSource = interactionSource
        )

        if (interactionSource.collectIsPressedAsState().value) {
            showDatePickerModal = true
        }

        val focusManager = LocalFocusManager.current

        if (showDatePickerModal) {
            DatePickerModal(
                onDateSelected = { date -> onDateSelected(date); focusManager.clearFocus() },
                onDismiss = { showDatePickerModal = false; focusManager.clearFocus() },
                selectedLocalDate = selectedLocalDate
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
fun TimePickerState.getSelectedTime(): LocalTime {
    return LocalTime.of(hour, minute)
}

@Preview
@Composable
fun TrackPreview() {
    TrackScreen(navController = rememberNavController(), Track())
}