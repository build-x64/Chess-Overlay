package com.chessoverlay.chess

import kotlin.math.abs

private val KNIGHT_JUMPS = listOf(1 to 2, 2 to 1, 2 to -1, 1 to -2, -1 to -2, -2 to -1, -2 to 1, -1 to 2)
private val KING_STEPS = listOf(1 to 0, 1 to 1, 0 to 1, -1 to 1, -1 to 0, -1 to -1, 0 to -1, 1 to -1)
private val ORTHOGONALS = listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)
private val DIAGONALS = listOf(1 to 1, 1 to -1, -1 to 1, -1 to -1)
private val PROMOTIONS = listOf(PieceType.Queen, PieceType.Rook, PieceType.Bishop, PieceType.Knight)

data class Position(
    val squares: List<Piece?>,
    val turn: Side,
    val castling: CastlingRights,
    val enPassant: Square?,
    val halfmoveClock: Int,
    val fullmoveNumber: Int,
) {
    operator fun get(square: Square): Piece? = squares[square.index]

    fun kingSquare(side: Side): Square? =
        squares.indexOf(Piece(PieceType.King, side)).takeIf { it >= 0 }?.let { Square(it) }

    fun isInCheck(side: Side): Boolean =
        kingSquare(side)?.let { isAttacked(it, side.opposite) } ?: false

    fun legalMoves(): List<Move> = pseudoLegalMoves().filter { !play(it).isInCheck(turn) }

    fun status(moves: List<Move> = legalMoves()): GameStatus {
        val inCheck = isInCheck(turn)
        return when {
            moves.isEmpty() && inCheck -> GameStatus.Checkmate
            moves.isEmpty() -> GameStatus.Stalemate
            inCheck -> GameStatus.Check
            else -> GameStatus.Ongoing
        }
    }

    fun play(move: Move): Position {
        val piece = checkNotNull(this[move.from])
        val captured = this[move.to]
        val next = squares.toMutableList()
        next[move.from.index] = null

        val isEnPassant = piece.type == PieceType.Pawn && move.to == enPassant && move.from.file != move.to.file
        if (isEnPassant) next[Square.of(move.to.file, move.from.rank).index] = null

        next[move.to.index] = move.promotion?.let { Piece(it, turn) } ?: piece

        if (piece.type == PieceType.King && abs(move.to.file - move.from.file) == 2) {
            val rank = move.from.rank
            val (rookFrom, rookTo) = if (move.to.file == 6) 7 to 5 else 0 to 3
            next[Square.of(rookTo, rank).index] = next[Square.of(rookFrom, rank).index]
            next[Square.of(rookFrom, rank).index] = null
        }

        val isDoublePush = piece.type == PieceType.Pawn && abs(move.to.rank - move.from.rank) == 2
        return Position(
            squares = next,
            turn = turn.opposite,
            castling = castling.revoke(move.from).revoke(move.to),
            enPassant = if (isDoublePush) Square.of(move.from.file, (move.from.rank + move.to.rank) / 2) else null,
            halfmoveClock = if (piece.type == PieceType.Pawn || captured != null) 0 else halfmoveClock + 1,
            fullmoveNumber = if (turn == Side.Black) fullmoveNumber + 1 else fullmoveNumber,
        )
    }

    fun toFen(): String {
        val placement = (7 downTo 0).joinToString("/") { rank ->
            buildString {
                var empty = 0
                for (file in 0..7) {
                    val piece = squares[Square.of(file, rank).index]
                    if (piece == null) {
                        empty++
                    } else {
                        if (empty > 0) append(empty)
                        empty = 0
                        append(piece.fenChar)
                    }
                }
                if (empty > 0) append(empty)
            }
        }
        val side = if (turn == Side.White) "w" else "b"
        return "$placement $side ${castling.toFen()} ${enPassant?.name ?: "-"} $halfmoveClock $fullmoveNumber"
    }

    fun isAttacked(target: Square, by: Side): Boolean =
        attackedByPawn(target, by) ||
            attackedByLeaper(target, by, KNIGHT_JUMPS, PieceType.Knight) ||
            attackedByLeaper(target, by, KING_STEPS, PieceType.King) ||
            attackedBySlider(target, by)

    private fun attackedByPawn(target: Square, by: Side): Boolean =
        listOf(-1, 1).any { fileDelta ->
            target.offset(fileDelta, -by.pawnStep)?.let { this[it] } == Piece(PieceType.Pawn, by)
        }

    private fun attackedByLeaper(
        target: Square,
        by: Side,
        offsets: List<Pair<Int, Int>>,
        type: PieceType,
    ): Boolean = offsets.any { (fileDelta, rankDelta) ->
        target.offset(fileDelta, rankDelta)?.let { this[it] } == Piece(type, by)
    }

    private fun attackedBySlider(target: Square, by: Side): Boolean =
        (ORTHOGONALS + DIAGONALS).any { (fileDelta, rankDelta) ->
            val blocker = generateSequence(target.offset(fileDelta, rankDelta)) { it.offset(fileDelta, rankDelta) }
                .firstNotNullOfOrNull { this[it] }
            val straight = fileDelta == 0 || rankDelta == 0
            blocker != null && blocker.side == by &&
                (blocker.type == PieceType.Queen || blocker.type == if (straight) PieceType.Rook else PieceType.Bishop)
        }

    private fun pseudoLegalMoves(): List<Move> = Square.all.flatMap { from ->
        (squares[from.index]?.takeIf { it.side == turn }?.let { movesFor(from, it) }).orEmpty()
    }

    private fun movesFor(from: Square, piece: Piece): List<Move> = when (piece.type) {
        PieceType.Pawn -> pawnMoves(from)
        PieceType.Knight -> stepMoves(from, KNIGHT_JUMPS)
        PieceType.King -> stepMoves(from, KING_STEPS) + castlingMoves(from)
        PieceType.Bishop -> slideMoves(from, DIAGONALS)
        PieceType.Rook -> slideMoves(from, ORTHOGONALS)
        PieceType.Queen -> slideMoves(from, DIAGONALS + ORTHOGONALS)
    }

    private fun stepMoves(from: Square, steps: List<Pair<Int, Int>>): List<Move> =
        steps.mapNotNull { (fileDelta, rankDelta) ->
            from.offset(fileDelta, rankDelta)
                ?.takeIf { this[it]?.side != turn }
                ?.let { Move(from, it) }
        }

    private fun slideMoves(from: Square, directions: List<Pair<Int, Int>>): List<Move> =
        directions.flatMap { (fileDelta, rankDelta) ->
            val moves = mutableListOf<Move>()
            var next = from.offset(fileDelta, rankDelta)
            while (next != null) {
                val occupant = this[next]
                if (occupant?.side != turn) moves += Move(from, next)
                if (occupant != null) break
                next = next.offset(fileDelta, rankDelta)
            }
            moves
        }

    private fun pawnMoves(from: Square): List<Move> {
        val step = turn.pawnStep
        val moves = mutableListOf<Move>()
        val one = from.offset(0, step)
        if (one != null && this[one] == null) {
            moves += promotionsOrPlain(from, one)
            val two = from.offset(0, 2 * step)
            if (from.rank == turn.pawnStartRank && two != null && this[two] == null) {
                moves += Move(from, two)
            }
        }
        listOf(-1, 1)
            .mapNotNull { from.offset(it, step) }
            .filter { this[it]?.side == turn.opposite || it == enPassant }
            .forEach { moves += promotionsOrPlain(from, it) }
        return moves
    }

    private fun promotionsOrPlain(from: Square, to: Square): List<Move> =
        if (to.rank == turn.promotionRank) PROMOTIONS.map { Move(from, to, it) } else listOf(Move(from, to))

    private fun castlingMoves(from: Square): List<Move> {
        val rank = turn.homeRank
        if (from != Square.of(4, rank) || isAttacked(from, turn.opposite)) return emptyList()
        return buildList {
            if (castling.kingside(turn) && isPathFree(rank, listOf(5, 6), listOf(5, 6))) {
                add(Move(from, Square.of(6, rank)))
            }
            if (castling.queenside(turn) && isPathFree(rank, listOf(1, 2, 3), listOf(2, 3))) {
                add(Move(from, Square.of(2, rank)))
            }
        }
    }

    private fun isPathFree(rank: Int, emptyFiles: List<Int>, safeFiles: List<Int>): Boolean =
        emptyFiles.all { squares[Square.of(it, rank).index] == null } &&
            safeFiles.none { isAttacked(Square.of(it, rank), turn.opposite) }

    companion object {
        fun initial(): Position {
            val backRank = listOf(
                PieceType.Rook, PieceType.Knight, PieceType.Bishop, PieceType.Queen,
                PieceType.King, PieceType.Bishop, PieceType.Knight, PieceType.Rook,
            )
            val squares = arrayOfNulls<Piece>(64)
            backRank.forEachIndexed { file, type ->
                squares[file] = Piece(type, Side.White)
                squares[8 + file] = Piece(PieceType.Pawn, Side.White)
                squares[48 + file] = Piece(PieceType.Pawn, Side.Black)
                squares[56 + file] = Piece(type, Side.Black)
            }
            return Position(squares.toList(), Side.White, CastlingRights.Full, null, 0, 1)
        }
    }
}
