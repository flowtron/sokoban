package de.flowtron.sokoban.state

import android.util.Log
import de.flowtron.sokoban.game.LevelData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class LevelDataStateFlow {
    private val mutableLevelDataStateFlow: MutableStateFlow<LevelData?> = MutableStateFlow(null)
    fun setLevelData(levelData: LevelData?) {
        //Log.d("LevelDataStateFlow", "level data has been changed")
        mutableLevelDataStateFlow.value = levelData
    }

    val levelData = mutableLevelDataStateFlow.asStateFlow()
    fun showLevelData() {
        val curLevel = levelData.value
        if(curLevel != null) {
            val cleanDisplay = curLevel.cleanDisplay()
            Log.d("StateFlowHolder", "LevelData = \n$cleanDisplay")
        }else{
            Log.d("StateFlowHolder", "LevelData still NULL")
        }

    }
}