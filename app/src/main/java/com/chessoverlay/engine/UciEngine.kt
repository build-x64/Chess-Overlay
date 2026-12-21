package com.chessoverlay.engine

import android.content.Context
import com.chessoverlay.chess.Move
import com.chessoverlay.chess.Side
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class UciEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val commands = Channel<String>(Channel.UNLIMITED)
    private val lock = Any()
    private val lines = sortedMapOf<Int, Suggestion>()
    private val mutableStatus = MutableStateFlow(EngineStatus.Starting)
    private val mutableSuggestions = MutableStateFlow<List<Suggestion>>(emptyList())

    private var process: Process? = null
    private var searching = false
    private var accepting = false
    private var pendingFen: String? = null
    private var sideToMove = Side.White

    val status: StateFlow<EngineStatus> = mutableStatus.asStateFlow()
    val suggestions: StateFlow<List<Suggestion>> = mutableSuggestions.asStateFlow()

    suspend fun start() = withContext(Dispatchers.IO) {
        val binary = File(context.applicationInfo.nativeLibraryDir, BINARY_NAME)
        val launched = runCatching {
            ProcessBuilder(binary.absolutePath).redirectErrorStream(true).start()
        }.getOrNull()
        if (launched == null) {
            mutableStatus.value = EngineStatus.Unavailable
            return@withContext
        }
        process = launched
        scope.launch { pumpCommands(launched) }
        scope.launch { readOutput(launched) }
        send("uci")
        send("setoption name MultiPV value $LINE_COUNT")
        send("setoption name Threads value $THREADS")
        send("isready")
    }

    fun analyse(fen: String) = synchronized(lock) {
        clearLines()
        if (searching) {
            accepting = false
            pendingFen = fen
            send("stop")
        } else {
            search(fen)
        }
    }

    fun halt() = synchronized(lock) {
        clearLines()
        accepting = false
        pendingFen = null
        if (searching) send("stop")
    }

    fun close() {
        commands.close()
        process?.destroy()
        scope.cancel()
    }

    private fun search(fen: String) {
        searching = true
        accepting = true
        sideToMove = if (fen.split(' ').getOrNull(1) == "b") Side.Black else Side.White
        send("position fen $fen")
        send("go movetime $MOVE_TIME_MS")
    }

    private fun clearLines() {
        lines.clear()
        mutableSuggestions.value = emptyList()
    }

    private fun send(command: String) {
        commands.trySend(command)
    }

    private suspend fun pumpCommands(process: Process) {
        process.outputStream.bufferedWriter().use { writer ->
            for (command in commands) {
                writer.write(command)
                writer.newLine()
                writer.flush()
            }
        }
    }

    private fun readOutput(process: Process) {
        process.inputStream.bufferedReader().useLines { output -> output.forEach(::handle) }
        mutableStatus.value = EngineStatus.Unavailable
    }

    private fun handle(line: String) {
        when {
            line == "readyok" -> mutableStatus.value = EngineStatus.Ready
            line.startsWith("info ") -> onInfo(line)
            line.startsWith("bestmove") -> onBestMove()
        }
    }

    private fun onInfo(line: String) = synchronized(lock) {
        if (!accepting) return@synchronized
        val suggestion = parseSuggestion(line, sideToMove) ?: return@synchronized
        lines[suggestion.rank] = suggestion
        mutableSuggestions.value = lines.values.toList()
    }

    private fun onBestMove() = synchronized(lock) {
        searching = false
        val next = pendingFen ?: return@synchronized
        pendingFen = null
        clearLines()
        search(next)
    }

    private companion object {
        const val BINARY_NAME = "libstockfish.so"
        const val LINE_COUNT = 3
        const val THREADS = 2
        const val MOVE_TIME_MS = 2000
    }
}

private fun parseSuggestion(line: String, sideToMove: Side): Suggestion? {
    val tokens = line.split(' ')
    if ("lowerbound" in tokens || "upperbound" in tokens) return null

    val pvIndex = tokens.indexOf("pv")
    val scoreIndex = tokens.indexOf("score")
    if (pvIndex < 0 || scoreIndex < 0) return null

    val move = tokens.getOrNull(pvIndex + 1)?.let { Move.parse(it) } ?: return null
    val depth = tokens.valueAfter("depth")?.toIntOrNull() ?: return null
    val rank = tokens.valueAfter("multipv")?.toIntOrNull() ?: 1
    val rawScore = tokens.getOrNull(scoreIndex + 2)?.toIntOrNull() ?: return null
    val sign = if (sideToMove == Side.Black) -1 else 1
    val score = Score(rawScore * sign, isMate = tokens.getOrNull(scoreIndex + 1) == "mate")

    return Suggestion(rank, move, score, depth)
}

private fun List<String>.valueAfter(key: String): String? =
    indexOf(key).takeIf { it >= 0 }?.let { getOrNull(it + 1) }
