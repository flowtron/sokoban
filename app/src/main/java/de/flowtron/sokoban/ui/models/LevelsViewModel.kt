package de.flowtron.sokoban.ui.models

import android.content.res.AssetManager
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import dagger.hilt.android.lifecycle.HiltViewModel
import de.flowtron.sokoban.AppDestinations.ROUTE_GAME
import de.flowtron.sokoban.game.LevelLoader
import de.flowtron.sokoban.room.LevelRepository
import de.flowtron.sokoban.room.RoomHolder
import de.flowtron.sokoban.room.RoomLevel
import de.flowtron.sokoban.room.RoomLevelDao
import de.flowtron.sokoban.room.toGameDataInfo
import de.flowtron.sokoban.safeLaunch
import de.flowtron.sokoban.state.GameDataInfo
import de.flowtron.sokoban.state.StateFlowHolder
import de.flowtron.sokoban.state.puzzleRoute
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

@HiltViewModel
class LevelsViewModel @Inject constructor(
    levelRepository: LevelRepository,
    private val levelLoader: LevelLoader,
    private val assetManager: AssetManager,
    private val roomLevelDao: RoomLevelDao,
) : ViewModel() {

    val allLevels: LiveData<List<RoomLevel>> = levelRepository.observeAllLevelsLiveData()

    fun loadLevel(id: Long, combo: String, world: String, level: String) {
        loadLevel(GameDataInfo(id, combo, world, level))
    }

    fun loadLevel(gameDataInfo: GameDataInfo) {
        Log.i("LevelsViewModel", "call loadPuzzle [${gameDataInfo.id}:${gameDataInfo.puzzleRoute()}]")
        viewModelScope.safeLaunch {
            levelLoader.loadMap(gameDataInfo, assetManager, roomLevelDao)
        }
    }

    fun startPuzzle(
        stateFlowHolder: StateFlowHolder,
        coroutineScope: CoroutineScope,
        requestedGameDataInfo: GameDataInfo,
        roomHolder: RoomHolder,
        navController: NavHostController,
    ) {
        stateFlowHolder.coordinatesStateFlow.setCoordinates(null)
        coroutineScope.safeLaunch {
            requireNotNull(requestedGameDataInfo.id)
            roomHolder.setCurrentLevel(requestedGameDataInfo.id.toInt())
        }

        val gotoRoute = "$ROUTE_GAME/${requestedGameDataInfo.id}"
        navController.navigate(gotoRoute) {
            // full replacement, no stack, no findStartDestination
            popUpTo(gotoRoute) {
                inclusive = true
            }
            launchSingleTop = true
            restoreState = true
        }

        loadLevel(requestedGameDataInfo)
    }

    suspend fun startPuzzle(
        stateFlowHolder: StateFlowHolder,
        levelId: Long,
        roomHolder: RoomHolder,
        navController: NavHostController,
    ) {
        stateFlowHolder.coordinatesStateFlow.setCoordinates(null)
        val iLevelId = levelId.toInt()
        roomHolder.setCurrentLevel(iLevelId)
        // TODO change to GAME/COMBO/WORLD/LEVEL navigation route
        val gotoRoute = "$ROUTE_GAME/$iLevelId"
        navController.navigate(gotoRoute) {
            // full replacement, no findStartDestination
            popUpTo(gotoRoute) {
                inclusive = true
            }
            launchSingleTop = true
            restoreState = true
        }

        val thePuzzle = roomHolder.getLevelById(iLevelId)
        if(thePuzzle!=null){
            loadLevel(thePuzzle.toGameDataInfo())
        }else{
            Log.e("LevelsViewModel", "Oh dear, that level ($iLevelId) could not be found.")
        }
    }
}