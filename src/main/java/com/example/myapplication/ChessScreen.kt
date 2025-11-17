package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlin.math.abs


// Represents a position on the board
data class Position(val row: Int, val col: Int)

// Represents the type of chess piece
enum class PieceType { KING, QUEEN, ROOK, BISHOP, KNIGHT, PAWN }

// Represents the player color
enum class Player { WHITE, BLACK }

// Represents a single chess piece
data class ChessPiece(val player: Player, val type: PieceType, val hasMoved: Boolean = false)

data class Move(val from: Position, val to: Position)

// Unicode characters for chess pieces
fun getPieceUnicode(piece: ChessPiece): String {
    return when (piece.player) {
        Player.WHITE -> when (piece.type) {
            PieceType.KING -> "♔"
            PieceType.QUEEN -> "♕"
            PieceType.ROOK -> "♖"
            PieceType.BISHOP -> "♗"
            PieceType.KNIGHT -> "♘"
            PieceType.PAWN -> "♙"
        }
        Player.BLACK -> when (piece.type) {
            PieceType.KING -> "♚"
            PieceType.QUEEN -> "♛"
            PieceType.ROOK -> "♜"
            PieceType.BISHOP -> "♝"
            PieceType.KNIGHT -> "♞"
            PieceType.PAWN -> "♟"
        }
    }
}

// Initial board setup
fun getInitialBoard(): Array<Array<ChessPiece?>> {
    return arrayOf(
        arrayOf(ChessPiece(Player.BLACK, PieceType.ROOK), ChessPiece(Player.BLACK, PieceType.KNIGHT), ChessPiece(Player.BLACK, PieceType.BISHOP), ChessPiece(Player.BLACK, PieceType.QUEEN), ChessPiece(Player.BLACK, PieceType.KING), ChessPiece(Player.BLACK, PieceType.BISHOP), ChessPiece(Player.BLACK, PieceType.KNIGHT), ChessPiece(Player.BLACK, PieceType.ROOK)),
        Array(8) { ChessPiece(Player.BLACK, PieceType.PAWN) },
        Array(8) { null },
        Array(8) { null },
        Array(8) { null },
        Array(8) { null },
        Array(8) { ChessPiece(Player.WHITE, PieceType.PAWN) },
        arrayOf(ChessPiece(Player.WHITE, PieceType.ROOK), ChessPiece(Player.WHITE, PieceType.KNIGHT), ChessPiece(Player.WHITE, PieceType.BISHOP), ChessPiece(Player.WHITE, PieceType.QUEEN), ChessPiece(Player.WHITE, PieceType.KING), ChessPiece(Player.WHITE, PieceType.BISHOP), ChessPiece(Player.WHITE, PieceType.KNIGHT), ChessPiece(Player.WHITE, PieceType.ROOK))
    )
}

// --- Raw Move Validation (without checking for self-check) ---

fun isPathClear(board: Array<Array<ChessPiece?>>, from: Position, to: Position, isDiagonal: Boolean, isStraight: Boolean): Boolean {
    if (isStraight) {
        if (from.row == to.row) { // Horizontal
            val range = if (from.col < to.col) (from.col + 1 until to.col) else (to.col + 1 until from.col)
            for (col in range) {
                if (board[from.row][col] != null) return false
            }
        } else { // Vertical
            val range = if (from.row < to.row) (from.row + 1 until to.row) else (to.row + 1 until from.row)
            for (row in range) {
                if (board[row][from.col] != null) return false
            }
        }
    } else if (isDiagonal) {
        val rowStep = if (to.row > from.row) 1 else -1
        val colStep = if (to.col > from.col) 1 else -1
        var currentRow = from.row + rowStep
        var currentCol = from.col + colStep
        while (currentRow != to.row || currentCol != to.col) {
            if (board[currentRow][currentCol] != null) return false
            currentRow += rowStep
            currentCol += colStep
        }
    }
    return true
}

fun canRookAttack(from: Position, to: Position): Boolean = from.row == to.row || from.col == to.col
fun canBishopAttack(from: Position, to: Position): Boolean = abs(from.row - to.row) == abs(from.col - to.col)
fun canQueenAttack(from: Position, to: Position): Boolean = canRookAttack(from, to) || canBishopAttack(from, to)
fun canKnightAttack(from: Position, to: Position): Boolean = (abs(from.row - to.row) == 2 && abs(from.col - to.col) == 1) || (abs(from.row - to.row) == 1 && abs(from.col - to.col) == 2)
fun canKingAttack(from: Position, to: Position): Boolean = abs(from.row - to.row) <= 1 && abs(from.col - to.col) <= 1
fun canPawnAttack(from: Position, to: Position, player: Player): Boolean {
    val direction = if (player == Player.WHITE) -1 else 1
    return abs(from.col - to.col) == 1 && to.row == from.row + direction
}

