package de.flowtron.sokoban.state

data class GameDataInfo(
    val id: Long? = null,
    val combo: String,
    val world: String,
    val level: String,
) {
    fun getLevelFilepath(): String {
        val prefix = getFilepath()
        return "$prefix.l"
    }

    fun getSolutionFilepath(): String {
        val prefix = getFilepath()
        return "$prefix.s"
    }

    private fun getFilepath(): String = "combos/$combo/$world/$level"
}

fun GameDataInfo.puzzleRoute(): String {
    return "${this.combo} / ${this.world} / ${this.level}"
}