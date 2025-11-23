package com.bruno13palhano.metaldesign.ui.drawing

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ClearAll
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruno13palhano.metaldesign.R
import com.bruno13palhano.metaldesign.ui.factory.ViewModelFactoryEntryPoint
import com.bruno13palhano.metaldesign.ui.factory.assistedViewModel
import com.bruno13palhano.metaldesign.ui.shared.VertMenu
import com.bruno13palhano.metaldesign.ui.shared.rememberFlowWithLifecycle
import kotlin.math.abs
import kotlin.math.min
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawingScreen(
    viewModel: DrawingViewModel =
        assistedViewModel(
            state = DrawingState(),
            entryPoint = ViewModelFactoryEntryPoint::class.java,
            factorySelector = { entryPoint, state ->
                entryPoint.drawingViewModelFactory().create(state = state)
            },
        ),
    id: String,
    onOpenMaterials: () -> Unit,
    onOpenCostSummary: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.container.state.collectAsStateWithLifecycle()
    val sideEffect = rememberFlowWithLifecycle(flow = viewModel.container.sideEffect)

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val totalCostMessage = stringResource(id = R.string.total_cost)
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_STOP) {
                    viewModel.onEvent(event = DrawingEvent.OnSaveProject)
                }
            }

        lifecycleOwner.lifecycle.addObserver(observer = observer)

        onDispose { lifecycleOwner.lifecycle.removeObserver(observer = observer) }
    }

    val exportLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/json"),
        ) { uri: Uri? ->
            uri?.let {
                context.contentResolver.openOutputStream(it)?.let { stream ->
                    viewModel.onEvent(event = DrawingEvent.OnExportProject(stream = stream))
                }
            }
        }

    LaunchedEffect(Unit) {
        viewModel.onEvent(event = DrawingEvent.OnLoadCurrentProject(id = id))
        sideEffect.collect { effect ->
            when (effect) {
                is DrawingSideEffect.ShowMessage -> {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = effect.message,
                            withDismissAction = true,
                        )
                    }
                }

                is DrawingSideEffect.ExportJson -> {
                    exportLauncher.launch("project.json")
                }

                is DrawingSideEffect.ShowCost -> {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = "$totalCostMessage ${effect.value}".format(".%f"),
                            withDismissAction = true,
                        )
                    }
                }

                DrawingSideEffect.NavigateToMaterials -> {
                    scope.launch { onOpenMaterials() }
                }

                DrawingSideEffect.NavigateToCostSummary -> {
                    scope.launch { onOpenCostSummary() }
                }

                DrawingSideEffect.NavigateBack -> {
                    scope.launch { onBack() }
                }
            }
        }
    }

    DrawingContent(
        snackbarHostState = snackbarHostState,
        state = state,
        onEvent = viewModel::onEvent,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawingContent(
    snackbarHostState: SnackbarHostState,
    state: DrawingState,
    onEvent: (event: DrawingEvent) -> Unit,
) {
    val items =
        mapOf(
            DrawingVertMenuOptions.NAVIGATE_TO_MATERIALS to stringResource(id = R.string.materials),
            DrawingVertMenuOptions.NAVIGATE_TO_COST_SUMMARY to
                stringResource(id = R.string.cost_summary),
        )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text =
                        stringResource(id = R.string.drawing) + " - ${state.currentProject?.name}",
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onEvent(DrawingEvent.OnNavigateBack) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(id = R.string.navigate_back),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onEvent(DrawingEvent.OnToggleVertMenu) }) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = stringResource(id = R.string.options_menu),
                        )

                        VertMenu(
                            items = items,
                            expanded = state.isVertMenuVisible,
                            onDismissRequest = { onEvent(DrawingEvent.OnToggleVertMenu) },
                            onItemClick = { option ->
                                when (option) {
                                    DrawingVertMenuOptions.NAVIGATE_TO_MATERIALS -> {
                                        onEvent(DrawingEvent.OnOpenMaterials)
                                    }
                                    DrawingVertMenuOptions.NAVIGATE_TO_COST_SUMMARY -> {
                                        onEvent(DrawingEvent.OnOpenCostSummary)
                                    }
                                }
                            },
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            DrawingToolBar(
                tools = state.tools,
                currentTool = state.currentTool,
                gridEnabled = state.gridEnabled,
                snapEnabled = state.snapToGrid,
                onToolSelected = { onEvent(DrawingEvent.OnToolSelected(it)) },
                onToggleGrid = { onEvent(DrawingEvent.OnToggleGrid) },
                onToggleSnap = { onEvent(DrawingEvent.OnToggleSnap) },
                onClear = { onEvent(DrawingEvent.OnClear) },
            )

            Canvas(
                modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color.White)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { onEvent(DrawingEvent.OnDragStart(it)) },
                            onDrag = { change, _ ->
                                onEvent(DrawingEvent.OnDrag(change.position))
                            },
                            onDragEnd = { onEvent(DrawingEvent.OnDragEnd) },
                        )
                    },
            ) {
                if (state.gridEnabled) {
                    val step = state.gridSizePx
                    for (x in 0..size.width.toInt() step step.toInt()) {
                        drawLine(
                            Color.LightGray.copy(alpha = 0.5f),
                            Offset(x.toFloat(), 0f),
                            Offset(x.toFloat(), size.height),
                        )
                    }
                    for (y in 0..size.height.toInt() step step.toInt()) {
                        drawLine(
                            Color.LightGray.copy(alpha = 0.5f),
                            Offset(0f, y.toFloat()),
                            Offset(size.width, y.toFloat()),
                        )
                    }
                }

                state.shapes.forEach { s ->
                    when (s.type) {
                        DrawTool.Line ->
                            drawLine(
                                Color.Black,
                                Offset(s.startX, s.startY),
                                Offset(s.endX, s.endY),
                                strokeWidth = 3f,
                            )

                        DrawTool.Rectangle -> {
                            val left = min(s.startX, s.endX)
                            val top = min(s.startY, s.endY)
                            val w = abs(s.endX - s.startX)
                            val h = abs(s.endY - s.startY)
                            drawRect(
                                Color.Black,
                                topLeft = Offset(left, top),
                                size = Size(w, h),
                                style = Stroke(3f),
                            )
                        }

                        DrawTool.Freehand -> {
                            val path =
                                Path().apply {
                                    s.pathPoints.firstOrNull()?.let { moveTo(it.x, it.y) }
                                    s.pathPoints.drop(1).forEach { lineTo(it.x, it.y) }
                                }
                            drawPath(path, Color.Black, style = Stroke(3f))
                        }

                        else -> {}
                    }
                }

                state.preview?.let { p ->
                    when (p.type) {
                        DrawTool.Line ->
                            drawLine(
                                Color.Blue,
                                Offset(p.startX, p.startY),
                                Offset(p.endX, p.endY),
                                strokeWidth = 2f,
                            )

                        DrawTool.Rectangle -> {
                            val left = min(p.startX, p.endX)
                            val top = min(p.startY, p.endY)
                            val w = abs(p.endX - p.startX)
                            val h = abs(p.endY - p.startY)
                            drawRect(
                                Color.Blue.copy(alpha = 0.3f),
                                topLeft = Offset(left, top),
                                size = Size(w, h),
                            )
                        }

                        DrawTool.Freehand -> {
                            val path =
                                Path().apply {
                                    p.pathPoints.firstOrNull()?.let { moveTo(it.x, it.y) }
                                    p.pathPoints.drop(1).forEach { lineTo(it.x, it.y) }
                                }
                            drawPath(path, Color.Blue, style = Stroke(2f))
                        }

                        else -> {}
                    }
                }
            }
        }
    }
}

