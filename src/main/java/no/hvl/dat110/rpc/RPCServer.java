package no.hvl.dat110.rpc;

import java.util.HashMap;
import no.hvl.dat110.messaging.*;

public class RPCServer {

	private MessagingServer server;
	private MessageConnection connection;
	private boolean running = true;
	private int port;

	// Map to store registered RPC methods
	private HashMap<Byte, RPCRemoteImpl> services;

	public RPCServer(int port) {
		this.port = port;
		this.server = new MessagingServer(port);
		this.services = new HashMap<>();

		// Register the built-in stop method (ID 0)
		// Note: This will be registered separately using register()
	}

	// Register an RPC service
	public void register(byte rpcid, RPCRemoteImpl impl) {
		services.put(rpcid, impl);
		System.out.println("Registered RPC method with ID: " + rpcid);
	}

	// Start the RPC server
	public void run() {
		System.out.println("RPC SERVER RUN - Services: " + services.size());

		while (running) {
			try {
				// Accept a client connection
				connection = server.accept();
				System.out.println("RPC SERVER ACCEPTED");

				// Process client requests
				while (running) {
					// Receive the request message
					Message requestMsg = connection.receive();

					if (requestMsg == null) {
						System.out.println("Client disconnected");
						break; // Client disconnected
					}

					byte[] requestData = requestMsg.getData();

					// Extract the RPC ID (first byte)
					byte rpcid = requestData[0];

					// Extract the payload (parameters)
					byte[] param = RPCUtils.decapsulate(requestData);

					// Find the service to handle this request
					RPCRemoteImpl service = services.get(rpcid);

					byte[] result;

					if (service != null) {
						System.out.println("Invoking RPC method with ID: " + rpcid);
						// Invoke the service method
						result = service.invoke(param);
					} else {
						// Unknown RPC ID, return empty result
						result = RPCUtils.marshallVoid();
						System.err.println("RPC ERROR: Unknown rpcid: " + rpcid);
					}

					// Encapsulate the result with the RPC ID
					byte[] responseData = RPCUtils.encapsulate(rpcid, result);

					// Send the response
					connection.send(new Message(responseData));
				}

				// Close the connection when done
				if (connection != null) {
					connection.close();
					connection = null;
				}

			} catch (Exception e) {
				if (running) {
					System.err.println("RPC server error: " + e.getMessage());
					e.printStackTrace();
				}
			}
		}

		// Stop the server
		server.stop();
		System.out.println("RPC SERVER STOPPED");
	}

	// Stop the RPC server
	public void stop() {
		System.out.println("Stopping RPC server...");
		running = false;

		try {
			if (connection != null) {
				connection.close();
				connection = null;
			}

			if (server != null) {
				server.stop();
			}
		} catch (Exception e) {
			System.err.println("Error stopping server: " + e.getMessage());
		}
	}

	public boolean isRunning() {
		return running;
	}
}