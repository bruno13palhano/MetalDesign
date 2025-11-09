package com.bruno13palhano.metaldesign.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruno13palhano.domain.model.Project
import com.bruno13palhano.metaldesign.R
import com.bruno13palhano.metaldesign.ui.factory.ViewModelFactoryEntryPoint
import com.bruno13palhano.metaldesign.ui.factory.assistedViewModel
import com.bruno13palhano.metaldesign.ui.shared.rememberFlowWithLifecycle
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = assistedViewModel(
        state = HomeState(),
        entryPoint = ViewModelFactoryEntryPoint::class.java,
        factorySelector = { entryPoint, state ->
            entryPoint.homeViewModelFactory().create(state = state)
        }
    ),
    onOpenProject: (id: String) -> Unit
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
                            withDismissAction = true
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
    onEvent: (event: HomeEvent) -> Unit
) {
    Scaffold(
        modifier = Modifier.testTag("HomeScreen"),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.app_name)) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                modifier = Modifier.testTag("HomeFab"),
                onClick = { onEvent(HomeEvent.ToggleNewProjectDialog) }
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = stringResource(id = R.string.new_project_button)
                )
            }
        },
        snackbarHost = {
            SnackbarHost(
                modifier = Modifier.testTag("SnackbarHost"),
                hostState = snackbarHostState
            )
        }
    ) {
        LazyColumn(
            modifier = Modifier
                .padding(it)
                .testTag("ProjectList"),
            contentPadding = PaddingValues(4.dp)
        ) {
            items(items = state.projects, key = { project -> project.id} ) { project ->
                ListItem(
                    modifier = Modifier
                        .clickable { onEvent(HomeEvent.OpenProject(id = project.id)) }
                        .padding(4.dp)
                        .fillMaxWidth()
                        .testTag("ProjectListItem"),
                    headlineContent = { Text(text = project.name) },
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomePreview() {
    val projects: MutableList<Project> = mutableListOf()

    for (i in 1 .. 14) {
        projects.add(
            Project(
                id = i.toString(),
                name = "Gate $i",
                shapes = listOf(),
                createdAt = 1L
            )
        )
    }

    MaterialTheme {
        HomeContent(
            snackbarHostState = SnackbarHostState(),
            state = HomeState(projects = projects),
            onEvent = {}
        )
    }
}