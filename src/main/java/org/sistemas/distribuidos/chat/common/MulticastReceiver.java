package org.sistemas.distribuidos.chat.common;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.MulticastSocket;
import java.util.function.Consumer;

public class MulticastReceiver implements Runnable {
    private final MulticastSocket socket;
    private final Consumer<String> onMessage;

    public MulticastReceiver(MulticastSocket socket, Consumer<String> onMessage) {
        this.socket = socket;
        this.onMessage = onMessage;
    }

    @Override
    public void run() {
        try {
            while (!socket.isClosed()) {
                byte[] buffer = new byte[ChatConfig.BUFFER_SIZE];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet); // Bloqueia esperando msg

                String msg = new String(packet.getData(), 0, packet.getLength());
                onMessage.accept(msg);
            }
        } catch (IOException e) {
            // Ignora erro se for fechamento manual
            if (!socket.isClosed()) e.printStackTrace();
        }
    }
}