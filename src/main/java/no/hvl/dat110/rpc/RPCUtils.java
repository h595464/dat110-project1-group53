package no.hvl.dat110.rpc;

import java.nio.ByteBuffer;

public class RPCUtils {

	// Utility method to encapsulate RPC ID and payload into a single message
	public static byte[] encapsulate(byte rpcid, byte[] payload) {
		byte[] rpcmsg = new byte[payload.length + 1];
		rpcmsg[0] = rpcid;
		System.arraycopy(payload, 0, rpcmsg, 1, payload.length);
		return rpcmsg;
	}

	// Utility method to decapsulate the payload from an RPC message
	public static byte[] decapsulate(byte[] rpcmsg) {
		byte[] payload = new byte[rpcmsg.length - 1];
		System.arraycopy(rpcmsg, 1, payload, 0, payload.length);
		return payload;
	}

	// Marshall a String to byte array
	public static byte[] marshallString(String str) {
		return str.getBytes();
	}

	// Unmarshall a byte array to String
	public static String unmarshallString(byte[] data) {
		return new String(data);
	}

	// Marshall a void value (empty array)
	public static byte[] marshallVoid() {
		return new byte[0];
	}

	// Unmarshall a void value (do nothing)
	public static void unmarshallVoid(byte[] data) {
		// Nothing to do for void
	}

	// Marshall a boolean to byte array
	public static byte[] marshallBoolean(boolean b) {
		byte[] encoded = new byte[1];
		encoded[0] = (byte) (b ? 1 : 0);
		return encoded;
	}

	// Unmarshall a byte array to boolean
	public static boolean unmarshallBoolean(byte[] data) {
		return data[0] > 0;
	}

	// Marshall an integer to byte array (4 bytes)
	public static byte[] marshallInteger(int x) {
		ByteBuffer buffer = ByteBuffer.allocate(4);
		buffer.putInt(x);
		return buffer.array();
	}

	// Unmarshall a byte array to integer
	public static int unmarshallInteger(byte[] data) {
		ByteBuffer buffer = ByteBuffer.wrap(data);
		return buffer.getInt();
	}
}