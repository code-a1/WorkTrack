package com.codea1.worktrack.ui.settings

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.codea1.worktrack.AppTopBar
import com.codea1.worktrack.R
import com.codea1.worktrack.data.Work
import com.codea1.worktrack.ui.navigation.Home
import com.codea1.worktrack.ui.navigation.Report
import com.codea1.worktrack.ui.track.WorkPicker

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    settingsScreenViewModel: SettingsScreenViewModel = hiltViewModel()
) {
    val works = settingsScreenViewModel.works.collectAsState()
    val selectedWork = settingsScreenViewModel.selectedWork.collectAsState()

    Scaffold(
        modifier = modifier,
        bottomBar = {
            Box {
                NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
                    NavigationBarItem(
                        selected = false,
                        onClick = {
                            navController.navigate(route = Home)
                        },
                        icon = {
                            Icon(
                                Icons.Default.Home,
                                contentDescription = stringResource(R.string.home)
                            )
                        },
                        label = { Text(text = stringResource(R.string.home)) }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = {
                            navController.navigate(route = Report)
                        },
                        icon = {
                            Icon(
                                Icons.Default.QueryStats,
                                contentDescription = stringResource(R.string.report)
                            )
                        },
                        label = { Text(text = stringResource(R.string.report)) }
                    )
                    NavigationBarItem(
                        selected = true,
                        onClick = {},
                        icon = {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = stringResource(R.string.settings)
                            )
                        },
                        label = { Text(text = stringResource(R.string.settings)) }
                    )
                }
            }
        },
        topBar = {
            AppTopBar()
        }
    ) { contentPadding ->
        SettingsScreenContent(
            modifier = Modifier.padding(contentPadding),
            isCrashlyticsEnabled = settingsScreenViewModel.isCrashlyticsEnabled.collectAsState().value,
            onCrashlyticsChange = { enabled ->
                settingsScreenViewModel.setCrashlyticsEnabled(enabled)
            },
            works = works.value,
            selectedWork = selectedWork.value,
            onWorkSelected = { work -> settingsScreenViewModel.setSelectedWork(work) },
            currentLocale = settingsScreenViewModel.getApplicationLocalesTag(),
            onSetLocale = { locale -> settingsScreenViewModel.setApplicationLocales(locale) }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreenContent(
    modifier: Modifier = Modifier,
    isCrashlyticsEnabled: Boolean,
    onCrashlyticsChange: (Boolean) -> Unit,
    works: List<Work>,
    onWorkSelected: (Work?) -> Unit,
    selectedWork: Work?,
    currentLocale: String?,
    onSetLocale: (String?) -> Unit
) {
    Box(
        modifier = modifier.fillMaxWidth()
    ) {

        var showSelectLanguageModel by remember { mutableStateOf(false) }

        LazyColumn {
            item {
                Text(
                    text = stringResource(R.string.general_settings_section),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    modifier = Modifier
                        .padding(top = 16.dp, start = 16.dp)
                )
            }
            item {
                Column(
                    Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.default_work_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.default_work_description),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (works.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .height(64.dp)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.no_works_to_display),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    } else {
                        WorkPicker(
                            works = works,
                            selectedWork = selectedWork,
                            onWorkSelected = onWorkSelected,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        )
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.app_language),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(R.string.choose_a_specific_language_for_the_app),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = stringResource(R.string.app_language),
                        modifier = Modifier
                            .clickable {
                                showSelectLanguageModel = true
                            }
                            .padding(horizontal = 16.dp)
                    )
                }

            }
            item {
                Text(
                    text = stringResource(R.string.other_settings_section),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    modifier = Modifier
                        .padding(top = 16.dp, start = 16.dp)
                )
            }
            item {
                val uriHandler = LocalUriHandler.current
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.view_the_project_on_github_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(R.string.view_the_project_on_github_description),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = stringResource(R.string.view_the_project_on_github_title),
                        modifier = Modifier
                            .clickable { uriHandler.openUri("https://github.com/code-a1/WorkTrack") }
                            .padding(horizontal = 16.dp)
                    )
                }

            }
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.crashlytics_option_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(R.string.crashlytics_setting_description),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Switch(
                        checked = isCrashlyticsEnabled,
                        onCheckedChange = onCrashlyticsChange,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    val uriHandler = LocalUriHandler.current
                    Text(
                        text = "v 1.0.0",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .padding(start = 16.dp, end = 16.dp, top = 32.dp)
                    )
                    Text(
                        text = "Privacy Policy",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .clickable {
                                uriHandler.openUri("https://github.com/code-a1/WorkTrack/blob/main/Privacy.md")
                            }
                    )
                    Row {
                        Text(
                            buildAnnotatedString {
                                append("The icon of the app is provided under the ")
                                withLink(
                                    LinkAnnotation.Url(
                                        "https://www.apache.org/licenses/LICENSE-2.0.txt",
                                        TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.primary))
                                    )
                                ) {
                                    append("Apache License Version 2.0")
                                }
                            },
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }

        if (showSelectLanguageModel) {
            SelectLanguageModel(
                onConfirm = { locale ->
                    onSetLocale(locale)
                    showSelectLanguageModel = false
                },
                onDismiss = { showSelectLanguageModel = false },
                currentLocale = currentLocale
            )
        }
    }
}

@Composable
fun SelectLanguageModel(
    onDismiss: () -> Unit,
    onConfirm: (String?) -> Unit,
    currentLocale: String?
) {
    Log.d("SelectLanguageModel", "Current locale: $currentLocale")
    val availableLanguagesToLocaleMap = mapOf(
        stringResource(R.string.english) to "en",
        stringResource(R.string.italiano) to "it",
        stringResource(R.string.system_default) to null
    )
    var selectedOption by remember { mutableStateOf(currentLocale) }
    AlertDialog(
        icon = {
            Icon(Icons.Default.Language, contentDescription = "Example Icon")
        },
        title = {
            Text(text = stringResource(R.string.select_a_language))
        },
        text = {
            LazyColumn {
                items(availableLanguagesToLocaleMap.toList()) { item ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .selectable(
                                selected = (item.second == selectedOption),
                                onClick = { selectedOption = item.second },
                            )
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (item.second == selectedOption),
                            onClick = null
                        )
                        Text(
                            text = item.first,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }

                }
            }
        },
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(selectedOption)
                }
            ) {
                Text(stringResource(R.string.confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(stringResource(R.string.close))
            }
        }
    )
}

@Preview
@Composable
fun SettingsScreenPreview() {
    SettingsScreenContent(
        isCrashlyticsEnabled = true,
        onCrashlyticsChange = {},
        works = listOf(
            Work(1, "Work 1", 15.0f, 0xFF6200EE.toInt()),
            Work(2, "Work 2", 20.0f, 0xFF03DAC5.toInt())
        ),
        selectedWork = Work(1, "Work 1", 15.0f, 0xFF6200EE.toInt()),
        onWorkSelected = {},
        currentLocale = "en",
        onSetLocale = {}
    )
}

@Preview
@Composable
fun SelectLanguageModelPreview(
    onDismiss: () -> Unit = {},
    onConfirm: (String?) -> Unit = {},
    currentLocale: String? = "en"
) {
    SelectLanguageModel(onDismiss = onDismiss, onConfirm = onConfirm, currentLocale = currentLocale)
}