package no.hvl.dat110.system.display;

import no.hvl.dat110.TODO;
import no.hvl.dat110.rpc.RPCRemoteImpl;
import no.hvl.dat110.rpc.RPCUtils;
import no.hvl.dat110.rpc.RPCServer;

public class DisplayImpl extends RPCRemoteImpl {

	public DisplayImpl(byte rpcid, RPCServer rpcserver) {
		super(rpcid, rpcserver);
	}

	public void write(String message) {
		System.out.println("DISPLAY:" + message);
	}

	public byte[] invoke(byte[] param) {

		byte[] returnval = null;

		// Unmarshall the parameter - the param contains the marshalled String
		String message = RPCUtils.unmarshallString(param);

		// Call the actual write method with the unmarshalled parameter
		write(message);

		// Marshall the return value - write() returns void, so use marshallVoid()
		returnval = RPCUtils.marshallVoid();

		return returnval;
	}
}