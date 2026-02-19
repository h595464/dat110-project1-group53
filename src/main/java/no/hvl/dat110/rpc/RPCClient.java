package no.hvl.dat110.rpc;

import no.hvl.dat110.messaging.Message;
import no.hvl.dat110.messaging.MessagingClient;
import no.hvl.dat110.messaging.MessageConnection;

public class RPCClient {

	private MessageConnection connection;
	private String server;
	private int port;

	public RPCClient(String server, int port) {
		this.server = server;
		this.port = port;
	}

	public void connect() {
		MessagingClient client = new MessagingClient(server, port);
		connection = client.connect();
		System.out.println("RPC Client connected to " + server + ":" + port);
	}

	public void disconnect() {
		if (connection != null) {
			connection.close();
			System.out.println("RPC Client disconnected");
		}
	}

	public byte[] call(byte rpcid, byte[] param) {

		byte[] returnval = null;

		try {
			// Encapsulate the RPC ID and parameters
			byte[] request = RPCUtils.encapsulate(rpcid, param);

			// Send request
			connection.send(new Message(request));

			// Receive response
			Message response = connection.receive();

			if (response != null) {
				// Decapsulate to get return value
				returnval = RPCUtils.decapsulate(response.getData());
			}

		} catch (Exception e) {
			System.err.println("RPC call error: " + e.getMessage());
		}

		return returnval;
	}
}