package de.flowtron.sokoban.ui.game

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import de.flowtron.sokoban.ui.theme.gameWorldDark
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.flowtron.sokoban.R
import de.flowtron.sokoban.game.Cell
import de.flowtron.sokoban.game.Coordinates
import de.flowtron.sokoban.game.LevelData
import de.flowtron.sokoban.game.MovementHistory
import de.flowtron.sokoban.game.isPlayer
import de.flowtron.sokoban.room.RoomHolder
import de.flowtron.sokoban.safeLaunch
import de.flowtron.sokoban.state.GameDataInfo
import de.flowtron.sokoban.state.GameToolStateFlow
import de.flowtron.sokoban.state.Renderer
import de.flowtron.sokoban.state.Renderer.BOTH
import de.flowtron.sokoban.state.Renderer.DRAW
import de.flowtron.sokoban.state.Renderer.TEXT1
import de.flowtron.sokoban.state.Renderer.TEXT2
import de.flowtron.sokoban.state.StateFlowHolder
import de.flowtron.sokoban.ui.models.GameViewModel
import de.flowtron.sokoban.ui.theme.gameWorldLight

@Composable
fun VisualDataRender(
    stateFlowHolder: StateFlowHolder,
    roomHolder: RoomHolder,
    gameViewModel: GameViewModel,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    val currentScale by stateFlowHolder.scaleStateFlow.scale.collectAsStateWithLifecycle()
    val currentLevelData by stateFlowHolder.levelDataStateFlow.levelData.collectAsStateWithLifecycle()
    val currentCoordinates by stateFlowHolder.coordinatesStateFlow.coordinates.collectAsStateWithLifecycle()
    val currentGameDataInfo by stateFlowHolder.gameDataInfoStateFlow.gameDataInfo.collectAsStateWithLifecycle()
    val currentGameTool by stateFlowHolder.gameToolStateFlow.interactionMode.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()

    if (currentLevelData != null && currentCoordinates != null) {
        // we see the square region of scale/2 +/- curCoordinates
        OurConstrainedBox(stateFlowHolder, currentGameTool, currentScale, darkTheme, requireNotNull(currentCoordinates))
    } else {

        //Log.i("VisualDataRenderer", "unclear level status – going to lastLevelId ${roomHolder.getRoomStatus()?.lastLevelId} [$currentLevelData|$currentCoordinates]")
        // FIXME if gameDataInfo is NULL do a NOP
        Log.i("VisualDataRenderer", "unclear level status [lLI:${roomHolder.getRoomStatus()?.lastLevelId}|GDI:${currentGameDataInfo}]")

        val targetLevel = roomHolder.getRoomStatus()?.lastLevelId
        if(currentGameDataInfo != null){
            stateFlowHolder.levelDataStateFlow.showLevelData()
            stateFlowHolder.gameDataInfoStateFlow.showGameDataInfo()
            stateFlowHolder.coordinatesStateFlow.logCoordinates()

            Log.d("VisualDataRender", "Loading level $targetLevel")

            scope.safeLaunch {
                val buf = currentGameDataInfo
                if (buf != null) {
                    gameViewModel.loadLevel(gameDataInfo = buf)
                }//else{Log.d("VisualDataRenderer", "NOP due to GameDataInfo is NULL")}
            }
        }else{
            val targetPuzzle = roomHolder.getRoomLevels().findLast { it.id.toInt() == targetLevel }
            if(targetPuzzle!=null){
                Log.d("VisualDataRender", "starting new puzzle: id:$targetLevel | ${targetPuzzle.combo} / ${targetPuzzle.world} / ${targetPuzzle.level}")
                requireNotNull(targetPuzzle.world)
                requireNotNull(targetPuzzle.combo)
                requireNotNull(targetPuzzle.level)
                val nextGameInfo = GameDataInfo(id=targetPuzzle.id, combo=targetPuzzle.combo, world = targetPuzzle.world, level = targetPuzzle.level)
                stateFlowHolder.gameDataInfoStateFlow.setGameDataInfo(nextGameInfo)
                scope.safeLaunch {
                    gameViewModel.loadLevel(gameDataInfo = nextGameInfo)
                }
            }
        }
    }
}

