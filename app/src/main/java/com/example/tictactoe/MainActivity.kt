package com.example.tictactoecheat

/*
 ============================================
  Tic Tac Toe – Student Instructions
 ============================================

 You are building the GAME LOGIC for Tic Tac Toe.
 The UI (buttons, grid, text) is already done for you in Jetpack Compose.

 Your job is to make the game actually *work* by filling in the TODOs
 in the functions at the bottom of this file.

 --------------------------------------------
  Overall Goal
 --------------------------------------------
 - The human player is 'X'.
 - The computer is 'O'.
 - The human taps on a cell to place an 'X'.
 - After the human moves, the computer makes an 'O' move.
 - The game should correctly detect:
     * A win for X
     * A win for O
     * A draw (board is full, no winner)

 --------------------------------------------
  Suggested Work Order
 --------------------------------------------

 1. Understand TicTacToeState
    - Look at the TicTacToeState data class.
    - Make sure you know what each property means:
        * board (List<Char>) – 9 cells containing 'X', 'O', or ' ' (space for empty).
        * isHumanTurn (Boolean) – true when it's the human's turn.
        * winner (Char?) – 'X', 'O', or null.
        * isDraw (Boolean) – true when the board is full and no winner.

 2. Implement checkWinner(board)
    - Go to the function checkWinner.
    - Use the list "winningLines" to test all row/column/diagonal lines.
    - If any line has three of the same non-space character, return 'X' or 'O'.
    - Otherwise, return null.
    - TEST IDEA: Hard-code a board with a winning line and call checkWinner
      from somewhere temporary (or unit tests if you know how).

 3. Implement isBoardFull(board)
    - Return true if there are NO ' ' (space) characters in the board.
    - Return false otherwise.

 4. Implement findWinningMove(board, player)
    - For each winning line (a, b, c):
        * Count how many cells contain "player" ('X' or 'O').
        * Count how many cells are empty (' ').
        * If the player has 2 and there is 1 empty, return the empty index.
    - If you never find such a line, return null.
    - This is used both to:
        * Let the AI win if possible.
        * Let the AI block the human from winning.

 5. Implement bestMove(board, aiChar, humanChar)
    - Use the rules in the TODO comment:
        1. If AI can win this move (findWinningMove for aiChar), do that.
        2. Else, if AI can block human (findWinningMove for humanChar), do that.
        3. Else, if center (index 4) is empty, take it.
        4. Else, choose a random empty corner (0, 2, 6, 8) if any are empty.
        5. Else, choose any random empty cell.
        6. If there are no empty cells, return null.

 6. Implement handleHumanMove(oldState, index)
    - Follow the step-by-step instructions in its TODO.
    - High-level idea:
        * Ignore invalid moves (wrong turn, cell already used, game already over).
        * Place 'X' where the human tapped.
        * Check for X win or draw.
        * If game continues:
             - Use bestMove(...) to choose where 'O' goes.
             - Place 'O'.
             - Check again for O win or draw.
        * Return a NEW TicTacToeState (use copy()) with updated board and flags.

 7. Playtest!
    - Run the app.
    - Try winning as X.
    - Try letting the AI win.
    - Try forcing a draw.
    - Make sure:
        * Status text at the top matches what's happening.
        * Restart button resets everything correctly.

 --------------------------------------------
  RULE: Don't change the UI structure.
 --------------------------------------------
 - Leave the composable functions (TicTacToeGame, Board, BoardCell) as-is
   except for reading the TODO comments.
 - You are mainly working in:
     * handleHumanMove
     * checkWinner
     * isBoardFull
     * bestMove
     * findWinningMove

 When all TODOs are gone and the game behaves correctly,
 you’ve built a full playable Tic Tac Toe game.
*/

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TicTacToeApp()
        }
    }
}

@Composable
fun TicTacToeApp() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            TicTacToeGame()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TicTacToeAppPreview() {
    TicTacToeApp()
}

data class TicTacToeState(
    val board: List<Char> = List(9) { ' ' }, 
    val isHumanTurn: Boolean = true,
    val winner: Char? = null,
    val isDraw: Boolean = false
)

