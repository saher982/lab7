package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState.Status;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.SubscribedClient;

import java.io.IOException;
import java.util.ArrayList;

// the server runs the game, checks the moves and updates both players
public class SimpleServer extends AbstractServer {

	// the players in the game now, max 2
	 private final ArrayList<SubscribedClient> players = new ArrayList<>();
	 private Game game = null;   // null when waiting for a second player

	public SimpleServer(int port) {
		 super(port);
	  }

	@Override
	protected void serverStarted() {
		System.out.println("Server is listening on port " + getPort());
	 }

	// gets one message at a time so two moves cant mix
	@Override
	protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
		  if (msg instanceof Move) {
			 handleMove((Move) msg, client);
		 } else if ("join".equals(msg)) {
			handleJoin(client);
		 }
	}

	private void handleJoin(ConnectionToClient client) {
		if (indexOf(client) != -1) {
			 return;   // already in the game
		}
		if (players.size() == 2) {
			 send(client, new GameState(Status.GAME_FULL));
			return;
		}

		players.add(new SubscribedClient(client));
		System.out.println("Player joined: " + client);

		if (players.size() == 1) {
			send(client, new GameState(Status.WAITING));
		} else {
			game = new Game();
			 System.out.println("Game started, " + game.getSymbol(game.getTurn()) + " goes first");
			 updatePlayers();
		}
	}

	private void handleMove(Move move, ConnectionToClient client) {
		int player = indexOf(client);
		if (game == null || player == -1) {
			  return;
		 }
		  if (!game.play(player, move.getRow(), move.getCol())) {
			return;   // not his turn or the cell is taken
		}
		 System.out.println(game.getSymbol(player) + " played row " + (move.getRow() + 1)
				+ ", column " + (move.getCol() + 1));
		updatePlayers();

		if (game.isOver()) {
			System.out.println(game.getWinner() == -1 ? "Game over, draw"
					 : "Game over, " + game.getSymbol(game.getWinner()) + " won");
			// next two players that join start a new game
			players.clear();
			game = null;
		 }
	}

	// send each player the game from his side
	private void updatePlayers() {
		for (int i = 0; i < players.size(); i++) {
			Status status = Status.PLAYING;
			if (game.isOver()) {
				  if (game.getWinner() == -1) {
					status = Status.DRAW;
				} else {
					status = game.getWinner() == i ? Status.WON : Status.LOST;
				}
			}
			boolean myTurn = !game.isOver() && game.getTurn() == i;
			send(players.get(i).getClient(),
					new GameState(status, game.copyBoard(), game.getSymbol(i), myTurn));
		}
	  }

	// a player left, the other one waits for a new player
	private void removePlayer(ConnectionToClient client) {
		int player = indexOf(client);
		if (player == -1) {
			return;
		}
		players.remove(player);
		game = null;
		System.out.println("Player left");
		 if (!players.isEmpty()) {
			 send(players.get(0).getClient(), new GameState(Status.OPPONENT_LEFT));
		 }
	}

	  @Override
	protected synchronized void clientDisconnected(ConnectionToClient client) {
		removePlayer(client);
	}

	 @Override
	protected synchronized void clientException(ConnectionToClient client, Throwable exception) {
		removePlayer(client);
	}

	// index of the client in the list, -1 if hes not playing
	private int indexOf(ConnectionToClient client) {
		for (int i = 0; i < players.size(); i++) {
			if (players.get(i).getClient() == client) {
				return i;
			}
		 }
		return -1;
	 }

	 private void send(ConnectionToClient client, GameState state) {
		try {
			client.sendToClient(state);
		} catch (IOException e) {
			 System.out.println("Could not send to " + client);
		}
	 }
}
