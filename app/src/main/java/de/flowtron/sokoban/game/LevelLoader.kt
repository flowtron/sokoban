package de.flowtron.sokoban.game

import android.content.res.AssetManager
import android.util.Log
import de.flowtron.sokoban.room.RoomLevelDao
import de.flowtron.sokoban.state.GameDataInfo
import de.flowtron.sokoban.state.StateFlowHolder
import de.flowtron.sokoban.state.puzzleRoute
import de.flowtron.sokoban.ui.ToastHandler
import java.io.InputStream
import javax.inject.Inject
import kotlin.math.max

class LevelLoader @Inject constructor(
    private val stateFlowHolder: StateFlowHolder,
    private val toastHandler: ToastHandler,
    private val levelParser: LevelParser,
    private val levelProgress: LevelProgress,
) {

    companion object {
        const val PUSHER_ON_FLOOR = 2.toByte()
        const val PUSHER_ON_GOAL = 3.toByte()
    }

    // 010 = "@" && 011 = "+" - pusher and pusher on goal, there is only ever one pusher
    private fun Byte.isPlayer(): Boolean {
        return this == PUSHER_ON_FLOOR || this == PUSHER_ON_GOAL
    }

    suspend fun loadMap(gameDataInfo: GameDataInfo, assetManager: AssetManager, roomLevelDao: RoomLevelDao) {
        Log.i("LevelLoader", "loadPuzzle [${gameDataInfo.puzzleRoute()}] from asset")
        val levelByteArrayOrNull = loadBinaryData(gameDataInfo.getLevelFilepath(), assetManager)
        if (levelByteArrayOrNull == null) {
            toastHandler.showToast( "Level data is NULL")
        } else {
            val levelDataAnalysis = levelParser.expandedLevelFromBinaryData(levelByteArrayOrNull)
            val levelData = levelDataAnalysis.first
            val edgeAdded = levelDataAnalysis.second
            val scaleSuggest = levelDataAnalysis.third
            requireNotNull(levelData)

            stateFlowHolder.scaleStateFlow.setScale(levelData, scaleSuggest, edgeAdded)
            val suggestedOffset = levelData.optimalCentre(scaleSuggest)

            stateFlowHolder.levelDataStateFlow.setLevelData(levelData)
            stateFlowHolder.levelDataStateFlow.showLevelData()

            stateFlowHolder.levelOriginalStateFlow.setLevelOriginal(levelData)
            stateFlowHolder.levelSolutionStateFlow.setLevelSolution(levelData)

            val roomData = roomLevelDao.getLevelById(gameDataInfo.id?.toInt() ?: -1)
            stateFlowHolder.mapFinishedStateFlow.setMapFinished(roomData?.done ?: false)

            Log.i("LevelLoader", "LevelData parsed ${levelData.dimensions.x}:${levelData.dimensions.y} (incl. edge $edgeAdded) @scale:$scaleSuggest")

            var missingPlayer = true
            levelData.data.forEachIndexed { y, row ->
                row.forEachIndexed { x, cell ->
                    if (cell.isPlayer()) {
                        Log.i("LevelLoader", "Player found at $x, $y")
                        stateFlowHolder.coordinatesStateFlow.setCoordinates(Coordinates(x, y))
                        missingPlayer = false
                    }
                }
            }
            if(missingPlayer) {
                //toastHandler.showToast( "Level data has no player location")
                stateFlowHolder.coordinatesStateFlow.setCoordinates(null)
            }else{
                stateFlowHolder.gameDataInfoStateFlow.setGameDataInfo(gameDataInfo)
                Log.i("LevelLoader", "should set scale to max(${levelData.dimensions.x}, ${levelData.dimensions.y}) => ${max(levelData.dimensions.x, levelData.dimensions.y)}")

                stateFlowHolder.gameDataInfoStateFlow.showGameDataInfo()
                if(roomData != null){
                    val rId = roomData.id
                    val rHistory = roomData.history
                    if(rHistory != null){
                        Log.i("LevelLoader", "RoomData [$rId:${rHistory}:${roomData.done}]")
                    }else{
                        Log.i("LevelLoader", "RoomData [$rId]")
                    }
                }else{
                    Log.i("LevelLoader", "RoomData [NULL]")
                }
            }
            stateFlowHolder.offsetStateFlow.setOffset(suggestedOffset)
            stateFlowHolder.offsetStateFlow.logOffset()

            val useAsHistory : MovementHistory = if(roomData?.history != null) {
                MovementParser().fromDirections(roomData.history)
            }else{
                MovementHistory(emptyList())
            }

            stateFlowHolder.movementHistoryStateFlow.setMovementHistory(useAsHistory)
            if(useAsHistory.size()>0) {
                stateFlowHolder.movementHistoryStateFlow.setIndex(useAsHistory.size())

                val origMap = requireNotNull(stateFlowHolder.levelOriginalStateFlow.levelOriginal.value)
                val goodPos = if(!missingPlayer) { stateFlowHolder.coordinatesStateFlow.coordinates.value } else { null }
                val changedMap = levelProgress.performHistory(origMap, useAsHistory, goodPos)

                val bufCommentary = levelProgress.withCommentary
                levelProgress.setCommentary(false)
                stateFlowHolder.levelDataStateFlow.setLevelData(changedMap)
                levelProgress.setCommentary(bufCommentary)

                stateFlowHolder.coordinatesStateFlow.setCoordinates(changedMap.findPlayer())

                Log.d("LevelLoader", "Player at ${changedMap.findPlayer()} with level data: \n${changedMap.cleanDisplay()}")
            }

            stateFlowHolder.movementSolutionStateFlow.setMovementSolution(MovementHistory(emptyList()))
        }
    }

    private fun loadBinaryData(fileName: String, assetManager: AssetManager): ByteArray? {
        return try {
            val inputStream: InputStream = assetManager.open(fileName)
            inputStream.readBytes()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}