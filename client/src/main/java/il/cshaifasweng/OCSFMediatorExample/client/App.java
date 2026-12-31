package il.cshaifasweng.OCSFMediatorExample.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

// opens the connect screen
public class App extends Application {

	private static Scene scene;

	  @Override
	 public void start(Stage stage) throws IOException {
		scene = new Scene(loadFXML("connect"), 420, 500);
		 stage.setTitle("Tic Tac Toe");
		stage.setScene(scene);
		stage.show();
	}

	static void setRoot(String fxml) throws IOException {
		scene.setRoot(loadFXML(fxml));
	 }

	private static Parent loadFXML(String fxml) throws IOException {
		  FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
		  return fxmlLoader.load();
	  }

	// close the connection when the window closes
	@Override
	public void stop() throws Exception {
		SimpleClient.getClient().closeConnection();
		 super.stop();
	 }

	public static void main(String[] args) {
		 launch();
	}
}