@Composable
fun DrawingToolBar(
    tools: List<ToolItem>,
    currentTool: DrawTool,
    gridEnabled: Boolean,
    snapEnabled: Boolean,
    onToolSelected: (drawTool: DrawTool) -> Unit,
    onToggleGrid: () -> Unit,
    onToggleSnap: () -> Unit,
    onClear: () -> Unit,
) {
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier =
            Modifier
                .horizontalScroll(rememberScrollState())
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tools.forEach { tool ->
                ToolButton(
                    selected = currentTool == tool.drawTool,
                    icon = tool.icon,
                    label = stringResource(id = tool.name),
                    onClick = { onToolSelected(tool.drawTool) },
                )
            }
        }

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(modifier = Modifier.weight(1f))

            ToolButtonToggle(
                enabled = gridEnabled,
                label = stringResource(id = R.string.grid),
                onToggle = onToggleGrid,
            )

            ToolButtonToggle(
                enabled = snapEnabled,
                label = stringResource(id = R.string.snap),
                onToggle = onToggleSnap,
            )

            ToolButton(
                selected = false,
                icon = Icons.Outlined.ClearAll,
                label = stringResource(id = R.string.clear_all),
                onClick = onClear,
            )
        }
    }
}

@Composable
fun ToolButton(selected: Boolean, icon: ImageVector, label: String, onClick: () -> Unit) {
    val color =
        if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        } else {
            Color.Transparent
        }

    IconButton(
        onClick = onClick,
        colors = IconButtonDefaults.iconButtonColors(containerColor = color),
    ) {
        Icon(icon, contentDescription = label)
    }
}

@Composable
fun ToolButtonToggle(enabled: Boolean, label: String, onToggle: () -> Unit) {
    val background =
        if (enabled) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        } else {
            Color.Transparent
        }

    Text(
        text = label,
        modifier =
        Modifier
            .background(background, RoundedCornerShape(6.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .pointerInput(Unit) {
                detectTapGestures { onToggle() }
            },
    )
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
private fun DrawingPreview() {
    MaterialTheme {
        DrawingContent(
            snackbarHostState = SnackbarHostState(),
            state = DrawingState(isVertMenuVisible = true),
            onEvent = {},
        )
    }
}
