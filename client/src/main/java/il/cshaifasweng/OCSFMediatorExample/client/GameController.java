package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.io.IOException;

// the game screen, sends moves to the server and shows what it answers
public class GameController {

	 @FXML
	private GridPane grid;

	@FXML
	private Label symbolLabel;

	 @FXML
	private Label statusLabel;

	@FXML
	private Button newGameButton;

	private final Button[][] cells = new Button[3][3];

	@FXML
	void initialize() {
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 3; col++) {
				 Move move = new Move(row, col);
				Button cell = new Button();
				cell.setMinSize(100, 100);
				  cell.setMaxSize(100, 100);
				cell.setOnAction(event -> sendToServer(move));
				cells[row][col] = cell;
				grid.add(cell, col, row);
			}
		}
		clearBoard();

		// register first so we dont miss the answer
		EventBus.getDefault().register(this);
		sendToServer("join");
	}

	@FXML
	 void onNewGameClick(ActionEvent event) {
		newGameButton.setVisible(false);
		sendToServer("join");
	 }

	 // runLater because only the JavaFX thread can change the screen
	@Subscribe
	  public void onGameState(GameStateEvent event) {
		Platform.runLater(() -> showState(event.getState()));
	}

	@Subscribe
	public void onConnectionLost(ConnectionLostEvent event) {
		Platform.runLater(this::showDisconnected);
	}

	  private void showState(GameState state) {
		 if (state.getBoard() == null) {
			clearBoard();
		} else {
			showBoard(state);
			symbolLabel.setText("You are " + state.getSymbol());
		}

		switch (state.getStatus()) {
			case WAITING:
				  statusLabel.setText("Waiting for another player...");
				 break;
			case PLAYING:
				statusLabel.setText(state.isMyTurn() ? "Your turn" : "The other player's turn");
				break;
			 case WON:
				statusLabel.setText("You won!");
				 newGameButton.setVisible(true);
				break;
			case LOST:
				statusLabel.setText("You lost");
				 newGameButton.setVisible(true);
				break;
			case DRAW:
				statusLabel.setText("It's a draw");
				newGameButton.setVisible(true);
				break;
			case OPPONENT_LEFT:
				 statusLabel.setText("The other player left. Waiting for another player...");
				  break;
			case GAME_FULL:
				statusLabel.setText("There are already two players, try again later");
				 newGameButton.setVisible(true);
				break;
		}
	}

	// can click only empty cells and only on my turn
	private void showBoard(GameState state) {
		for (int row = 0; row < 3; row++) {
			 for (int col = 0; col < 3; col++) {
				char c = state.getBoard()[row][col];
				Button cell = cells[row][col];
				cell.setText(c == ' ' ? "" : String.valueOf(c));
				cell.setDisable(c != ' ' || !state.isMyTurn());
				 cell.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-opacity: 1; -fx-text-fill: "
						+ (c == 'X' ? "#1565c0" : "#c62828") + ";");
			}
		}
	 }

	private void clearBoard() {
		symbolLabel.setText("");
		for (Button[] row : cells) {
			for (Button cell : row) {
				  cell.setText("");
				cell.setDisable(true);
			 }
		}
	}

	private void showDisconnected() {
		clearBoard();
		newGameButton.setVisible(false);
		statusLabel.setText("Lost the connection to the server");
	 }

	private void sendToServer(Object msg) {
		try {
			SimpleClient.getClient().sendToServer(msg);
		 } catch (IOException e) {
			showDisconnected();
		}
	}
}
