package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

// a move the player wants to make, sent from the client to the server
public class Move implements Serializable {

	private static final long serialVersionUID = 1L;

	private final int row;
	private final int col;

	public Move(int row, int col) {
		this.row = row;
		this.col = col;
	 }

	public int getRow() {
		return row;
	}

	public int getCol() {
		return col;
	}
}