fun canPieceAttackSquare(board: Array<Array<ChessPiece?>>, from: Position, to: Position): Boolean {
    val piece = board[from.row][from.col] ?: return false
    val canAttack = when (piece.type) {
        PieceType.ROOK -> canRookAttack(from, to)
        PieceType.BISHOP -> canBishopAttack(from, to)
        PieceType.QUEEN -> canQueenAttack(from, to)
        PieceType.KNIGHT -> canKnightAttack(from, to)
        PieceType.KING -> canKingAttack(from, to)
        PieceType.PAWN -> canPawnAttack(from, to, piece.player)
    }
    if (!canAttack) return false

    if (piece.type == PieceType.KNIGHT || piece.type == PieceType.PAWN) return true

    return isPathClear(board, from, to, canBishopAttack(from, to), canRookAttack(from, to))
}


// --- Higher-Level Game Logic ---

fun isSquareUnderAttack(board: Array<Array<ChessPiece?>>, square: Position, attackingPlayer: Player): Boolean {
    for (r in board.indices) {
        for (c in board[r].indices) {
            val piece = board[r][c]
            if (piece != null && piece.player == attackingPlayer) {
                if (canPieceAttackSquare(board, Position(r, c), square)) {
                    return true
                }
            }
        }
    }
    return false
}

fun isKingInCheck(board: Array<Array<ChessPiece?>>, player: Player): Boolean {
    val kingPosition = findKingPosition(board, player) ?: return false
    val opponent = if (player == Player.WHITE) Player.BLACK else Player.WHITE
    return isSquareUnderAttack(board, kingPosition, opponent)
}

fun isValidMove(board: Array<Array<ChessPiece?>>, from: Position, to: Position, enPassantTarget: Position?): Boolean {
    val piece = board[from.row][from.col] ?: return false
    val targetPiece = board[to.row][to.col]

    if (targetPiece != null && targetPiece.player == piece.player) return false

    val isBasicallyValid = when (piece.type) {
        PieceType.PAWN -> {
            val isAttack = canPawnAttack(from, to, piece.player) && targetPiece != null
            val isEnPassant = canPawnAttack(from, to, piece.player) && to == enPassantTarget
            val direction = if (piece.player == Player.WHITE) -1 else 1
            val initialRow = if (piece.player == Player.WHITE) 6 else 1
            val oneStep = from.col == to.col && to.row == from.row + direction && targetPiece == null
            val twoStep = from.col == to.col && from.row == initialRow && to.row == from.row + 2 * direction && targetPiece == null && board[from.row + direction][from.col] == null
            isAttack || oneStep || twoStep || isEnPassant
        }
        PieceType.KING -> {
             val isCastle = (abs(from.col - to.col) == 2) && from.row == to.row
             if (isCastle) isValidCastlingMove(board, from, to) else canKingAttack(from, to)
        }
        else -> canPieceAttackSquare(board, from, to)
    }

    if (!isBasicallyValid) return false

    // Simulate move and check for self-check
    val tempBoard = board.map { it.clone() }.toTypedArray()
    val isEnPassantCapture = piece.type == PieceType.PAWN && to == enPassantTarget
    if (isEnPassantCapture) {
        val capturedPawnRow = from.row
        tempBoard[capturedPawnRow][to.col] = null
    }
    tempBoard[to.row][to.col] = piece
    tempBoard[from.row][from.col] = null
    return !isKingInCheck(tempBoard, piece.player)
}

fun isValidCastlingMove(board: Array<Array<ChessPiece?>>, from: Position, to: Position): Boolean {
    val king = board[from.row][from.col] ?: return false
    if (king.type != PieceType.KING || king.hasMoved) return false
    if (isKingInCheck(board, king.player)) return false

    val isKingside = to.col > from.col
    val rookCol = if (isKingside) 7 else 0
    val rook = board[from.row][rookCol]
    if (rook == null || rook.type != PieceType.ROOK || rook.hasMoved) return false

    val pathCols = if (isKingside) 5..6 else 1..3
    for (col in pathCols) {
        if (board[from.row][col] != null) return false
    }

    val opponent = if (king.player == Player.WHITE) Player.BLACK else Player.WHITE
    val squaresKingPasses = if (isKingside) 5..6 else 2..3
    for (col in squaresKingPasses) {
        if (isSquareUnderAttack(board, Position(from.row, col), opponent)) return false
    }

    return true
}

