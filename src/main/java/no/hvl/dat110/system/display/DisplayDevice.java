package no.hvl.dat110.system.display;

import no.hvl.dat110.TODO;
import no.hvl.dat110.rpc.RPCServer;
import no.hvl.dat110.system.controller.Common;

public class DisplayDevice {

	public static void main(String[] args) {

		System.out.println("Display server starting ...");

		// Create an RPC server on the display port
		// Similar to how SensorDevice creates a server on Common.SENSORPORT
		RPCServer displayserver = new RPCServer(Common.DISPLAYPORT);

		// Create the DisplayImpl instance with the appropriate RPC ID
		// The write method uses Common.WRITE_RPCID as its identifier
		DisplayImpl display = new DisplayImpl((byte)Common.WRITE_RPCID, displayserver);

		// Start the RPC server to listen for and handle requests
		// This will run until the server is stopped
		displayserver.run();

		// Stop the server after run() returns
		displayserver.stop();

		System.out.println("Display server stopping ...");
	}
}