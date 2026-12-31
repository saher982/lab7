package il.cshaifasweng.OCSFMediatorExample.client;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;

// first screen, asks for the ip and port and connects
public class ConnectController {

	@FXML
	private TextField hostField;

	@FXML
	private TextField portField;

	@FXML
	private Button connectButton;

	@FXML
	private Label messageLabel;

	@FXML
	void onConnectClick(ActionEvent event) {
		String host = hostField.getText().trim();
		int port;
		try {
			port = Integer.parseInt(portField.getText().trim());
		} catch (NumberFormatException e) {
			port = -1;
		}
		 if (host.isEmpty() || port < 1 || port > 65535) {
			messageLabel.setText("Please enter an address and a valid port");
			return;
		}

		connectButton.setDisable(true);
		messageLabel.setText("Connecting...");

		SimpleClient client = SimpleClient.getClient();
		 client.setHost(host);
		client.setPort(port);

		// connect on another thread so the window doesnt freeze
		Thread thread = new Thread(() -> {
			try {
				  client.openConnection();
				Platform.runLater(this::openGame);
			} catch (IOException e) {
				Platform.runLater(() -> {
					messageLabel.setText("Could not connect to the server");
					connectButton.setDisable(false);
				});
			  }
		});
		thread.setDaemon(true);
		thread.start();
	}

	 private void openGame() {
		  try {
			App.setRoot("game");
		 } catch (IOException e) {
			messageLabel.setText("Could not open the game screen");
		}
	}
}
