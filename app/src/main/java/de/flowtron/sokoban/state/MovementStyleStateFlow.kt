package de.flowtron.sokoban.state

import android.content.Context
import android.util.Log
//import androidx.compose.ui.res.stringResource
import de.flowtron.sokoban.state.MovementStyle.SWIPE
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import de.flowtron.sokoban.R

class MovementStyleStateFlow {
    private val mutableMovementStyleStateFlow: MutableStateFlow<MovementStyle> = MutableStateFlow(SWIPE)
    fun setMovementStyle(style: MovementStyle) {
        mutableMovementStyleStateFlow.value = style
    }

    val movementStyle = mutableMovementStyleStateFlow.asStateFlow()
    fun logMovementStyle() {
        Log.d("StateFlowHolder", "MovementStyle = ${movementStyle.value}") // ${stringResource(movementStyle.value.titleResId)}
    }

    fun name(context: Context) : String {
        //requireContext().
        //return R.string. stringResource(movementStyle.value.titleResId)
        //return "???"
        return context.getString(movementStyle.value.titleResId)
    }

}