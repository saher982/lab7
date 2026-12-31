package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.client.ocsf.AbstractClient;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import org.greenrobot.eventbus.EventBus;

// the connection to the server, posts what it gets on the EventBus
public class SimpleClient extends AbstractClient {

	private static SimpleClient client = null;

	private SimpleClient(String host, int port) {
		super(host, port);
	}

	@Override
	protected void handleMessageFromServer(Object msg) {
		if (msg instanceof GameState) {
			EventBus.getDefault().post(new GameStateEvent((GameState) msg));
		}
	}

	 @Override
	protected void connectionException(Exception exception) {
		 EventBus.getDefault().post(new ConnectionLostEvent());
	}

	 // the real host and port come from the connect screen
	 public static SimpleClient getClient() {
		if (client == null) {
			client = new SimpleClient("localhost", 3000);
		}
		return client;
	}
}
