package org.sistemas.distribuidos.chat.server;

import org.sistemas.distribuidos.chat.common.ChatConfig;
import org.sistemas.distribuidos.chat.common.MulticastReceiver;
import org.sistemas.distribuidos.chat.common.MulticastSender;

import java.net.InetAddress;
import java.net.MulticastSocket;
import java.util.Scanner;

public class ServerApp {
    public static void main(String[] args) {
        System.out.println(">>> INICIANDO SERVIDOR/MONITOR DE CHAT <<<");

        try {
            InetAddress group = InetAddress.getByName(ChatConfig.MULTICAST_IP);
            MulticastSocket socket = new MulticastSocket(ChatConfig.PORT);
            socket.joinGroup(group);

            // 1. Inicia o Receptor (Log do Servidor)
            // O servidor vê tudo o que passa na rede
            MulticastReceiver receiver = new MulticastReceiver(socket, (msg) -> {
                System.out.println("[LOG SISTEMA] " + msg);
            });
            new Thread(receiver).start();

            // 2. Prepara o Emissor (Para mensagens de Admin)
            MulticastSender sender = new MulticastSender(socket, group);
            sender.send("SERVER", "Sala de Chat Aberta. Monitoramento ativo.");

            // 3. Loop de Comando do Administrador
            Scanner scanner = new Scanner(System.in);
            while (true) {
                String cmd = scanner.nextLine();
                if ("stop".equalsIgnoreCase(cmd)) {
                    sender.send("SERVER", "O servidor está sendo desligado.");
                    socket.leaveGroup(group);
                    socket.close();
                    System.exit(0);
                } else {
                    // O Admin pode falar também
                    sender.send("ADMIN", cmd);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}