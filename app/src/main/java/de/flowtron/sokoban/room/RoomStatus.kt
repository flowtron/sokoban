package de.flowtron.sokoban.room

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import de.flowtron.sokoban.state.MovementStyle

@Entity(
    tableName = "status",
    foreignKeys = [
        ForeignKey(
            entity = RoomLevel::class,
            parentColumns = ["id"],
            childColumns = ["lastLevelId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["lastLevelId"], unique = true)]
)
data class RoomStatus(
    @PrimaryKey val id: Int = 1, // Singleton configuration row - move to CONFIG table of "name/value" cast string values to desired type after reading
    val isInitialSetupDone: Boolean = false,
    val lastLevelId: Int? = null,
    val dragSensitivity: Long = 250L,
    val movementStyle: String = MovementStyle.SWIPE.name, // new in v2
    val overrideDarkTheme: Int = 0, // new in v2
)

