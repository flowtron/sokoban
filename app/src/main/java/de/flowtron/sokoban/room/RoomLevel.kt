package de.flowtron.sokoban.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import de.flowtron.sokoban.state.GameDataInfo

@Entity(tableName = "level")
data class RoomLevel(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val combo: String? = null,
    val world: String? = null,
    val level: String? = null,

    val done: Boolean = false,
    val help: Boolean = false,

    val history: String? = null,
)

fun RoomLevel.toGameDataInfo(): GameDataInfo {
    requireNotNull(this.world)
    requireNotNull(this.combo)
    requireNotNull(this.level)
    return GameDataInfo(
        id = this.id,
        world = this.world,
        combo = this.combo,
        level = this.level,
    )
}