package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

// what the server sends to each player after every change in the game
// every player gets it from his own side
public class GameState implements Serializable {

	private static final long serialVersionUID = 1L;

	public enum Status { WAITING, PLAYING, WON, LOST, DRAW, OPPONENT_LEFT, GAME_FULL }

	 private final Status status;
	private final char[][] board;   // 'X', 'O' or ' ' for an empty cell
	private final char symbol;      // the symbol of this player
	private final boolean myTurn;

	public GameState(Status status, char[][] board, char symbol, boolean myTurn) {
		this.status = status;
		this.board = board;
		this.symbol = symbol;
		this.myTurn = myTurn;
	}

	// for messages without a board, like waiting
	 public GameState(Status status) {
		this(status, null, ' ', false);
	}

	public Status getStatus() {
		return status;
	}

	public char[][] getBoard() {
		 return board;
	}

	  public char getSymbol() {
		return symbol;
	}

	public boolean isMyTurn() {
		 return myTurn;
	}
}
