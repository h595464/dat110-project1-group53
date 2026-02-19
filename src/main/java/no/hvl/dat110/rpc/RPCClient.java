package no.hvl.dat110.rpc;

import no.hvl.dat110.messaging.*;

public class RPCClient {

	private MessageConnection connection;
	private String server;
	private int port;

	public RPCClient(String server, int port) {
		this.server = server;
		this.port = port;
	}

	// Connect to the RPC server
	public void connect() {
		MessagingClient client = new MessagingClient(server, port);
		connection = client.connect();
	}

	// Disconnect from the RPC server
	public void disconnect() {
		if (connection != null) {
			connection.close();
			connection = null;
		}
	}

	// Perform an RPC call
	public byte[] call(byte rpcid, byte[] param) {
		byte[] returnval = null;

		try {
			// Encapsulate the RPC ID and parameters
			byte[] request = RPCUtils.encapsulate(rpcid, param);

			// Send the request message
			connection.send(new Message(request));

			// Receive the response message
			Message response = connection.receive();

			if (response != null) {
				// Decapsulate the response to get the return value
				returnval = RPCUtils.decapsulate(response.getData());
			}

		} catch (Exception e) {
			System.err.println("RPC call error: " + e.getMessage());
		}

		return returnval;
	}
}