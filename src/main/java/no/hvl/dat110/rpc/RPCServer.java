package no.hvl.dat110.rpc;

import java.util.HashMap;
import no.hvl.dat110.messaging.Message;
import no.hvl.dat110.messaging.MessageConnection;
import no.hvl.dat110.messaging.MessagingServer;

public class RPCServer {

	private MessagingServer msgserver;
	private MessageConnection connection;
	private HashMap<Byte,RPCRemoteImpl> services;
	private boolean running = false;
	private int port;

	public RPCServer(int port) {
		this.port = port;
		this.msgserver = new MessagingServer(port);
		this.services = new HashMap<>();
		System.out.println("RPC Server created on port " + port);
	}

	public void run() {

		// Ensure stop RPC is registered
		if (!services.containsKey(RPCCommon.RPIDSTOP)) {
			services.put(RPCCommon.RPIDSTOP, new RPCServerStopImpl(RPCCommon.RPIDSTOP, this));
		}

		running = true;

		System.out.println("RPC SERVER RUN - Services: " + services.size());

		try {
			// Accept a client connection (blocking)
			connection = msgserver.accept();
			System.out.println("RPC SERVER ACCEPTED");

			while (running) {

				Message request = connection.receive();
				if (request == null) break; // client disconnected

				byte[] data = request.getData();
				if (data.length < 1) continue;

				byte rpcid = data[0];
				byte[] param = RPCUtils.decapsulate(data);

				RPCRemoteImpl service = services.get(rpcid);

				byte[] result;
				if (service != null) {
					result = service.invoke(param);
				} else {
					result = RPCUtils.marshallVoid();
				}

				// send back reply
				byte[] reply = RPCUtils.encapsulate(rpcid, result);
				connection.send(new Message(reply));

				// stop the server if stop RPC was called
				if (rpcid == RPCCommon.RPIDSTOP) {
					running = false;
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			stop();
		}
	}

	public void register(byte rpcid, RPCRemoteImpl impl) {
		services.put(rpcid, impl);
		System.out.println("Registered RPC method with ID: " + rpcid + ", Total services: " + services.size());
	}

	public void stop() {
		running = false;

		try { if (connection != null) connection.close(); } catch (Exception ignored) {}
		connection = null;

		try { if (msgserver != null) msgserver.stop(); } catch (Exception ignored) {}
		msgserver = null;

		System.out.println("RPC SERVER STOPPED");
	}
}
