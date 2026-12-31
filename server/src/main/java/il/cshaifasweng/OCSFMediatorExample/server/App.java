package il.cshaifasweng.OCSFMediatorExample.server;

import java.io.IOException;

// starts the server, default port is 3000
public class App {

	 private static final int DEFAULT_PORT = 3000;

	 public static void main(String[] args) throws IOException {
		  int port = DEFAULT_PORT;
		if (args.length > 0) {
			  port = Integer.parseInt(args[0]);
		}
		SimpleServer server = new SimpleServer(port);
		server.listen();
	 }
}
