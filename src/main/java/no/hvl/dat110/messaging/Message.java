package no.hvl.dat110.messaging;

import no.hvl.dat110.TODO;

public class Message {

	// the up to 127 bytes of data (payload) that a message can hold
	private byte[] data;
	private final int MAX_DATA = 127;

	// construction a Message with the data provided
	public Message(byte[] data) {
		// TODO - START
		if (data == null) {
			throw new IllegalArgumentException("Data cannot be null");
		}
		if (data.length > MAX_DATA) {
			throw new IllegalArgumentException("Too much data, " + MAX_DATA +
					"is the maximum amount of bytes");
		}
		this.data = data.clone();
		// TODO - END
	}

	public byte[] getData() {
		return this.data; 
	}

}
