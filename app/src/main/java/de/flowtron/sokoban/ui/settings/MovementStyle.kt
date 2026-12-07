package de.flowtron.sokoban.ui.settings

import android.content.Context
import android.text.Layout
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.Start
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.flowtron.sokoban.R
import de.flowtron.sokoban.room.RoomHolder
import de.flowtron.sokoban.safeLaunch
import de.flowtron.sokoban.state.MovementStyle as MovementStyleEnum
import de.flowtron.sokoban.state.StateFlowHolder

@Composable
fun MovementStyle(
    //context: Context,
    stateFlowHolder: StateFlowHolder,
    roomHolder: RoomHolder,
) {
    val coroutineScope = rememberCoroutineScope()
    val modifier = Modifier.fillMaxWidth()
    val movementStyleState = stateFlowHolder.movementStyleStateFlow.movementStyle.collectAsStateWithLifecycle()
    //var selectedIndex by remember { mutableStateOf(movementStyleState.value) }
    Row(
        modifier = modifier
            .padding(vertical = 8.dp, horizontal = 16.dp),
    ) {
        Column(
            modifier = modifier,
            horizontalAlignment = CenterHorizontally,
        ) {
            Text(
                modifier = Modifier.align(alignment = Start),
                fontWeight = Bold,
                text = stringResource(R.string.movement_style)
            )
            SingleChoiceSegmentedButtonRow {
                MovementStyleEnum.entries.forEach { option ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = option.ordinal,
                            count = MovementStyleEnum.entries.size
                        ),
                        onClick = {
                            stateFlowHolder.movementStyleStateFlow.setMovementStyle(option)
                            // this is not really best practice! should refactor into viewmodel
                            coroutineScope.safeLaunch {
                                //roomHolder.setMovementStyle(option)
                                Log.d("MOVEMENT_STYLE", "BUGFIX")
                            }
                        },
                        selected = option == movementStyleState.value,
                        label = { Text(stringResource(option.titleResId)) }
                    )
                }
            }
            // this does not auto-update … the SingleChoiceSegmentedButtonRow shows the value nicely though anyway!
            //Text(modifier = Modifier.align(alignment = CenterHorizontally), fontWeight = Bold, text = stateFlowHolder.movementStyleStateFlow.name(context))
        }
    }
}