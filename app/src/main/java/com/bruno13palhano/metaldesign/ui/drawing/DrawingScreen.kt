package com.bruno13palhano.metaldesign.ui.drawing

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ClearAll
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruno13palhano.metaldesign.R
import com.bruno13palhano.metaldesign.ui.factory.ViewModelFactoryEntryPoint
import com.bruno13palhano.metaldesign.ui.factory.assistedViewModel
import com.bruno13palhano.metaldesign.ui.shared.rememberFlowWithLifecycle
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawingScreen(
    viewModel: DrawingViewModel = assistedViewModel(
        state = DrawingState(),
        entryPoint = ViewModelFactoryEntryPoint::class.java,
        factorySelector = { entryPoint, state ->
            entryPoint.drawingViewModelFactory().create(state = state)
        }
    ),
    onOpenMaterials: () -> Unit,
    onOpenCostSummary: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.container.state.collectAsStateWithLifecycle()
    val sideEffect = rememberFlowWithLifecycle(flow = viewModel.container.sideEffect)

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        sideEffect.collect { effect ->
            when (effect) {
                is DrawingSideEffect.ShowMessage -> {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = effect.message,
                            withDismissAction = true
                        )
                    }
                }

                DrawingSideEffect.ToggleToolsMenu -> {
                    scope.launch {
                        if (drawerState.isOpen) drawerState.close()
                        else drawerState.open()
                    }
                }
            }
        }
    }

    DrawingContent(
        snackbarHostState = snackbarHostState,
        state = state,
        drawerState = drawerState,
        onEvent = viewModel::onEvent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawingContent(
    snackbarHostState: SnackbarHostState,
    state: DrawingState,
    drawerState: DrawerState,
    onEvent: (event: DrawingEvent) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Drawing") },
                navigationIcon = {
                    IconButton(onClick = { onEvent(DrawingEvent.OnToggleToolsMenu) }) {
                        Icon(
                            imageVector = Icons.Outlined.Menu,
                            contentDescription = null
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        ToolsMenu(
            modifier = Modifier.padding(padding),
            drawerState = drawerState,
            currentTool = state.currentTool,
            tools = state.tools,
            onItemClick = {
                onEvent(DrawingEvent.OnToolSelected(tool = it))
            },
            onClear = { onEvent(DrawingEvent.OnClear) }
        ) {
            Row(Modifier.fillMaxSize()) {
                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(Color.White)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { onEvent(DrawingEvent.OnDragStart(it)) },
                                onDrag = { change, _ -> onEvent(DrawingEvent.OnDrag(change.position)) },
                                onDragEnd = { onEvent(DrawingEvent.OnDragEnd) }
                            )
                        }
                ) {
                    if (state.gridEnabled) {
                        val step = state.gridSizePx
                        for (x in 0..size.width.toInt() step step.toInt()) {
                            drawLine(
                                Color.LightGray.copy(alpha = 0.5f),
                                Offset(x.toFloat(), 0f),
                                Offset(x.toFloat(), size.height)
                            )
                        }
                        for (y in 0..size.height.toInt() step step.toInt()) {
                            drawLine(
                                Color.LightGray.copy(alpha = 0.5f),
                                Offset(0f, y.toFloat()),
                                Offset(size.width, y.toFloat())
                            )
                        }
                    }

                    state.shapes.forEach { s ->
                        when (s.type) {
                            DrawTool.Line -> drawLine(
                                Color.Black,
                                Offset(s.startX, s.startY),
                                Offset(s.endX, s.endY),
                                strokeWidth = 3f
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
                                    style = Stroke(3f)
                                )
                            }

                            DrawTool.Freehand -> {
                                val path = Path().apply {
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
                            DrawTool.Line -> drawLine(
                                Color.Blue,
                                Offset(p.startX, p.startY),
                                Offset(p.endX, p.endY),
                                strokeWidth = 2f
                            )

                            DrawTool.Rectangle -> {
                                val left = min(p.startX, p.endX)
                                val top = min(p.startY, p.endY)
                                val w = abs(p.endX - p.startX)
                                val h = abs(p.endY - p.startY)
                                drawRect(
                                    Color.Blue.copy(alpha = 0.3f),
                                    topLeft = Offset(left, top),
                                    size = Size(w, h)
                                )
                            }

                            DrawTool.Freehand -> {
                                val path = Path().apply {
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
}

@Composable
fun ToolsMenu(
    modifier: Modifier = Modifier,
    drawerState: DrawerState,
    currentTool: DrawTool,
    tools: List<ToolItem>,
    onItemClick: (drawTool: DrawTool) -> Unit,
    onClear: () -> Unit,
    content: @Composable () -> Unit
) {
    val orientation = LocalConfiguration.current.orientation
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        modifier = modifier,
        drawerState = drawerState,
        gesturesEnabled = false,
        drawerContent = {
            ModalDrawerSheet(
                modifier = if (orientation == Configuration.ORIENTATION_PORTRAIT) {
                    Modifier.fillMaxWidth(.78F)
                } else {
                    Modifier
                },
                drawerShape = RectangleShape,
            ) {
                LazyColumn {
                    stickyHeader {
                        Text(
                            modifier = Modifier
                                .padding(start = 24.dp, bottom = 24.dp)
                                .fillMaxWidth(),
                            text = stringResource(id = R.string.tools),
                            textAlign = TextAlign.Start,
                            style = MaterialTheme.typography.titleLarge
                        )

                        HorizontalDivider()
                    }

                    items(items = tools) { tool ->
                        NavigationDrawerItem(
                            shape = RoundedCornerShape(0, 50, 50, 0),
                            icon = { Icon(imageVector = tool.icon, contentDescription = null) },
                            label = { Text(text = stringResource(id = tool.name)) },
                            selected = tool.drawTool == currentTool,
                            onClick = {
                                onItemClick(tool.drawTool)
                                scope.launch { drawerState.close() }
                            }
                        )
                    }

                    item {
                        HorizontalDivider()

                        NavigationDrawerItem(
                            shape = RoundedCornerShape(0, 50, 50, 0),
                            icon = { Icon(imageVector = Icons.Outlined.ClearAll, contentDescription = null) },
                            label = { Text(text = stringResource(id = R.string.clear_all)) },
                            selected = false,
                            onClick = {
                                onClear()
                                scope.launch { drawerState.close() }
                            }
                        )
                    }
                }
            }
        },
        content = content
    )
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
private fun DrawingPreview() {
    MaterialTheme {
        DrawingContent(
            snackbarHostState = SnackbarHostState(),
            drawerState = DrawerState(initialValue = DrawerValue.Open),
            state = DrawingState(),
            onEvent = {}
        )
    }
}