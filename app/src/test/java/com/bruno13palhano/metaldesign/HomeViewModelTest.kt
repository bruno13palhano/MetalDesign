package com.bruno13palhano.metaldesign

import app.cash.turbine.test
import com.bruno13palhano.domain.model.Project
import com.bruno13palhano.domain.usecase.GetProjectsUseCase
import com.bruno13palhano.domain.usecase.SaveProjectUseCase
import com.bruno13palhano.metaldesign.ui.home.HomeEvent
import com.bruno13palhano.metaldesign.ui.home.HomeSideEffect
import com.bruno13palhano.metaldesign.ui.home.HomeState
import com.bruno13palhano.metaldesign.ui.home.HomeViewModel
import com.google.common.truth.Truth.assertThat
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import java.lang.Exception
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private lateinit var viewModel: HomeViewModel

    @MockK
    lateinit var saveProjectUseCase: SaveProjectUseCase

    @MockK
    lateinit var getProjectsUseCase: GetProjectsUseCase

    private val initialState = HomeState()

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        Dispatchers.setMain(StandardTestDispatcher())
        viewModel =
            HomeViewModel(
                getProjectsUseCase = getProjectsUseCase,
                saveProjectUseCase = saveProjectUseCase,
                dispatcherIO = Dispatchers.IO,
                initialState = initialState,
            )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `Initial state should equal provided initial state`() = runTest {
        val state = viewModel.container.state.value
        assertThat(state).isEqualTo(initialState)
    }

    @Test
    fun `UpdateNewProjectName should update state`() = runTest {
        val expected = "Project 1"

        viewModel.container.state.test {
            skipItems(1)
            viewModel.onEvent(event = HomeEvent.UpdateNewProjectName(name = expected))
            val state = awaitItem()
            assertThat(state.newProjectName).isEqualTo(expected)
            assertThat(state.isNewProjectNameInvalid).isFalse()
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `UpdateNewProjectName with empty string should mark invalid`() = runTest {
        viewModel.container.state.test {
            skipItems(1)
            viewModel.onEvent(event = HomeEvent.UpdateNewProjectName(name = ""))
            val state = awaitItem()
            assertThat(state.newProjectName).isEmpty()
            assertThat(state.isNewProjectNameInvalid).isTrue()
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `UpdateNewProjectName with blank string should mark invalid`() = runTest {
        viewModel.container.state.test {
            skipItems(1)
            viewModel.onEvent(event = HomeEvent.UpdateNewProjectName(name = " "))
            val state = awaitItem()
            assertThat(state.newProjectName).isEqualTo(" ")
            assertThat(state.isNewProjectNameInvalid).isTrue()
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `ToggleNewProjectDialog should invert visibility`() = runTest {
        viewModel.container.state.test {
            skipItems(1)
            viewModel.onEvent(event = HomeEvent.ToggleNewProjectDialog)
            assertThat(awaitItem().isNewProjectDialogVisible).isTrue()
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `HideKeyboardAndClearFocus should emit HideKeyboardAndClearFocus side effect`() = runTest {
        viewModel.container.sideEffect.test {
            viewModel.onEvent(event = HomeEvent.HideKeyboardAndClearFocus)
            assertThat(awaitItem()).isEqualTo(HomeSideEffect.HideKeyboardAndClearFocus)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `LoadProjects success should load all projects`() = runTest {
        val mainDispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(mainDispatcher)

        val projects =
            listOf(
                Project("1", "P1", emptyList(), 1L),
                Project("2", "P1", emptyList(), 1L),
            )

        coEvery { getProjectsUseCase() } returns projects

        viewModel.container.state.test {
            skipItems(1)
            viewModel.onEvent(event = HomeEvent.LoadProjects)

            assertThat(awaitItem().isLoading).isTrue()
            testScheduler.advanceUntilIdle()

            val state = awaitItem()
            assertThat(state.isLoading).isFalse()
            assertThat(state.projects).isEqualTo(projects)

            cancelAndConsumeRemainingEvents()
        }

        coVerify(exactly = 1) { getProjectsUseCase() }
    }

    @Test
    fun `LoadProjects failure should emit ShowError side effect`() = runTest {
        val mainDispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(mainDispatcher)

        coEvery { getProjectsUseCase() } throws Exception()

        viewModel.container.sideEffect.test {
            viewModel.container.state.test {
                skipItems(1)
                viewModel.onEvent(event = HomeEvent.LoadProjects)
                assertThat(awaitItem().isLoading).isTrue()

                testScheduler.advanceUntilIdle()
                assertThat(awaitItem().isLoading).isFalse()
            }

            assertThat(awaitItem()).isEqualTo(HomeSideEffect.ShowError)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `OpenProject should emit NavigateToProject`() = runTest {
        val id = "1"
        viewModel.container.sideEffect.test {
            viewModel.onEvent(event = HomeEvent.OpenProject(id = id))
            assertThat(awaitItem()).isEqualTo(HomeSideEffect.NavigateToProject(id = id))
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `NewProject should call saveProjectUseCase`() = runTest {
        coEvery { saveProjectUseCase(any()) } returns Unit

        viewModel.container.state.test {
            viewModel.onEvent(event = HomeEvent.NewProject)
            awaitItem()
            cancelAndConsumeRemainingEvents()
        }

        coVerify(exactly = 1) { saveProjectUseCase(any()) }
    }
}
