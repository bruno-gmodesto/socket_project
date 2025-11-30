package org.sistemas.distribuidos.chat.client;

import org.sistemas.distribuidos.chat.common.ChatConfig;
import org.sistemas.distribuidos.chat.common.MulticastReceiver;
import org.sistemas.distribuidos.chat.common.MulticastSender;

import java.net.InetAddress;
import java.net.MulticastSocket;
import java.util.Scanner;

public class ClientApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== BEM VINDO AO CHAT ===");
        System.out.print("Escolha seu Nickname: ");
        String username = scanner.nextLine();

        try {
            InetAddress group = InetAddress.getByName(ChatConfig.MULTICAST_IP);
            MulticastSocket socket = new MulticastSocket(ChatConfig.PORT);
            socket.joinGroup(group);

            // 1. Receiver: Mostra mensagens dos outros usuários
            MulticastReceiver receiver = new MulticastReceiver(socket, (msg) -> {
                // Opcional: Não mostrar a própria mensagem repetida (filtro simples)
                if (!msg.startsWith("[" + username + "]")) {
                    System.out.println(msg);
                }
            });
            new Thread(receiver).start();

            // 2. Sender: Envia as mensagens digitadas
            MulticastSender sender = new MulticastSender(socket, group);
            sender.send("SYSTEM", username + " entrou na sala.");

            System.out.println("Pode começar a digitar (digite 'sair' para fechar):");

            while (true) {
                String input = scanner.nextLine();
                if ("sair".equalsIgnoreCase(input)) {
                    sender.send("SYSTEM", username + " saiu da sala.");
                    socket.leaveGroup(group);
                    socket.close();
                    System.exit(0);
                }
                sender.send(username, input);
            }

        } catch (Exception e) {
            System.out.println("Erro de conexão: " + e.getMessage());
        }
    }
}