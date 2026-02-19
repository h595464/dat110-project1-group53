package no.hvl.dat110.messaging;


import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.Socket;

import no.hvl.dat110.TODO;


public class MessageConnection {

	private DataOutputStream outStream; // for writing bytes to the underlying TCP connection
	private DataInputStream inStream; // for reading bytes from the underlying TCP connection
	private Socket socket; // socket for the underlying TCP connection

	public MessageConnection(Socket socket) {

		try {

			this.socket = socket;

			outStream = new DataOutputStream(socket.getOutputStream());

			inStream = new DataInputStream (socket.getInputStream());

		} catch (IOException ex) {

			System.out.println("Connection: " + ex.getMessage());
			ex.printStackTrace();
		}
	}

	public void send(Message message) throws IOException {

		byte[] data = message.getData();
		int length = message.getData().length;
		// TODO - START

		// encapsulate the data contained in the Message and write to the output stream

		outStream.writeInt(length);
		outStream.write(data,0,length);
		outStream.flush();

		// TODO - END

	}

	public Message receive() throws IOException {

		byte[] segment = new byte[MessageUtils.SEGMENTSIZE];
		int totalRead = 0;

		while (totalRead < MessageUtils.SEGMENTSIZE) {

			int read = inStream.read(segment, totalRead,
					MessageUtils.SEGMENTSIZE - totalRead);

			if (read == -1)
				throw new EOFException("Connection closed");

			totalRead += read;
		}

		return MessageUtils.decapsulate(segment);
	}


	// close the connection by closing streams and the underlying socket
	public void close() {

		try {

			outStream.close();
			inStream.close();

			socket.close();

		} catch (IOException ex) {

			System.out.println("Connection: " + ex.getMessage());
			ex.printStackTrace();
		}
	}
}