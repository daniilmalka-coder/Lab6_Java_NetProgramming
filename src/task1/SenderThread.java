package task1;

import java.io.*;
import java.net.*;

public class SenderThread extends Thread {
    private InetAddress server;
    private int port;
    private DatagramSocket socket;
    private volatile boolean stopped = false;

    public SenderThread(DatagramSocket socket, InetAddress address, int port) {
        this.server = address;
        this.port = port;
        this.socket = socket;
        this.socket.connect(server, port);
    }

    public void halt() {
        this.stopped = true;
    }

    @Override
    public void run() {
        try (BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in))) {
            System.out.println("Введіть повідомлення (введіть '.' для виходу):");
            while (true) {
                if (stopped) return;

                String theLine = userInput.readLine();
                if (theLine == null || theLine.equals(".")) {
                    break;
                }

                byte[] data = theLine.getBytes("UTF-8");
                DatagramPacket output = new DatagramPacket(data, data.length, server, port);
                socket.send(output);
                Thread.yield();
            }
        } catch (IOException ex) {
            System.err.println("Помилка відправки: " + ex);
        }
    }
}
