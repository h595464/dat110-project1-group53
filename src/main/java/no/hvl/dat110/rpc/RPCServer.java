package no.hvl.dat110.rpc;

import java.util.HashMap;

import no.hvl.dat110.messaging.MessageConnection;
import no.hvl.dat110.messaging.Message;
import no.hvl.dat110.messaging.MessagingServer;

public class RPCServer {

	private MessagingServer msgserver;
	private MessageConnection connection;

	private HashMap<Byte, RPCRemoteImpl> services;

	public RPCServer(int port) {
		this.msgserver = new MessagingServer(port);
		this.services = new HashMap<>();
	}

	public void run() {

		RPCRemoteImpl rpcstop = new RPCServerStopImpl(RPCCommon.RPIDSTOP, this);
		services.put(RPCCommon.RPIDSTOP, rpcstop);

		connection = msgserver.accept();

		boolean stop = false;

		while (!stop) {

			try {

				Message requestmsg = connection.receive();
				if (requestmsg == null) {
					break;
				}

				byte[] requestData = requestmsg.getData();
				byte rpcid = requestData[0];

				byte[] param = RPCUtils.decapsulate(requestData);

				RPCRemoteImpl service = services.get(rpcid);

				byte[] result = service.invoke(param);

				byte[] replyData = RPCUtils.encapsulate(rpcid, result);

				connection.send(new Message(replyData));

				if (rpcid == RPCCommon.RPIDSTOP) {
					System.out.println("RPC server executing stop");
					stop = true;
				}

			} catch (Exception e) {
				e.printStackTrace();
				break;
			}
		}
	}

	public void register(byte rpcid, RPCRemoteImpl impl) {
		services.put(rpcid, impl);
	}

	public void stop() {

		if (connection != null) {
			connection.close();
		}

		if (msgserver != null) {
			msgserver.stop();
		}
	}
}
