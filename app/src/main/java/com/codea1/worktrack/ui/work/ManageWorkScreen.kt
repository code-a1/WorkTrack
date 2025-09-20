package com.codea1.worktrack.ui.work

import android.text.TextUtils
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.insert
import androidx.compose.foundation.text.input.then
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ColorLens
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
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.star
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.codea1.worktrack.R
import com.codea1.worktrack.ui.navigation.Home
import com.codea1.worktrack.ui.navigation.New
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageWorkScreen(
    navController: NavHostController,
    newWork: New,
    manageWorkScreenViewModel: ManageWorkScreenViewModel = hiltViewModel()
) {

    val workID = newWork.id
    if (workID != null) {
        manageWorkScreenViewModel.setCurrentWork(workID)
    }

    val selectedIndex = manageWorkScreenViewModel.selectedIndex.collectAsState()
    val workNameError = manageWorkScreenViewModel.workNameError.collectAsState()
    val hourlyRateError = manageWorkScreenViewModel.hourlyRateError.collectAsState()
    val colorError = manageWorkScreenViewModel.colorError.collectAsState()

    var rememberOpenDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (workID != null) stringResource(R.string.edit_work) else stringResource(
                            R.string.new_work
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
                            if (workID != null) {
                                if (manageWorkScreenViewModel.insertWork(
                                        update = true,
                                        id = workID
                                    )
                                ) {
                                    navController.popBackStack()
                                }
                            } else {
                                if (manageWorkScreenViewModel.insertWork(update = false)) {
                                    navController.popBackStack()
                                }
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
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Work,
                        contentDescription = stringResource(R.string.work),
                        modifier = Modifier.padding(end = 16.dp)
                    )
                    OutlinedTextField(
                        state = manageWorkScreenViewModel.workNameState,
                        label = { Text(stringResource(R.string.work_name)) },
                        lineLimits = TextFieldLineLimits.SingleLine,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier
                            .fillMaxWidth(),
                        isError = workNameError.value != null,
                        supportingText = {
                            if (workNameError.value != null) {
                                Text(
                                    text = stringResource(workNameError.value!!),
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                        },
                    )
                }
            }
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AttachMoney,
                        contentDescription = stringResource(R.string.hourly_rate),
                        modifier = Modifier.padding(end = 16.dp)
                    )
                    OutlinedTextField(
                        state = manageWorkScreenViewModel.hourlyRateState,
                        label = { Text(stringResource(R.string.hourly_rate)) },
                        lineLimits = TextFieldLineLimits.SingleLine,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        inputTransformation = InputTransformation.then(OnlyTwoDigitsTransformation()),
                        outputTransformation = {
                            if (length > 0 && (charAt(0) == '.' || charAt(0) == ','))
                                insert(0, "0")
                            when {
                                length == 0 -> {
                                    append("0.00")
                                }

                                TextUtils.indexOf(asCharSequence(), '.') == -1 && TextUtils.indexOf(
                                    asCharSequence(),
                                    ','
                                ) == -1 -> {
                                    append(".00")
                                }

                                TextUtils.indexOf(
                                    asCharSequence(),
                                    ','
                                ) == length - 1 || TextUtils.indexOf(
                                    asCharSequence(),
                                    '.'
                                ) == length - 1 -> {
                                    append("00")
                                }

                                TextUtils.indexOf(
                                    asCharSequence(),
                                    ','
                                ) == length - 2 || TextUtils.indexOf(
                                    asCharSequence(),
                                    '.'
                                ) == length - 2 -> {
                                    append("0")
                                }

                                else -> {

                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth(),
                        isError = hourlyRateError.value != null,
                        supportingText = {
                            if (hourlyRateError.value != null) {
                                Text(
                                    text = stringResource(hourlyRateError.value!!),
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                        }
                    )
                }
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ColorLens,
                        contentDescription = stringResource(R.string.color),
                        modifier = Modifier.padding(end = 16.dp)
                    )
                    Text(
                        text = stringResource(R.string.select_color),
                        color = if (colorError.value != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            item {
                ColorPicker(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    colorList = manageWorkScreenViewModel.colorList,
                    selectedIndex = selectedIndex.value
                ) {
                    manageWorkScreenViewModel.setSelectedIndex(it)
                }
            }

            if (colorError.value != null) {
                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(colorError.value!!),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .align(Alignment.Center),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            if (workID != null) {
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
                                contentDescription = stringResource(R.string.delete_work),
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(text = stringResource(R.string.delete_work))
                        }
                    }
                }
            }
        }
        if (rememberOpenDialog && workID != null) {
            AlertDialog(
                icon = {
                    Icon(
                        Icons.Outlined.DeleteForever,
                        contentDescription = stringResource(R.string.delete_work),
                    )
                },
                title = {
                    Text(
                        text = stringResource(
                            R.string.delete_work_popup_title,
                            manageWorkScreenViewModel.workNameState.text
                        )
                    )
                },
                text = {
                    Text(text = stringResource(R.string.delete_work_popup_message))
                },
                onDismissRequest = {
                    rememberOpenDialog = false
                },
                confirmButton = {
                    Button(
                        onClick = {
                            CoroutineScope(Dispatchers.Main).launch {
                                manageWorkScreenViewModel.deleteWork(workID)
                                rememberOpenDialog = false
                                navController.navigate(Home)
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
fun ColorPicker(
    modifier: Modifier = Modifier,
    colorList: List<Color>,
    selectedIndex: Int,
    updateSelectedColorIndex: (Int) -> Unit
) {

    Column(
        modifier = modifier
    ) {
        for (i in 0..colorList.size) {
            if (i % 3 == 0) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (j in 0..2) {
                        if (i + j < colorList.size) {
                            SingleColorPicker(
                                color = colorList[i + j],
                                onClick = {
                                    if (selectedIndex == i + j) updateSelectedColorIndex(-1) else updateSelectedColorIndex(
                                        i + j
                                    )
                                },
                                selected = selectedIndex == i + j
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SingleColorPicker(
    color: Color,
    onClick: () -> Unit,
    selected: Boolean
) {
    val shapeA = remember {
        RoundedPolygon(
            6,
            rounding = CornerRounding(0.2f)
        )
    }
    val shapeB = remember {
        RoundedPolygon.star(
            8,
            rounding = CornerRounding(0.9f)
        )
    }
    val morph = remember {
        Morph(shapeA, shapeB)
    }

    val morphShape = MorphPolygonShape(
        morph, animateFloatAsState(
            targetValue = if (selected) 1f else 0f,
            animationSpec = spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium)
        ).value
    )

    Box(
        modifier = Modifier
            .size(80.dp)
            .padding(8.dp)
            .clip(morphShape)
            .background(color)
            .clickable(onClick = onClick)
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = morphShape
            )
    )
}

@Preview
@Composable
fun ColorPickerPreview() {
    var selectedIndex by remember { mutableIntStateOf(-1) }
    ColorPicker(
        colorList = listOf(
            Color(0xFFF44336),
            Color(0xFF2196F3),
            Color(0xFFFFEB3B),
            Color(0xFF673AB7),
            Color(0xFFFF9800),
            Color(0xFF4CAF50)
        ),
        selectedIndex = selectedIndex
    ) {
        selectedIndex = it
    }
}