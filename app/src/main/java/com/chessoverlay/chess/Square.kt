package com.chessoverlay.chess

@JvmInline
value class Square(val index: Int) {
    val file: Int get() = index % 8
    val rank: Int get() = index / 8
    val name: String get() = "${'a' + file}${rank + 1}"

    fun offset(fileDelta: Int, rankDelta: Int): Square? {
        val nextFile = file + fileDelta
        val nextRank = rank + rankDelta
        return if (nextFile in 0..7 && nextRank in 0..7) of(nextFile, nextRank) else null
    }

    companion object {
        val all: List<Square> = List(64) { Square(it) }

        fun of(file: Int, rank: Int): Square = Square(rank * 8 + file)

        fun parse(text: String): Square? {
            if (text.length != 2) return null
            val file = text[0] - 'a'
            val rank = text[1] - '1'
            return if (file in 0..7 && rank in 0..7) of(file, rank) else null
        }
    }
}
