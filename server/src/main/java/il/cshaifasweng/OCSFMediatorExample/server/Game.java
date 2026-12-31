package il.cshaifasweng.OCSFMediatorExample.server;

import java.util.Arrays;
import java.util.Random;

// one game, has the board and whose turn it is and who won
// the players are 0 and 1
public class Game {

	private final char[][] board = new char[3][3];
	private final char[] symbols = new char[2];
	private int turn;
	  private int moves = 0;
	private int winner = -1;   // -1 means no winner

	public Game() {
		for (char[] row : board) {
			 Arrays.fill(row, ' ');
		}

		// random symbols and random player that starts
		Random random = new Random();
		boolean firstIsX = random.nextBoolean();
		symbols[0] = firstIsX ? 'X' : 'O';
		symbols[1] = firstIsX ? 'O' : 'X';
		turn = random.nextInt(2);
	}

	// makes a move, false if its not allowed
	public boolean play(int player, int row, int col) {
		if (isOver() || player != turn) {
			return false;
		}
		 if (row < 0 || row > 2 || col < 0 || col > 2 || board[row][col] != ' ') {
			return false;
		}

		board[row][col] = symbols[player];
		moves++;
		if (hasLine(symbols[player])) {
			winner = player;
		}
		turn = 1 - turn;
		return true;
	}

	 // checks rows, columns and diagonals
	private boolean hasLine(char s) {
		for (int i = 0; i < 3; i++) {
			if (board[i][0] == s && board[i][1] == s && board[i][2] == s) {
				return true;
			}
			 if (board[0][i] == s && board[1][i] == s && board[2][i] == s) {
				return true;
			}
		 }
		return board[1][1] == s
				&& ((board[0][0] == s && board[2][2] == s) || (board[0][2] == s && board[2][0] == s));
	}

	public boolean isOver() {
		return winner != -1 || moves == 9;
	}

	public int getWinner() {
		 return winner;
	}

	public int getTurn() {
		return turn;
	 }

	public char getSymbol(int player) {
		 return symbols[player];
	}

	public char[][] copyBoard() {
		char[][] copy = new char[3][];
		for (int i = 0; i < 3; i++) {
			 copy[i] = board[i].clone();
		  }
		return copy;
	}
}
