package no.hvl.dat110.messaging;


import java.io.IOException;
import java.net.Socket;

import no.hvl.dat110.TODO;

public class MessagingClient {

	// name/IP address of the messaging server
	private String server;

	// server port on which the messaging server is listening
	private int port;

	public MessagingClient(String server, int port) {
		this.server = server;
		this.port = port;
	}

	// setup of a messaging connection to a messaging server
	public MessageConnection connect () {

		Socket clientSocket = null;
		MessageConnection connection = null;


		try {

			clientSocket = new Socket(server, port);
			connection = new MessageConnection(clientSocket);

		} catch (IOException e) {
			e.printStackTrace();
		} catch (Exception e) {
            throw new RuntimeException(e);
        }

        return connection;
	}
}
