package de.flowtron.sokoban.state

import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class OverrideDarkThemeStateFlow {

    private val mutableOverrideDarkThemeStateFlow: MutableStateFlow<Boolean> = MutableStateFlow(false)
    fun setOverrideDarkThemeStateFlow(override: Boolean) {
        mutableOverrideDarkThemeStateFlow.value = override
    }

    val overrideDarkTheme = mutableOverrideDarkThemeStateFlow.asStateFlow()
    fun logOverrideDarkTheme() {
        Log.d("StateFlowHolder", "OverrideDarkTheme = ${overrideDarkTheme.value}")
    }

}