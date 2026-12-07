package de.flowtron.sokoban.ui.settings

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import de.flowtron.sokoban.state.MovementStyle
import de.flowtron.sokoban.state.StateFlowHolder

@Composable
fun OverrideDarkTheme(stateFlowHolder: StateFlowHolder, roomHolder: RoomHolder) {
    val coroutineScope = rememberCoroutineScope()
    val modifier = Modifier.fillMaxWidth()
    val currentOverrideDarkTheme = stateFlowHolder.overrideDarkThemeStateFlow.overrideDarkTheme.collectAsStateWithLifecycle()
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
                text = stringResource(R.string.force_dark_theme)
            )
            Switch(
                checked = currentOverrideDarkTheme.value,
                onCheckedChange = { force ->
                    stateFlowHolder.overrideDarkThemeStateFlow.setOverrideDarkThemeStateFlow(force)
                    // this is not really best practice! should refactor into viewmodel
                    coroutineScope.safeLaunch {
                        //roomHolder.setOverrideDarkTheme(force)
                        Log.d("FORCE_DARK", "BUGFIX")
                    }
                }
            )
        }
    }
}