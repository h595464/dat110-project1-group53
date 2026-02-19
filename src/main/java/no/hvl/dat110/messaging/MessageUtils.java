package no.hvl.dat110.messaging;

import java.util.Arrays;

import no.hvl.dat110.TODO;

public class MessageUtils {

	public static final int SEGMENTSIZE = 128;

	public static int MESSAGINGPORT = 8080;
	public static String MESSAGINGHOST = "localhost";

	public static byte[] encapsulate(Message message) {

		if (message == null) {
			throw new IllegalArgumentException("Message cannot be null");
		}

		byte[] data = message.getData();

		if (data.length > SEGMENTSIZE - 1) {
			throw new IllegalArgumentException(
					"Payload too large. Maximum allowed is " + (SEGMENTSIZE - 1) + " bytes"
			);
		}
		byte[] segment = new byte[SEGMENTSIZE];

		segment[0] = (byte) data.length;

		System.arraycopy(data, 0, segment, 1, data.length);

		return segment;
		
	}

	public static Message decapsulate(byte[] segment) {

		if (segment == null || segment.length != SEGMENTSIZE) {
			throw new IllegalArgumentException(
					"Segment must be exactly " + SEGMENTSIZE + " bytes"
			);
		}

		int length = segment[0] & 0xFF;

		if (length > SEGMENTSIZE - 1) {
			throw new IllegalArgumentException("Invalid payload length");
		}

		byte[] payload = Arrays.copyOfRange(segment, 1, 1 + length);

		return new Message(payload);
		
	}
	
}