@Composable
fun TicTacToeGame() {
    var state by remember { mutableStateOf(TicTacToeState()) }

    // This text depends on the current game state.
    val statusText = when {
        state.winner == 'X' -> "You somehow won, congrats!"
        state.winner == 'O' -> "THe computer won you human scum! 🤖"
        state.isDraw        -> "Yo U suck. 😐"
        state.isHumanTurn   -> "Your turn (X)."
        else                -> "Computer's turn (O)…"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101020)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Tic Tac Toe",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                text = statusText,
                color = Color.White,
                fontSize = 18.sp,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Board(
                board = state.board,
                enabled = state.winner == null && !state.isDraw && state.isHumanTurn,
                onCellClick = { index ->

                    state = handleHumanMove(state, index)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(onClick = {

                state = TicTacToeState()
            }) {
                Text(text = "Restart")
            }
        }
    }
}

@Composable
fun Board(
    board: List<Char>,
    enabled: Boolean,
    onCellClick: (Int) -> Unit
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (row in 0 until 3) {
            Row {
                for (col in 0 until 3) {
                    val index = row * 3 + col
                    BoardCell(
                        symbol = board[index],
                        enabled = enabled && board[index] == ' ',
                        onClick = { onCellClick(index) }
                    )
                }
            }
        }
    }
}

@Composable
fun BoardCell(
    symbol: Char,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(96.dp)
            .border(width = 2.dp, color = Color.White)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (symbol == ' ') "" else symbol.toString(),
            color = Color.White,
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private val winningLines = listOf(
    listOf(0, 1, 2),
    listOf(3, 4, 5),
    listOf(6, 7, 8),
    listOf(0, 3, 6),
    listOf(1, 4, 7),
    listOf(2, 5, 8),
    listOf(0, 4, 8),
    listOf(2, 4, 6)
)

fun handleHumanMove(oldState: TicTacToeState, index: Int): TicTacToeState {
    if (oldState.winner != null || oldState.isDraw) return oldState

    if (!oldState.isHumanTurn) return oldState

    if (index !in 0..8) return oldState
    if (oldState.board[index] != ' ') return oldState

    val newBoard = oldState.board.toMutableList()

    newBoard[index] = 'X'

    val winnerAfterHuman = checkWinner(newBoard)
    if (winnerAfterHuman == 'X') {
        return oldState.copy(
            board = newBoard.toList(),
            winner = 'X',
            isHumanTurn = false
        )
    }

    if (isBoardFull(newBoard)) {
        return oldState.copy(
            board = newBoard.toList(),
            isDraw = true,
            isHumanTurn = false
        )
    }

    val aiMove = bestMove(newBoard, aiChar = 'O', humanChar = 'X')
    if (aiMove != null) {
        newBoard[aiMove] = 'O'
    }

    val winnerAfterAI = checkWinner(newBoard)
    if (winnerAfterAI == 'O') {
        return oldState.copy(
            board = newBoard.toList(),
            winner = 'O',
            isHumanTurn = false
        )
    }

    if (isBoardFull(newBoard)) {
        return oldState.copy(
            board = newBoard.toList(),
            isDraw = true,
            isHumanTurn = false
        )
    }

    return oldState.copy(
        board = newBoard.toList(),
        isHumanTurn = true
    )
}

fun checkWinner(board: List<Char>): Char? {
    for (line in winningLines) {
        if (board[line[0]] == board[line[1]] &&
            board[line[1]] == board[line[2]] &&
            board[line[0]] != ' ') {
            return board[line[0]]
        }
    }
    return null
}

fun isBoardFull(board: List<Char>): Boolean {
    return !board.contains(' ')
}

fun bestMove(board: List<Char>, aiChar: Char, humanChar: Char): Int? {
    val winningForAI = findWinningMove(board, aiChar)
    if (winningForAI != null) return winningForAI

    val blockHuman = findWinningMove(board, humanChar)
    if (blockHuman != null) return blockHuman

    if (board[4] == ' ') return 4

    val corners = listOf(0, 2, 6, 8).filter { board[it] == ' ' }
    if (corners.isNotEmpty()) return corners.random()

    val empties = board.indices.filter { board[it] == ' ' }
    if (empties.isNotEmpty()) return empties.random()

    return null
}

fun findWinningMove(board: List<Char>, player: Char): Int? {
    for (line in winningLines) {
        val a = board[line[0]]
        val b = board[line[1]]
        val c = board[line[2]]

        val playerCount = listOf(a, b, c).count { it == player }
        val emptyCount = listOf(a, b, c).count { it == ' ' }

        if (playerCount == 2 && emptyCount == 1) {
            for (pos in line) {
                if (board[pos] == ' ') return pos
            }
        }
    }
    return null
}