package no.hvl.dat110.messaging;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

public class MessageConnection {

	private Socket socket;
	private InputStream in;
	private OutputStream out;

	public MessageConnection(Socket socket) throws Exception {
		this.socket = socket;
		this.in = socket.getInputStream();
		this.out = socket.getOutputStream();
	}

	public void send(Message message) throws Exception {
		byte[] segment = MessageUtils.encapsulate(message);
		out.write(segment);
		out.flush();
	}

	public Message receive() throws Exception {
		byte[] segment = new byte[MessageUtils.SEGMENTSIZE];
		int read = 0;
		while (read < segment.length) {
			int r = in.read(segment, read, segment.length - read);
			if (r == -1) throw new Exception("Client disconnected");
			read += r;
		}
		return MessageUtils.decapsulate(segment);
	}

	public void close() {
		try { if (socket != null) socket.close(); } catch (Exception ignored) {}
	}
}