private fun findKingPosition(board: Array<Array<ChessPiece?>>, player: Player): Position? {
    for (r in board.indices) {
        for (c in board[r].indices) {
            val piece = board[r][c]
            if (piece != null && piece.type == PieceType.KING && piece.player == player) {
                return Position(r, c)
            }
        }
    }
    return null
}

fun getAllValidMoves(board: Array<Array<ChessPiece?>>, player: Player, enPassantTarget: Position?): List<Move> {
    val validMoves = mutableListOf<Move>()
    for (r in board.indices) {
        for (c in board[r].indices) {
            val piece = board[r][c]
            if (piece != null && piece.player == player) {
                for (i in board.indices) {
                    for (j in board[i].indices) {
                        val from = Position(r, c)
                        val to = Position(i, j)
                        if (isValidMove(board, from, to, enPassantTarget)) {
                            validMoves.add(Move(from, to))
                        }
                    }
                }
            }
        }
    }
    return validMoves
}

fun isCheckmate(board: Array<Array<ChessPiece?>>, player: Player, enPassantTarget: Position?): Boolean {
    return isKingInCheck(board, player) && getAllValidMoves(board, player, enPassantTarget).isEmpty()
}

fun isStalemate(board: Array<Array<ChessPiece?>>, player: Player, enPassantTarget: Position?): Boolean {
    return !isKingInCheck(board, player) && getAllValidMoves(board, player, enPassantTarget).isEmpty()
}

@Composable
fun PromotionDialog(onPieceSelected: (PieceType) -> Unit) {
    Dialog(onDismissRequest = { /* Do nothing, force selection */ }) {
        Surface(modifier = Modifier.padding(16.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                Text("Promote to:", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = { onPieceSelected(PieceType.QUEEN) }) { Text(getPieceUnicode(ChessPiece(Player.WHITE, PieceType.QUEEN))) }
                    Button(onClick = { onPieceSelected(PieceType.ROOK) }) { Text(getPieceUnicode(ChessPiece(Player.WHITE, PieceType.ROOK))) }
                    Button(onClick = { onPieceSelected(PieceType.BISHOP) }) { Text(getPieceUnicode(ChessPiece(Player.WHITE, PieceType.BISHOP))) }
                    Button(onClick = { onPieceSelected(PieceType.KNIGHT) }) { Text(getPieceUnicode(ChessPiece(Player.WHITE, PieceType.KNIGHT))) }
                }
            }
        }
    }
}