@Composable
private fun OurConstrainedBox(stateFlowHolder: StateFlowHolder, currentGameTool: InteractionMode, currentScale: Int, darkTheme: Boolean, currentCoordinates: Coordinates ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val solutionMovementState =
            stateFlowHolder.movementSolutionStateFlow.movementSolution.collectAsStateWithLifecycle()
        val showingSolutionTool = (currentGameTool == InteractionMode.SOLUTION_CONTROLS)
        val showingSolutionWithMoves = showingSolutionTool && solutionMovementState.value.data.isNotEmpty()
        if(showingSolutionTool && !showingSolutionWithMoves) {
            Text(stringResource(R.string.puzzle_marked_helped))
        }else{
            val density = LocalDensity.current
            val viewWidthDp = with(density) { constraints.maxWidth.toDp() }
            val viewHeightDp = with(density) { constraints.maxHeight.toDp() }
            val viewSizeDp = minOf(viewWidthDp, viewHeightDp)
            val sizeFloatDp = viewSizeDp / currentScale.toFloat()
            val tileSize = Modifier.size(sizeFloatDp)
            MapDisplayGrid(stateFlowHolder, darkTheme, currentGameTool, currentCoordinates, currentScale, tileSize)
        }
    }
}

@Composable
private fun MapDisplayGrid(stateFlowHolder: StateFlowHolder, darkTheme: Boolean, currentGameTool: InteractionMode, currentCoordinates: Coordinates, currentScale: Int, tileSize: Modifier) {
    val currentOverrideDarkTheme by stateFlowHolder.overrideDarkThemeStateFlow.overrideDarkTheme.collectAsStateWithLifecycle()
    val solutionMovementState =
        stateFlowHolder.movementSolutionStateFlow.movementSolution.collectAsStateWithLifecycle()
    val currentIsMapFinished by stateFlowHolder.mapFinishedStateFlow.finished.collectAsStateWithLifecycle()
    val currentLevelSolution by stateFlowHolder.levelSolutionStateFlow.levelSolution.collectAsStateWithLifecycle()
    val currentLevelData by stateFlowHolder.levelDataStateFlow.levelData.collectAsStateWithLifecycle()
    val currentRenderer by stateFlowHolder.renderStateFlow.renderer.collectAsStateWithLifecycle()
    val currentOffset by stateFlowHolder.offsetStateFlow.offset.collectAsStateWithLifecycle()
    val innerLevelData = if (currentGameTool == InteractionMode.SOLUTION_CONTROLS) {
        requireNotNull(currentLevelSolution)
    } else {
        requireNotNull(currentLevelData)
    }

    val useDarkTheme = (darkTheme || currentOverrideDarkTheme)

    // this is actually a required reassignment, but it seems very clunky!
    val innerCoordinates = currentCoordinates

    val innerOffset = if(currentOffset!=null){
        requireNotNull(currentOffset)
    }else{
        Coordinates(0,0) // pretty safe bet
    }
    val halfScale =
        (currentScale - 1) / 2 // CAVEAT EMPTOR: we REQUIRE scale to always be odd and >= 3
    val currentX = innerCoordinates.x + innerOffset.x
    val currentY = innerCoordinates.y + innerOffset.y
    val xRange = (currentX - halfScale)..(currentX + halfScale)
    val yRange = (currentY - halfScale)..(currentY + halfScale)

    //.border(width = 8.dp, color = Color.DarkGray) // Color(.5f, .5f, .5f))
    // with fillMaxSize we fill the entire screen … so fill background needs theme-ing
    val mapDisplayGridModifier = Modifier
        .background(color = if(useDarkTheme){
            gameWorldDark
        }else{
            gameWorldLight
        })
        .padding(8.dp)
        .fillMaxSize()
        .run {
            filterOnMap(currentGameTool, solutionMovementState, currentIsMapFinished)
        }

    Column(modifier = mapDisplayGridModifier) {
        RenderLevelData(innerLevelData, yRange, xRange, currentRenderer, innerCoordinates, modifier = tileSize)
    }
}

