package de.flowtron.sokoban.game

import android.util.Log

data class LevelData (
    val data: List<List<Byte>>,
    val dimensions: Coordinates = Coordinates(data[0].size, data.size), // columns, rows
    val edge: Int = 0, // keep track of what part of the dimensions is the emptiness we add onLoad
) {
    fun get(x: Int, y: Int): Int {
        return data[y][x].toInt()
    }
    fun get(at: Coordinates): Int {
        return data[at.y][at.x].toInt()
    }

    fun findPlayer(): Coordinates? {
        for (y in 0 until dimensions.y) {
            for (x in 0 until dimensions.x) {
                val cellByte = get(x,y)
                if (cellByte == Cell.PLAYER.id || cellByte == Cell.PLAYER_ON_GOAL.id) {
                    return Coordinates(x, y)
                }
            }
        }
        return null
    }

    fun optimalCentre(scale: Int): Coordinates {
        var useX = -edge
        var useY = -edge
        if(dimensions.x > scale || dimensions.y > scale){
            val centredPlayer = findPlayer()
            requireNotNull(centredPlayer)
            useX = centredPlayer.x
            useY = centredPlayer.y
            Log.i("LevelData", "centred player @ ${centredPlayer.x}, ${centredPlayer.y}")
            // we have more map to show than the viewport allows for
        }

        val optimalCentre = Coordinates(useX, useY)
        Log.i("LevelData", "with map [${dimensions.x} x ${dimensions.y} w/ $edge at ${scale}] we get optC ${optimalCentre.x}, ${optimalCentre.y}")
        return optimalCentre
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as LevelData

        return this.toString() == other.toString()
    }

    override fun hashCode(): Int {
        return this.toString().hashCode()
    }

    fun cleanDisplay(): String {
        val withEdge = this.toString()
        val extraSpace = " ".repeat(this.edge)
        var cleanDisplay = ""
        withEdge.split("\n").forEach { row ->
            if(row.replace(" ", "").isNotEmpty()) {
                cleanDisplay += row.removeSurrounding(extraSpace, extraSpace) + "\n"
            }
        }
        return cleanDisplay
    }

    override fun toString(): String {
        return data.joinToString("\n") { row ->
            row.joinToString("") {
                Cell.charById(it.toInt()).toString()
            }
        }
    }
}