@Composable
fun ChessScreen(
    gameMode: GameMode,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var board by remember { mutableStateOf(getInitialBoard()) }
    var selectedPosition by remember { mutableStateOf<Position?>(null) }
    var currentPlayer by remember { mutableStateOf(Player.WHITE) }
    var enPassantTarget by remember { mutableStateOf<Position?>(null) }
    var isCheck by remember { mutableStateOf(false) }
    var gameOverMessage by remember { mutableStateOf<String?>(null) }
    var whiteWins by remember { mutableStateOf(0) }
    var blackWins by remember { mutableStateOf(0) }
    var showPromotionDialog by remember { mutableStateOf(false) }
    var promotionPosition by remember { mutableStateOf<Position?>(null) }

    fun resetBoard() {
        board = getInitialBoard()
        currentPlayer = Player.WHITE
        isCheck = false
        gameOverMessage = null
        selectedPosition = null
        enPassantTarget = null
    }
    
    fun executeMove(move: Move) {
        val pieceToMove = board[move.from.row][move.from.col]!!
        val newBoard = board.map { it.clone() }.toTypedArray()
        var newEnPassantTarget: Position? = null

        if (pieceToMove.type == PieceType.KING && abs(move.from.col - move.to.col) == 2) {
            val isKingside = move.to.col > move.from.col
            val rookCol = if (isKingside) 7 else 0
            val rookNewCol = if (isKingside) 5 else 3
            val rook = newBoard[move.from.row][rookCol]!!
            newBoard[move.from.row][rookNewCol] = rook.copy(hasMoved = true)
            newBoard[move.from.row][rookCol] = null
        }

        if (pieceToMove.type == PieceType.PAWN && move.to == enPassantTarget) {
            val capturedPawnRow = move.from.row
            newBoard[capturedPawnRow][move.to.col] = null
        } else if (pieceToMove.type == PieceType.PAWN && abs(move.from.row - move.to.row) == 2) {
            newEnPassantTarget = Position((move.from.row + move.to.row) / 2, move.from.col)
        }

        newBoard[move.from.row][move.from.col] = null
        newBoard[move.to.row][move.to.col] = pieceToMove.copy(hasMoved = true)
        board = newBoard
        enPassantTarget = newEnPassantTarget

        val promotionRank = if (pieceToMove.player == Player.WHITE) 0 else 7
        if (pieceToMove.type == PieceType.PAWN && move.to.row == promotionRank) {
            promotionPosition = move.to
            showPromotionDialog = true
        } else {
            val nextPlayer = if (currentPlayer == Player.WHITE) Player.BLACK else Player.WHITE
            if (isCheckmate(board, nextPlayer, enPassantTarget)) {
                gameOverMessage = "Checkmate! ${currentPlayer.name} wins!"
                if (currentPlayer == Player.WHITE) whiteWins++ else blackWins++
            } else if (isStalemate(board, nextPlayer, enPassantTarget)) {
                gameOverMessage = "Stalemate! It's a draw."
            } else {
                isCheck = isKingInCheck(board, nextPlayer)
            }
            currentPlayer = nextPlayer
        }
    }

    fun onSquareClick(row: Int, col: Int) {
        if (gameOverMessage != null || showPromotionDialog) return
        if (gameMode == GameMode.PVC && currentPlayer == Player.BLACK) return // Disable user input for AI

        val currentSelection = selectedPosition
        if (currentSelection == null) {
            val piece = board[row][col]
            if (piece != null && piece.player == currentPlayer) {
                selectedPosition = Position(row, col)
            }
        } else {
            val destination = Position(row, col)
            if (isValidMove(board, currentSelection, destination, enPassantTarget)) {
                executeMove(Move(currentSelection, destination))
            }
            selectedPosition = null
        }
    }

    fun onPromotionPieceSelected(pieceType: PieceType) {
        val pos = promotionPosition!!
        val newBoard = board.map { it.clone() }.toTypedArray()
        newBoard[pos.row][pos.col] = ChessPiece(currentPlayer, pieceType, hasMoved = true)
        board = newBoard
        showPromotionDialog = false
        promotionPosition = null

        val nextPlayer = if (currentPlayer == Player.WHITE) Player.BLACK else Player.WHITE
        if (isCheckmate(board, nextPlayer, enPassantTarget)) {
            gameOverMessage = "Checkmate! ${currentPlayer.name} wins!"
            if (currentPlayer == Player.WHITE) whiteWins++ else blackWins++
        } else if (isStalemate(board, nextPlayer, enPassantTarget)) {
            gameOverMessage = "Stalemate! It's a draw."
        } else {
            isCheck = isKingInCheck(board, nextPlayer)
        }
        currentPlayer = nextPlayer
    }
    
    LaunchedEffect(currentPlayer, board, gameMode) {
        if (gameMode == GameMode.PVC && currentPlayer == Player.BLACK && gameOverMessage == null) {
            delay(500) // Give user a moment to see the board
            val aiMoves = getAllValidMoves(board, Player.BLACK, enPassantTarget)
            aiMoves.randomOrNull()?.let { 
                executeMove(it)
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Chess Game", modifier = Modifier.padding(16.dp), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceAround) {
            Text("White Wins: $whiteWins", fontSize = 18.sp)
            Text("Black Wins: $blackWins", fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onNavigateBack) { Text("Back to Menu") }
        Spacer(modifier = Modifier.height(8.dp))

        Text("Turn: ${if(gameMode == GameMode.PVC && currentPlayer == Player.BLACK) "Computer" else currentPlayer.name}", modifier = Modifier.padding(8.dp), fontSize = 20.sp)
        if (isCheck && gameOverMessage == null) {
            Text("Check!", modifier = Modifier.padding(8.dp), color = Color.Red, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        if (gameOverMessage != null) {
            Text(gameOverMessage!!, modifier = Modifier.padding(8.dp), color = Color.Blue, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { resetBoard() }) {
                Text("Play Again")
            }
        }
        Chessboard(board, selectedPosition, ::onSquareClick)

        if (showPromotionDialog) {
            PromotionDialog(::onPromotionPieceSelected)
        }
    }
}

@Composable
fun Chessboard(
    board: Array<Array<ChessPiece?>>,
    selectedPosition: Position?,
    onSquareClick: (Int, Int) -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        board.forEachIndexed { i, row ->
            Row {
                row.forEachIndexed { j, piece ->
                    val isLightSquare = (i + j) % 2 != 0
                    val squareColor = if (isLightSquare) Color(0xFFF0D9B5) else Color(0xFFB58863)
                    val isSelected = selectedPosition?.let { it.row == i && it.col == j } ?: false

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .background(squareColor)
                            .border(if (isSelected) 4.dp else 0.dp, Color.Yellow)
                            .clickable { onSquareClick(i, j) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (piece != null) {
                            Text(
                                text = getPieceUnicode(piece),
                                fontSize = 40.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun ChessScreenPreview() {
    MyApplicationTheme {
        ChessScreen(gameMode = GameMode.PVP, onNavigateBack = {})
    }
}