@Composable
private fun RenderLevelData(
    innerLevelData: LevelData,
    yRange: IntRange,
    xRange: IntRange,
    currentRenderer: Renderer,
    innerCoordinates: Coordinates,
    modifier: Modifier
) {
    innerLevelData.data.forEachIndexed { rowIndex, row ->
        if (rowIndex in yRange) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
            ) {
                row.forEachIndexed { cellIndex, cell ->
                    if (cellIndex in xRange) {
                        RenderCell(
                            cell,
                            currentRenderer,
                            modifier,
                            innerCoordinates,
                            rowIndex,
                            cellIndex
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderCell(
    cell: Byte,
    currentRenderer: Renderer,
    modifier: Modifier,
    innerCoordinates: Coordinates,
    rowIndex: Int,
    cellIndex: Int
) {
    val cellCell = requireNotNull(Cell.fromId(cell.toInt()))
    val cellStyle2 = requireNotNull(Cell.style2(cell.toInt()))
    when (currentRenderer) {
        DRAW -> DrawMapTileFromId(cellCell.id, modifier)
        //PAINT -> PaintMapTileFromId(cellCell.id, tileSize) // TODO use the skins of the "Sokoban++" INI driven setup
        TEXT1 -> CellAsText(
            cellCell,
            modifier,
            innerCoordinates,
            rowIndex,
            cellIndex
        )

        TEXT2 -> Text(cellStyle2)
        BOTH -> {
            if (cellCell.isPlayer()) {
                DrawMapTileFromId(cellCell.id, modifier)
            } else {
                CellAsText(
                    cellCell,
                    modifier,
                    innerCoordinates,
                    rowIndex,
                    cellIndex
                )
            }
        }
    }
}

@Composable
private fun Modifier.filterOnMap(
    currentGameTool: InteractionMode,
    solutionMovementState: State<MovementHistory>,
    currentIsMapFinished: Boolean
): Modifier = if (currentGameTool == InteractionMode.SOLUTION_CONTROLS) {
    if (solutionMovementState.value.data.isNotEmpty()) {
        this.proColorFilter(ColorFilter.colorMatrix(flowMatrix()))
    } else {
        this
    }
} else {
    if (currentIsMapFinished) {
        val matrix = greenTintMatrix() // greyscaleMatrix()
        val filter = ColorFilter.colorMatrix(matrix)
        this.proColorFilter(filter)
    } else {
        this
    }
}

private fun flowMatrix() = ColorMatrix(
    floatArrayOf(
        0.25f, 0.25f, 0.25f, 0f, 0f,
        0.50f, 0.50f, 0.50f, 0f, 0f,
        0.75f, 0.75f, 0.75f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
    )
)

private fun greyscaleMatrix() = ColorMatrix(
    floatArrayOf(
        0.2126f, 0.7152f, 0.0722f, 0f, 0f,
        0.2126f, 0.7152f, 0.0722f, 0f, 0f,
        0.2126f, 0.7152f, 0.0722f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f,
    )
)

private fun greenTintMatrix(degrees: Float = 45f): ColorMatrix {
    val m = ColorMatrix()
    m.setToRotateGreen(degrees)
    return m
}

private fun Modifier.proColorFilter(colorFilter: ColorFilter): Modifier {
    return this.drawWithCache {
        val graphicsLayer = obtainGraphicsLayer()
        graphicsLayer.apply {
            record {
                drawContent()
            }
            this.colorFilter = colorFilter
        }
        onDrawWithContent {
            drawLayer(graphicsLayer)
        }
    }
}