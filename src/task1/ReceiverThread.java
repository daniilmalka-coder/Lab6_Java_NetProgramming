package task1;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class ReceiverThread extends Thread {
    private DatagramSocket socket;
    private volatile boolean stopped = false;

    public ReceiverThread(DatagramSocket socket) {
        this.socket = socket;
    }

    public void halt() {
        this.stopped = true;
    }

    @Override
    public void run() {
        byte[] buffer = new byte[65507]; // Максимальний розмір UDP пакета
        while (true) {
            if (stopped) return;

            DatagramPacket dp = new DatagramPacket(buffer, buffer.length);
            try {
                socket.receive(dp);
                String s = new String(dp.getData(), 0, dp.getLength(), "UTF-8");
                System.out.println("Відповідь сервера: " + s);
                Thread.yield();
            } catch (IOException ex) {
                if (!stopped) System.err.println("Помилка отримання: " + ex);
                return;
            }
        }
    }
}