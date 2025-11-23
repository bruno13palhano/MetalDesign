package com.bruno13palhano.metaldesign.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruno13palhano.data.model.Project
import com.bruno13palhano.metaldesign.R
import com.bruno13palhano.metaldesign.ui.factory.ViewModelFactoryEntryPoint
import com.bruno13palhano.metaldesign.ui.factory.assistedViewModel
import com.bruno13palhano.metaldesign.ui.shared.clearFocusOnKeyboardDismiss
import com.bruno13palhano.metaldesign.ui.shared.rememberFlowWithLifecycle
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    viewModel: HomeViewModel =
        assistedViewModel(
            state = HomeState(),
            entryPoint = ViewModelFactoryEntryPoint::class.java,
            factorySelector = { entryPoint, state ->
                entryPoint.homeViewModelFactory().create(state = state)
            },
        ),
    onOpenProject: (id: String) -> Unit,
) {
    val state by viewModel.container.state.collectAsStateWithLifecycle()
    val sideEffect = rememberFlowWithLifecycle(flow = viewModel.container.sideEffect)

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val invalidFieldMessage = stringResource(id = R.string.invalid_field)

    LaunchedEffect(Unit) {
        viewModel.onEvent(event = HomeEvent.LoadProjects)

        sideEffect.collect { effect ->
            when (effect) {
                is HomeSideEffect.NavigateToProject -> onOpenProject(effect.id)

                HomeSideEffect.ShowError -> {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = invalidFieldMessage,
                            withDismissAction = true,
                        )
                    }
                }

                HomeSideEffect.HideKeyboardAndClearFocus -> {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                }
            }
        }
    }

    HomeContent(snackbarHostState = snackbarHostState, state = state, onEvent = viewModel::onEvent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    snackbarHostState: SnackbarHostState,
    state: HomeState,
    onEvent: (event: HomeEvent) -> Unit,
) {
    Scaffold(
        modifier = Modifier.testTag("HomeScreen"),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.app_name)) },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                modifier = Modifier.testTag("HomeFab"),
                onClick = { onEvent(HomeEvent.ToggleNewProjectDialog) },
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = stringResource(id = R.string.new_project_button),
                )
            }
        },
        snackbarHost = {
            SnackbarHost(
                modifier = Modifier.testTag("SnackbarHost"),
                hostState = snackbarHostState,
            )
        },
    ) {
        LazyColumn(
            modifier =
            Modifier
                .padding(it)
                .testTag("ProjectList"),
            contentPadding = PaddingValues(4.dp),
        ) {
            items(items = state.projects, key = { project -> project.id }) { project ->
                ElevatedCard(
                    onClick = { onEvent(HomeEvent.OpenProject(id = project.id)) },
                    modifier =
                    Modifier
                        .padding(4.dp)
                        .fillMaxWidth()
                        .testTag("ProjectListItem"),
                ) {
                    Text(
                        modifier = Modifier.padding(16.dp),
                        text = project.name,
                    )
                }
            }
        }
        AnimatedVisibility(visible = state.isNewProjectDialogVisible) {
            NewProjectInputDialog(
                modifier = Modifier.testTag("NewProjectInputDialog"),
                name = state.newProjectName,
                onNameChange = { name ->
                    onEvent(HomeEvent.UpdateNewProjectName(name = name))
                },
                onConfirm = { onEvent(HomeEvent.NewProject) },
                onDismissRequest = { onEvent(HomeEvent.ToggleNewProjectDialog) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewProjectInputDialog(
    modifier: Modifier = Modifier,
    name: String,
    onNameChange: (name: String) -> Unit,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    BasicAlertDialog(onDismissRequest = onDismissRequest) {
        Surface(
            modifier = modifier.wrapContentWidth().wrapContentHeight(),
            shape = MaterialTheme.shapes.large,
            tonalElevation = AlertDialogDefaults.TonalElevation,
        ) {
            Column(
                modifier =
                Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    text = stringResource(id = R.string.new_project),
                )
                Spacer(modifier = Modifier.height(24.dp))
                OutlinedTextField(
                    modifier =
                    Modifier
                        .padding(8.dp)
                        .fillMaxWidth()
                        .clearFocusOnKeyboardDismiss(),
                    value = name,
                    onValueChange = onNameChange,
                    label = {
                        Text(text = stringResource(id = R.string.name))
                    },
                    placeholder = {
                        Text(text = stringResource(id = R.string.name_placeholder))
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        defaultKeyboardAction(imeAction = ImeAction.Done)
                    }),
                )
                Row(
                    modifier =
                    Modifier
                        .padding(top = 16.dp, end = 8.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Button(
                        modifier = Modifier.padding(end = 4.dp),
                        onClick = onDismissRequest,
                    ) {
                        Text(text = stringResource(id = R.string.cancel))
                    }
                    Button(
                        modifier = Modifier.padding(start = 4.dp),
                        onClick = onConfirm,
                    ) {
                        Text(text = stringResource(id = R.string.ok))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomePreview() {
    val projects: MutableList<Project> = mutableListOf()

    for (i in 1..14) {
        projects.add(
            Project(
                id = i.toString(),
                name = "Gate $i",
                shapes = listOf(),
                createdAt = 1L,
            ),
        )
    }

    MaterialTheme {
        HomeContent(
            snackbarHostState = SnackbarHostState(),
            state = HomeState(projects = projects, isNewProjectDialogVisible = false),
            onEvent = {},
        )
    }
}
