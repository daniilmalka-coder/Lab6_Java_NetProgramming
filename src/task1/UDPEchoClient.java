package task1;

import java.net.*;

public class UDPEchoClient {
    public final static int PORT = 7;

    public static void main(String[] args) {
        String hostname = "localhost";
        if (args.length > 0) hostname = args[0];

        try {
            InetAddress ia = InetAddress.getByName(hostname);
            DatagramSocket socket = new DatagramSocket();

            SenderThread sender = new SenderThread(socket, ia, PORT);
            ReceiverThread receiver = new ReceiverThread(socket);

            sender.start();
            receiver.start();

            sender.join();
            receiver.halt();
            socket.close();

        } catch (Exception ex) {
            System.err.println(ex);
        }
    }
}
