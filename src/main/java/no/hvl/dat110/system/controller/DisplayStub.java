package no.hvl.dat110.system.controller;

import no.hvl.dat110.TODO;
import no.hvl.dat110.rpc.*;

public class DisplayStub extends RPCLocalStub {

	public DisplayStub(RPCClient rpcclient) {
		super(rpcclient);
	}
	
	public void write (String message) {


		// 1. Marshall the message
		byte[] request = RPCUtils.marshallString(message);

		// 2. Send request and receive reply
		byte[] reply = rpcclient.call((byte)Common.WRITE_RPCID, request);

		// 3. Unmarshall the reply (for void methods, this might just check for errors)
		RPCUtils.unmarshallVoid(reply);
		// TODO - END
		
	}
}
