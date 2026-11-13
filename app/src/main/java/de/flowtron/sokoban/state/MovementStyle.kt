package de.flowtron.sokoban.state

import androidx.annotation.StringRes
import de.flowtron.sokoban.R

enum class MovementStyle(@StringRes val titleResId: Int) {
    SWIPE(R.string.movement_style_swipe),
    BUTTON(R.string.movement_style_button),
}