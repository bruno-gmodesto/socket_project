package org.sistemas.distribuidos.chat.common;

import org.sistemas.distribuidos.chat.common.ChatConfig;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;

public class MulticastSender {
    private final MulticastSocket socket;
    private final InetAddress group;

    public MulticastSender(MulticastSocket socket, InetAddress group) {
        this.socket = socket;
        this.group = group;
    }

    public void send(String senderName, String text) throws IOException {
        String fullMessage = String.format("[%s]: %s", senderName, text);
        byte[] buffer = fullMessage.getBytes();

        DatagramPacket packet = new DatagramPacket(
                buffer, buffer.length, group, ChatConfig.PORT
        );
        socket.send(packet);
    }
}