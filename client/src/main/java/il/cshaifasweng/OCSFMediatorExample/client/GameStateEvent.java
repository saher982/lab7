package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.GameState;

// event for a new game state from the server
public class GameStateEvent {

	 private final GameState state;

	public GameStateEvent(GameState state) {
		 this.state = state;
	}

	public GameState getState() {
		 return state;
	}
}
